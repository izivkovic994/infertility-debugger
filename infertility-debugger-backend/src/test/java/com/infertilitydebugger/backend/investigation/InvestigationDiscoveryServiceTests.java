package com.infertilitydebugger.backend.investigation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.CoverageAlternative;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Discovery;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Investigation;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Question;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Relevance;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.RelevantLink;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Authorization;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;

import tools.jackson.databind.node.StringNode;

/**
 * Statuses and coverage of links that are relevant; InvestigationRelevanceTests covers relevance. Uses the real graph, catalog, input mapping and partner policy, except where a test
 * names a synthetic link.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class InvestigationDiscoveryServiceTests {
    private static final Subject ONE = Subject.PARTNER_ONE;
    private static final Subject TWO = Subject.PARTNER_TWO;
    private static final String ULTRASOUND = "investigation.pelvic_ultrasound";
    private static final String PCOM = "POLYCYSTIC_OVARIAN_MORPHOLOGY";

    /** The 11 approved links and their partners, written from the catalog and the partner table (GES-048). */
    private static final String LINKS = """
            E018 ANDROGEN_ASSESSMENT BIOCHEMICAL_HYPERANDROGENISM one
            E019 PELVIC_ULTRASOUND POLYCYSTIC_OVARIAN_MORPHOLOGY one
            E025 PROLACTIN_MEASUREMENT HYPERPROLACTINEMIA both
            E032 THYROID_FUNCTION_ASSESSMENT THYROID_DYSFUNCTION one
            E039 OVARIAN_RESERVE_ASSESSMENT DIMINISHED_OVARIAN_RESERVE one
            E041 TUBAL_PATENCY_ASSESSMENT TUBAL_FACTOR_INFERTILITY one
            E042 SEMEN_ANALYSIS MALE_FACTOR_INFERTILITY two
            E043 PELVIC_ULTRASOUND ENDOMETRIOSIS one
            E058 OVULATION_ASSESSMENT OVULATORY_DYSFUNCTION one
            E069 HYDROXYPROGESTERONE_MEASUREMENT CONGENITAL_ADRENAL_HYPERPLASIA one
            E070 GONADOTROPIN_MEASUREMENT OVULATORY_DYSFUNCTION one
            """;

    @Autowired
    private InvestigationTargetMappingCatalog catalog;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private RelationshipEligibilityPolicy policy;
    @Autowired
    private ConditionEvaluator conditions;

    @Test
    void theCatalogBlocksTwoLinksAndEveryResultInterpretation() {
        assertEquals(13, catalog.entries().size());
        assertTrue(catalog.entries().stream()
                .allMatch(entry -> entry.resultInterpretationAuthorization() == Authorization.BLOCKED));
        assertEquals(List.of("E002", "E040"), catalog.entries().stream()
                .filter(entry -> entry.discoveryAuthorization() == Authorization.BLOCKED).map(Entry::edgeId).toList());
    }

    @Test
    void everyApprovedLinkIsFoundForItsPartnersOnlyAlsoWithoutARecord() {
        assertEquals(11, LINKS.lines().count());
        for (String line : LINKS.lines().toList()) {
            String[] link = line.split(" ");
            for (Subject partner : List.of(ONE, TWO)) {
                Discovery discovery = discover(List.of(new Question(link[2], partner)));
                boolean eligible = link[3].equals("both") || link[3].equals(partner == ONE ? "one" : "two");
                if (!eligible) {
                    assertNotEvaluable(link[2], partner);
                    continue;
                }
                // Two investigations answer the question about ovulatory dysfunction. Every other has one.
                assertEquals(LINKS.lines().filter(other -> other.split(" ")[2].equals(link[2])).count(),
                        discovery.investigations().size());
                Investigation found = discovery.investigations().stream()
                        .filter(entry -> entry.investigationId().equals(link[1])).findFirst().orElseThrow();
                assertEquals(link[1], found.investigationId());
                assertEquals(partner, found.subject());
                assertEquals(link[0], found.questions().getFirst().link().edgeId());
                assertEquals(Status.OUTSTANDING, found.questions().getFirst().status());
                assertTrue(found.records().isEmpty() && found.relatedResults().isEmpty());
                assertTrue(discovery.notEvaluable().isEmpty());
                assertEquals(discovery.investigations().size(), discovery.alternatives().size());
            }
        }
    }

    @Test
    void anOpenQuestionWithoutAnApprovedLinkNamesNoInvestigation() {
        // Without any link, and with only blocked links (E002, E040).
        for (String target : List.of("PCOS", "UTERINE_FACTOR_INFERTILITY", "TSH", "OVULATION", "UTERINE_STRUCTURAL_FINDING")) {
            assertNotEvaluable(target, ONE);
        }
    }

    private void assertNotEvaluable(String target, Subject partner) {
        SubjectAttribution attribution = new SubjectAttribution(partner, null);
        // Records of an applicable investigation that was not done change nothing.
        Discovery discovery = discover(List.of(new Question(target, partner)),
                notPerformed("t", "investigation.thyroid_function_assessment", attribution),
                notPerformed("a", "investigation.androgen_assessment", attribution));
        assertEquals(List.of(new Question(target, partner)), discovery.notEvaluable());
        assertTrue(discovery.investigations().isEmpty());
        assertTrue(discovery.alternatives().isEmpty());
    }

    @Test
    void notEvaluableIsNeitherAnAbsentQuestionNorAnError() {
        // E019 is linked to the ultrasound too, but its question is not open.
        Discovery discovery = discover(List.of(new Question("ENDOMETRIOSIS", ONE), new Question("PCOS", ONE)));
        assertEquals(List.of(new Question("PCOS", ONE)), discovery.notEvaluable());
        assertEquals(1, discovery.investigations().getFirst().questions().size());

        assertEquals(new Discovery(List.of(), List.of(), List.of(), List.of()), discover(List.of(),
                notPerformed("u", ULTRASOUND, SubjectAttribution.partnerOne())));

        assertThrows(IllegalArgumentException.class, () -> discover(List.of(new Question("NOT_A_NODE", ONE))));
        for (Subject subject : List.of(Subject.COUPLE, Subject.UNRESOLVED)) {
            assertThrows(IllegalArgumentException.class, () -> new Question("ENDOMETRIOSIS", subject));
        }
    }

    @Test
    void aSharedInvestigationHasOneEntryWithAStatusForEachQuestion() {
        ClinicalInput record = record("u", ULTRASOUND, SubjectAttribution.partnerOne(), null, Performance.PERFORMED);
        ClinicalInput uterus = result("r", "imaging.uterine_structural_report", SubjectAttribution.partnerOne());
        Discovery discovery = discover(List.of(new Question(PCOM, ONE), new Question("ENDOMETRIOSIS", ONE)),
                record, uterus);

        assertEquals(1, discovery.investigations().size());
        Investigation ultrasound = discovery.investigations().getFirst();
        assertEquals(List.of("E019 " + PCOM + " PERFORMED []", "E043 ENDOMETRIOSIS PERFORMED []"),
                questions(ultrasound));
        assertEquals(1, ultrasound.records().size());
        assertSame(record, ultrasound.records().getFirst());
        assertEquals(List.of("r"), ultrasound.relatedResults().stream().map(related -> related.inputId()).toList());
        assertEquals("E040", ultrasound.relatedResults().getFirst().association().edgeId());

        // Each question also carries its own reasons.
        ultrasound = discover(List.of(new Question(PCOM, ONE), new Question("ENDOMETRIOSIS", ONE)), uterus,
                record("u", ULTRASOUND, SubjectAttribution.partnerOne(), Applicability.APPLICABLE, null))
                .investigations().getFirst();
        String unclear = " OUTSTANDING [PERFORMANCE_NOT_RECORDED]";
        assertEquals(List.of("E019 " + PCOM + unclear, "E043 ENDOMETRIOSIS" + unclear), questions(ultrasound));
    }

    @Test
    void repeatedQuestionsAreFoundOnceAndOrderDoesNotMatter() {
        Question one = new Question("ENDOMETRIOSIS", ONE);
        Question two = new Question("TUBAL_FACTOR_INFERTILITY", ONE);
        assertEquals(discover(List.of(one, two)), discover(List.of(two, one, two)));
        assertEquals(1, discover(List.of(new Question("PCOS", ONE), new Question("PCOS", ONE))).notEvaluable().size());
    }

    @Test
    void onlyOutstandingInvestigationsAreCoverage() {
        SubjectAttribution female = SubjectAttribution.partnerOne();
        assertCoverage(Status.OUTSTANDING, true, notPerformed("u", ULTRASOUND, female));
        assertCoverage(Status.OUTSTANDING, true,
                record("u", ULTRASOUND, female, null, Performance.NOT_PERFORMED));
        assertCoverage(Status.OUTSTANDING, true,
                record("u", ULTRASOUND, female, Applicability.UNKNOWN, Performance.NOT_PERFORMED));
        assertCoverage(Status.PERFORMED, false,
                record("u", ULTRASOUND, female, Applicability.APPLICABLE, Performance.PERFORMED));
        assertCoverage(Status.NOT_APPLICABLE, false,
                record("u", ULTRASOUND, female, Applicability.KNOWN_NOT_APPLICABLE, null));
        assertCoverage(Status.OUTSTANDING, true);
        assertCoverage(Status.OUTSTANDING, true,
                record("u", ULTRASOUND, female, Applicability.APPLICABLE, Performance.UNKNOWN));
        assertCoverage(Status.RECORD_UNCLEAR, false, notPerformed("u", ULTRASOUND, female),
                record("v", ULTRASOUND, female, null, Performance.PERFORMED));
        assertCoverage(Status.OUTSTANDING, true, notPerformed("u", ULTRASOUND, female),
                result("r", "imaging.pcom_report", female));
    }

    private void assertCoverage(Status status, boolean covers, ClinicalInput... inputs) {
        Discovery discovery = discover(List.of(new Question("ENDOMETRIOSIS", ONE)), inputs);
        assertEquals(status, discovery.investigations().getFirst().questions().getFirst().status());
        assertEquals(covers, !discovery.alternatives().isEmpty());
    }

    @Test
    void aPerformedUltrasoundIsNotSuggestedAgainForAnyQuestion() {
        List<Question> questions = List.of(new Question(PCOM, ONE), new Question("UTERINE_STRUCTURAL_FINDING", ONE),
                new Question("ENDOMETRIOSIS", ONE));
        for (ClinicalInput performed : List.of(
                record("u", ULTRASOUND, SubjectAttribution.partnerOne(), Applicability.APPLICABLE,
                        Performance.PERFORMED),
                result("u", ULTRASOUND, SubjectAttribution.partnerOne()))) {
            Discovery discovery = discover(questions, performed);
            assertEquals(1, discovery.investigations().size());
            assertEquals(2, discovery.investigations().getFirst().questions().size());
            // The uterus is context only (E040), so its question names no investigation.
            assertEquals(List.of(new Question("UTERINE_STRUCTURAL_FINDING", ONE)), discovery.notEvaluable());
            assertTrue(discovery.investigations().getFirst().questions().stream()
                    .allMatch(question -> question.status() == Status.PERFORMED));
            assertTrue(discovery.alternatives().isEmpty());
        }
    }

    @Test
    void partnersStaySeparate() {
        List<Question> both = List.of(new Question("HYPERPROLACTINEMIA", ONE), new Question("HYPERPROLACTINEMIA", TWO));
        String prolactin = "investigation.prolactin_measurement";
        ClinicalInput hers = notPerformed("p1", prolactin, SubjectAttribution.partnerOne());
        ClinicalInput his = notPerformed("p2", prolactin, SubjectAttribution.partnerTwo());

        Discovery discovery = discover(both, hers, result("r", "lab.prolactin_result", SubjectAttribution.partnerTwo()));
        assertEquals(List.of(ONE, TWO), discovery.investigations().stream().map(Investigation::subject).toList());
        assertEquals(Status.OUTSTANDING, discovery.investigations().getFirst().questions().getFirst().status());
        assertEquals(List.of(hers), discovery.investigations().getFirst().records());
        assertTrue(discovery.investigations().getFirst().relatedResults().isEmpty());
        assertEquals(Status.RESULT_RECORDED, discovery.investigations().getLast().questions().getFirst().status());
        assertTrue(discovery.investigations().getLast().records().isEmpty());
        // Her outstanding measurement never covers his question.
        assertTrue(discovery.alternatives().isEmpty());

        CoverageAlternative covered = discover(both, hers, his).alternatives().getFirst();
        assertEquals(List.of("PROLACTIN_MEASUREMENT"), covered.investigationIds());
        assertEquals(List.of(ONE, TWO), covered.covering().stream().map(status -> status.subject()).toList());
    }

    /** Project Owner decision, 2026-12-25: a shared investigation counts once, but each partner's need is separate. */
    @Test
    void anInvestigationPerformedForOnePartnerStaysOutstandingForTheOther() {
        String prolactin = "investigation.prolactin_measurement";
        List<Question> both = List.of(new Question("HYPERPROLACTINEMIA", ONE), new Question("HYPERPROLACTINEMIA", TWO));
        for (Subject tested : List.of(ONE, TWO)) {
            Subject waiting = tested == ONE ? TWO : ONE;
            ClinicalInput done = record("done", prolactin, new SubjectAttribution(tested, null),
                    Applicability.APPLICABLE, Performance.PERFORMED);
            ClinicalInput result = result("result", "lab.prolactin_result", new SubjectAttribution(tested, null));
            ClinicalInput open = notPerformed("open", prolactin, new SubjectAttribution(waiting, null));
            Discovery discovery = discover(both, done, result, open);

            assertEquals(2, discovery.investigations().size());
            Investigation performed = of(discovery, tested);
            assertEquals(List.of("E025 HYPERPROLACTINEMIA PERFORMED []"), questions(performed));
            assertEquals(List.of(done), performed.records());
            assertEquals(List.of("result"),
                    performed.relatedResults().stream().map(related -> related.inputId()).toList());

            // The only suggestion, and only for the partner who was not tested.
            Investigation outstanding = of(discovery, waiting);
            assertEquals("PROLACTIN_MEASUREMENT", outstanding.investigationId());
            assertEquals(List.of("E025 HYPERPROLACTINEMIA OUTSTANDING [NOT_PERFORMED]"), questions(outstanding));
            assertEquals(waiting, outstanding.questions().getFirst().subject());
            assertEquals(List.of(open), outstanding.records());
            assertTrue(outstanding.relatedResults().isEmpty());

            // Both questions are still open, and a performed investigation is no coverage.
            assertTrue(discovery.alternatives().isEmpty());
            assertTrue(discovery.notEvaluable().isEmpty());
        }
    }

    private static Investigation of(Discovery discovery, Subject partner) {
        return discovery.investigations().stream().filter(found -> found.subject() == partner)
                .findFirst().orElseThrow();
    }

    @Test
    void coverageIsCompleteAndLeavesOutQuestionsThatAreNotEvaluable() {
        ClinicalInput ultrasound = notPerformed("u", ULTRASOUND, SubjectAttribution.partnerOne());
        ClinicalInput tubal = notPerformed("t", "investigation.tubal_patency_assessment",
                SubjectAttribution.partnerOne());
        List<Question> questions = List.of(new Question("ENDOMETRIOSIS", ONE), new Question(PCOM, ONE),
                new Question("TUBAL_FACTOR_INFERTILITY", ONE), new Question("PCOS", ONE));
        assertTrue(discover(questions, ultrasound, record("t", "investigation.tubal_patency_assessment",
                SubjectAttribution.partnerOne(), null, Performance.PERFORMED)).alternatives().isEmpty());

        Discovery discovery = discover(questions, tubal, ultrasound);
        assertEquals(1, discovery.alternatives().size());
        CoverageAlternative only = discovery.alternatives().getFirst();
        assertEquals(List.of("PELVIC_ULTRASOUND", "TUBAL_PATENCY_ASSESSMENT"), only.investigationIds());
        assertEquals(List.of("E019", "E041", "E043"), only.covering().stream()
                .map(status -> status.link().edgeId()).sorted().toList());
        assertFalse(only.tied());
    }

    /** A tie needs synthetic links here. */
    @Test
    void equallySmallAlternativesStayTiedAndLargerOnesAreLeftOut() {
        List<Entry> synthetic = List.of(
                link("E043", "PELVIC_ULTRASOUND", "ENDOMETRIOSIS"), link("E019", "PELVIC_ULTRASOUND", PCOM),
                link("E041", "TUBAL_PATENCY_ASSESSMENT", "ENDOMETRIOSIS"),
                link("E040", "TUBAL_PATENCY_ASSESSMENT", PCOM),
                link("E002", "OVULATION_ASSESSMENT", "ENDOMETRIOSIS"),
                link("E018", "ANDROGEN_ASSESSMENT", PCOM));
        List<ClinicalInput> inputs = new ArrayList<>();
        for (String name : List.of("tubal_patency_assessment", "pelvic_ultrasound", "ovulation_assessment",
                "androgen_assessment")) {
            inputs.add(notPerformed(name, "investigation." + name, SubjectAttribution.partnerOne()));
        }
        List<Question> questions = List.of(new Question("ENDOMETRIOSIS", ONE), new Question(PCOM, ONE));
        List<CoverageAlternative> alternatives = discover(synthetic, questions, inputs).alternatives();
        assertEquals(List.of(List.of("PELVIC_ULTRASOUND"), List.of("TUBAL_PATENCY_ASSESSMENT")),
                alternatives.stream().map(CoverageAlternative::investigationIds).toList());
        assertTrue(alternatives.stream().allMatch(CoverageAlternative::tied));

        // With the ultrasound performed, one alternative is left and nothing is tied.
        inputs.set(1, record("u", ULTRASOUND, SubjectAttribution.partnerOne(), null, Performance.PERFORMED));
        alternatives = discover(synthetic, questions, inputs).alternatives();
        assertEquals(1, alternatives.size());
        assertFalse(alternatives.getFirst().tied());

        // Only the pair is left.
        inputs.set(0, record("t", "investigation.tubal_patency_assessment", SubjectAttribution.partnerOne(), null,
                Performance.PERFORMED));
        assertEquals(List.of(List.of("ANDROGEN_ASSESSMENT", "OVULATION_ASSESSMENT")),
                discover(synthetic, questions, inputs).alternatives().stream()
                        .map(CoverageAlternative::investigationIds).toList());
    }

    @Test
    void theLinksComeFromTheCatalogOnly() {
        List<Entry> without = catalog.entries().stream().filter(entry -> !entry.edgeId().equals("E043")).toList();
        Question question = new Question("ENDOMETRIOSIS", ONE);
        Discovery discovery = discover(without, List.of(question),
                List.of(notPerformed("u", ULTRASOUND, SubjectAttribution.partnerOne())));
        assertEquals(new Discovery(List.of(), List.of(), List.of(question), List.of()), discovery);

        // A new link makes a question evaluable without a change in the code.
        Discovery added = discover(List.of(link("E043", "PELVIC_ULTRASOUND", "PCOS")),
                List.of(new Question("PCOS", ONE)), List.of());
        assertEquals("PELVIC_ULTRASOUND", added.investigations().getFirst().investigationId());
        assertTrue(added.notEvaluable().isEmpty());
    }

    private Discovery discover(List<Question> questions, ClinicalInput... inputs) {
        return discover(catalog.entries(), questions, List.of(inputs));
    }

    /** Every approved link of an open question is relevant here. */
    private Discovery discover(List<Entry> entries, List<Question> questions, List<ClinicalInput> inputs) {
        List<RelevantLink> relevant = new ArrayList<>();
        for (Subject partner : List.of(ONE, TWO)) {
            entries.stream().filter(entry -> questions.contains(new Question(entry.targetId(), partner))
                    && entry.discoveryApproved() && policy.appliesTo(entry.edgeId(), partner))
                    .forEach(entry -> relevant.add(relevant(entry, partner)));
        }
        return service(entries).discover(questions, relevant, inputs);
    }

    private static RelevantLink relevant(Entry entry, Subject partner) {
        return new RelevantLink(entry, partner, Relevance.CONDITION, List.of(), List.of());
    }

    /** Contract 7.6: such a question is open, not Not evaluable, and needs no coverage. */
    @Test
    void aLinkThatIsNotRelevantNamesNoInvestigationAndDoesNotPreventCoverage() {
        Question endometriosis = new Question("ENDOMETRIOSIS", ONE);
        Entry ultrasound = catalog.entries().stream().filter(entry -> entry.edgeId().equals("E043")).findFirst()
                .orElseThrow();
        Discovery discovery = service(catalog.entries()).discover(
                List.of(endometriosis, new Question("TUBAL_FACTOR_INFERTILITY", ONE), new Question(PCOM, ONE)),
                List.of(relevant(ultrasound, ONE)), List.of());
        assertEquals(List.of("E043 ENDOMETRIOSIS OUTSTANDING [NO_RECORD]"),
                questions(discovery.investigations().getFirst()));
        assertEquals(1, discovery.investigations().size());
        assertTrue(discovery.notEvaluable().isEmpty());
        assertEquals(List.of("ENDOMETRIOSIS"), discovery.alternatives().getFirst().coveredTargetIds());

        // A relevant link needs an open question and approval for its partner.
        assertThrows(IllegalArgumentException.class, () -> service(catalog.entries()).discover(List.of(),
                List.of(relevant(ultrasound, ONE)), List.of()));
        assertThrows(IllegalArgumentException.class, () -> service(catalog.entries()).discover(
                List.of(new Question("ENDOMETRIOSIS", TWO)), List.of(relevant(ultrasound, TWO)), List.of()));
    }

    /** One test withheld for one question and suggested for another. */
    @Test
    void aWithheldQuestionIsNoCoverageAndLeavesTheOtherQuestionAsItIs() {
        ClinicalInput low = new ClinicalInput("fsh", "lab.fsh_result", InformationState.POSITIVE,
                tools.jackson.databind.json.JsonMapper.builder().build().createObjectNode().put("classification", "LOW"),
                SubjectAttribution.partnerOne(), provenance());
        Discovery discovery = discover(List.of(new Question(PCOM, ONE), new Question("ENDOMETRIOSIS", ONE)), low);
        assertEquals(List.of("E019 " + PCOM + " WITHHELD []", "E043 ENDOMETRIOSIS OUTSTANDING [NO_RECORD]"),
                questions(discovery.investigations().getFirst()));
        assertTrue(discovery.alternatives().isEmpty());
        assertEquals(List.of("ENDOMETRIOSIS"), discover(List.of(new Question("ENDOMETRIOSIS", ONE)), low)
                .alternatives().getFirst().coveredTargetIds());
    }

    private InvestigationDiscoveryService service(List<Entry> entries) {
        var used = new InvestigationTargetMappingCatalog(catalog.artifactId(), catalog.version(), catalog.graphId(),
                catalog.graphVersion(), entries, catalog.resultAssociations());
        return new InvestigationDiscoveryService(used, policy, graph,
                new InvestigationStatusCalculator(used, mapping, graph, conditions));
    }

    private static Entry link(String edgeId, String investigationId, String targetId) {
        return new Entry(edgeId, investigationId, targetId, List.of("SRC-003"), Authorization.APPROVED,
                Authorization.APPROVED, Authorization.APPROVED, Authorization.BLOCKED);
    }

    private static List<String> questions(Investigation investigation) {
        return investigation.questions().stream().map(question -> question.link().edgeId() + " "
                + question.link().targetId() + " " + question.status() + " " + question.reasons()).toList();
    }

    private static ClinicalInput notPerformed(String id, String concept, SubjectAttribution subject) {
        return record(id, concept, subject, Applicability.APPLICABLE, Performance.NOT_PERFORMED);
    }

    private static ClinicalInput record(String id, String concept, SubjectAttribution subject,
            Applicability applicability, Performance performance) {
        return new ClinicalInput(id, concept, applicability == Applicability.KNOWN_NOT_APPLICABLE
                ? InformationState.NOT_APPLICABLE : InformationState.MISSING_NOT_RECORDED, null, subject,
                provenance(), null, null, null, new InvestigationLifecycle(applicability, performance, null, null));
    }

    private static ClinicalInput result(String id, String concept, SubjectAttribution subject) {
        return new ClinicalInput(id, concept, InformationState.POSITIVE, StringNode.valueOf("as reported"), subject,
                provenance());
    }

    private static InputProvenance provenance() {
        return new InputProvenance(InputProvenance.Origin.OTHER, null, null, null, null);
    }
}
