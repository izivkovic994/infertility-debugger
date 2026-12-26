package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.menstrual;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.notPerformed;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidatePresentation;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicyLoader;
import com.infertilitydebugger.backend.traversal.TraversedEdge;

import tools.jackson.databind.json.JsonMapper;

/** TASK-037: relationships are considered only for the partner they apply to. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PartnerEligibilityTests {
    private static final Path POLICY = Path.of("..", "app-specification",
            "task-011-v1-relationship-eligibility-policy.json");
    private static final Path SCHEMA = Path.of("..", "app-specification",
            "task-011-v1-relationship-eligibility-policy.schema.json");
    private static final String UNEXPLAINED = "UNEXPLAINED_INFERTILITY";
    private static final List<String> LABORATORY = List.of("lab.lh_result", "lab.fsh_result",
            "lab.estradiol_result", "lab.amh_result", "lab.prolactin_result", "lab.testosterone_result");
    private static final List<String> OTHER_FINDINGS = List.of("history.chlamydia_treatment",
            "history.ectopic_pregnancy", "symptom.dysmenorrhea", "symptom.deep_dyspareunia",
            "symptom.galactorrhea", "symptom.acne", "symptom.hirsutism", "context.bmi", "context.weight", "context.weight_change",
            "context.reported_diet_exercise_training", "person.age", "lab.tsh_result", "lab.progesterone_result",
            "test.pregnancy_result", "assessment.antral_follicle_count", "imaging.pcom_report",
            "imaging.uterine_structural_report");
    private static final List<String> INVESTIGATIONS = List.of("investigation.ovarian_reserve_assessment",
            "investigation.ovulation_assessment", "investigation.androgen_assessment",
            "investigation.prolactin_measurement", "investigation.thyroid_function_assessment",
            "investigation.pelvic_ultrasound", "investigation.tubal_patency_assessment",
            "investigation.semen_analysis", "investigation.gonadotropin_measurement",
            "investigation.hydroxyprogesterone_measurement");

    @Autowired
    private AssessmentService service;
    @Autowired
    private RelationshipEligibilityPolicy policy;
    @Autowired
    private KnowledgeGraph graph;

    @TempDir
    Path directory;

    @Test
    void everyFindingRecordedForTheMalePartnerProducesOnlyCandidatesThatApplyToHim() {
        for (String classification : List.of("LOW", "NORMAL", "RAISED")) {
            for (String pattern : List.of("AMENORRHEA", "OLIGOMENORRHEA", "REGULAR")) {
                AssessmentResult result = service.evaluate(everything(TWO, classification, pattern));
                assertTrue(Set.of("HYPERPROLACTINEMIA", "MALE_FACTOR_INFERTILITY", UNEXPLAINED)
                        .containsAll(candidates(result)), candidates(result).toString());
                assertTrue(result.groupResults().isEmpty());
                assertEquals(Set.of("MALE_FACTOR_INFERTILITY"), result.unresolvedTargets().stream()
                        .map(target -> target.targetId()).filter(id -> !id.equals("HYPERPROLACTINEMIA"))
                        .collect(Collectors.toSet()));
                // Nothing established for him lists hyperprolactinemia as a cause, so the measurement is not relevant.
                assertEquals(Set.of("TWO SEMEN_ANALYSIS OUTSTANDING"),
                        investigations(result), classification);
                assertTrue(result.traversal().evaluatedEdges().stream()
                        .allMatch(edge -> edge.derivedConceptResult() == null));
            }
        }
    }

    @Test
    void maleFactorInfertilityIsNeverACandidateOrSuggestionForTheFemalePartner() {
        AssessmentResult result = service.evaluate(everything(ONE, "RAISED", "AMENORRHEA"));
        assertFalse(candidates(result).contains("MALE_FACTOR_INFERTILITY"));
        assertTrue(investigations(result).stream().noneMatch(entry -> entry.startsWith("ONE SEMEN_ANALYSIS")));
        // The partner evaluation rule asks about him, and only about him, although all records are hers.
        assertEquals(List.of(TWO.subject()), result.unresolvedTargets().stream()
                .filter(target -> target.targetId().equals("MALE_FACTOR_INFERTILITY"))
                .map(target -> target.subject()).toList());
    }

    @Test
    void theNamedExamplesAreSupportedForTheFemalePartnerOnly() {
        List<Object[]> examples = List.<Object[]>of(
                new Object[] {"TUBAL_FACTOR_INFERTILITY",
                        finding("x", "history.chlamydia_treatment", InformationState.POSITIVE, ONE),
                        finding("x", "history.chlamydia_treatment", InformationState.POSITIVE, TWO)});
        // PCOS needs two features, so one of them stands beside the raised testosterone.
        for (var subject : List.of(ONE, TWO)) {
            AssessmentResult androgenExcess = service.evaluate(caseWith(AssessmentFixtures.age("30", subject),
                    classified("lab.testosterone_result", "RAISED", subject),
                    finding("u", "imaging.pcom_report", InformationState.POSITIVE, subject)));
            assertEquals(subject == ONE ? List.of("PCOS") : List.of(), ids(androgenExcess.differential().group1()));
            assertEquals(subject == ONE ? Set.of("PCOS") : Set.of(), candidates(androgenExcess));
        }
        for (Object[] example : examples) {
            assertEquals(List.of(example[0]),
                    ids(service.evaluate(caseWith((ClinicalInput) example[1])).differential().group1()));
            assertEquals(Set.of(), candidates(service.evaluate(caseWith((ClinicalInput) example[2]))));
        }
    }

    @Test
    void sharedFindingsStayAvailableToBothPartnersAndKeepTheirOwnSupport() {
        AssessmentResult result = service.evaluate(caseWith(
                classified("lab.prolactin_result", "RAISED", ONE), classified("lab.prolactin_result", "RAISED", TWO)));
        CandidatePresentation candidate = result.differential().group1().getFirst();
        assertEquals("HYPERPROLACTINEMIA", candidate.candidateNodeId());
        assertEquals(List.of("PARTNER_ONE [lab.prolactin_result-ONE]", "PARTNER_TWO [lab.prolactin_result-TWO]"),
                candidate.supportTraces().stream()
                        .map(trace -> trace.subject() + " " + trace.originalInputIds()).sorted().toList());
    }

    @Test
    void anInvalidSubjectIsKeptAsNotEvaluableAndNeverBecomesNegativeEvidence() {
        for (InformationState state : InformationState.values()) {
            var misplaced = Stream.of(finding("d", "symptom.dysmenorrhea", state, TWO),
                    finding("c", "history.chlamydia_treatment", state, TWO));
            AssessmentResult result = service.evaluate(caseWith(misplaced.toArray(ClinicalInput[]::new)));
            assertEquals(2, result.clinicalCase().allInputs().size());
            assertEquals(Set.of("E052", "E056"), result.traversal().traversedEdges().stream()
                    .map(edge -> edge.result().edgeId()).collect(Collectors.toSet()));
            for (TraversedEdge edge : result.traversal().traversedEdges()) {
                assertEquals(EvaluationOutcome.NOT_EVALUABLE, edge.result().outcome(), state.name());
                assertTrue(edge.result().contributingInputs().isEmpty());
                assertEquals(1, edge.result().excludedInputs().size());
            }
            assertEquals(Set.of(), candidates(result));
            assertTrue(result.unresolvedTargets().isEmpty());
        }
        assertEquals(Set.of(), candidates(service.evaluate(caseWith(
                notPerformed("s", "investigation.semen_analysis", ONE)))));
    }

    @Test
    void aMisplacedFindingDoesNotChangeTheResultOfTheOtherPartner() {
        ClinicalInput present = finding("d1", "symptom.dysmenorrhea", InformationState.POSITIVE, ONE);
        AssessmentResult alone = service.evaluate(caseWith(present));
        AssessmentResult together = service.evaluate(caseWith(present,
                finding("d2", "symptom.dysmenorrhea", InformationState.NEGATIVE, TWO)));
        assertEquals(alone.differential(), together.differential());
        assertEquals(alone.unresolvedTargets(), together.unresolvedTargets());
    }

    @Test
    void unexplainedInfertilityStaysAnUnresolvedCoupleCandidate() {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m", "REGULAR", ONE),
                notPerformed("s", "investigation.semen_analysis", TWO)));
        CandidatePresentation candidate = result.differential().group2().stream()
                .filter(item -> item.candidateNodeId().equals(UNEXPLAINED)).findFirst().orElseThrow();
        assertTrue(candidate.supportTraces().isEmpty());
        assertEquals(Set.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO), candidate.secondaryEdgeResults().stream()
                .map(edge -> edge.evaluatedSubject()).collect(Collectors.toSet()));
        assertTrue(candidate.policyContext().stream().allMatch(edge -> edge.evaluationScope().equals("COUPLE")));
    }

    @Test
    void everyRelationshipStatesItsPartnersAndNoneAppliesToAnUnknownEdge() {
        Set<String> both = graph.edges().stream().map(KnowledgeGraph.GraphEdge::id)
                .filter(id -> policy.appliesTo(id, Subject.PARTNER_ONE) && policy.appliesTo(id, Subject.PARTNER_TWO))
                .collect(Collectors.toSet());
        Set<String> male = graph.edges().stream().map(KnowledgeGraph.GraphEdge::id)
                .filter(id -> !policy.appliesTo(id, Subject.PARTNER_ONE)).collect(Collectors.toSet());
        assertEquals(Set.of("E023", "E025", "E029", "E030", "E031", "E060", "E062", "E068"), both);
        assertEquals(Set.of("E042", "E049", "E066"), male);
        assertFalse(policy.appliesTo("E999", Subject.PARTNER_ONE));
    }

    /** Project Owner decision of 2026-12-24: the cited sources discuss women. */
    @Test
    void relationshipsWithEvidenceOnWomenOnlyApplyToTheFemalePartnerOnly() {
        for (String edgeId : List.of("E003", "E007", "E008", "E018", "E022", "E032", "E054", "E064", "E069",
                "E071")) {
            assertTrue(policy.appliesTo(edgeId, Subject.PARTNER_ONE), edgeId);
            assertFalse(policy.appliesTo(edgeId, Subject.PARTNER_TWO), edgeId);
        }
    }

    @Test
    void thePolicyDoesNotLoadWhenItsPartnerRulesContradictEachOther() throws IOException {
        String text = Files.readString(POLICY);
        String entry = "\"edgeId\":  \"E052\",";
        int start = text.indexOf("\"eligiblePartners\"", text.indexOf(entry));
        String widened = text.substring(0, start) + text.substring(start)
                .replaceFirst("\\[\"PARTNER_ONE\"]", "[\"PARTNER_ONE\", \"PARTNER_TWO\"]");
        String swapped = text.replace("\"PARTNER_ONE\":  \"FEMALE_PARTNER\"", "\"PARTNER_ONE\":  \"MALE_PARTNER\"");
        String other = text.replaceFirst("(\"eligiblePartners\":  )\\[\"PARTNER_ONE\", \"PARTNER_TWO\"]",
                "$1[\"PARTNER_ONE\"]");
        String missing = text.replaceFirst("\"eligiblePartners\":  \\[[^]]*],", "");
        var loader = new RelationshipEligibilityPolicyLoader(JsonMapper.builder().build());
        for (String invalid : List.of(widened, swapped, missing)) {
            assertFalse(invalid.equals(text));
            Path file = Files.writeString(directory.resolve("policy.json"), invalid);
            assertThrows(IllegalArgumentException.class, () -> loader.load(file, SCHEMA, graph));
        }
        // E023 is structural and lists no combinations, so E025 is the first entry that can disagree.
        int second = other.indexOf("\"eligiblePartners\"", other.indexOf("\"edgeId\":  \"E025\","));
        Path file = Files.writeString(directory.resolve("policy.json"), other.substring(0, second)
                + other.substring(second).replaceFirst("\\[\"PARTNER_ONE\", \"PARTNER_TWO\"]", "[\"PARTNER_ONE\"]"));
        assertThrows(IllegalArgumentException.class, () -> loader.load(file, SCHEMA, graph));
    }

    private static com.infertilitydebugger.backend.casemodel.ClinicalCase everything(SubjectAttribution subject,
            String classification, String pattern) {
        List<ClinicalInput> inputs = new ArrayList<>();
        inputs.add(menstrual("m", pattern, subject));
        inputs.add(finding("t", "couple.trying_duration", InformationState.POSITIVE, SubjectAttribution.couple()));
        LABORATORY.forEach(concept -> inputs.add(classified(concept, classification, subject)));
        OTHER_FINDINGS.forEach(concept -> inputs.add(finding(concept, concept, InformationState.POSITIVE, subject)));
        assertEquals(36, inputs.size() + INVESTIGATIONS.size(), "all approved inputs");
        INVESTIGATIONS.forEach(concept -> inputs.add(notPerformed(concept, concept, subject)));
        return caseWith(inputs.toArray(ClinicalInput[]::new));
    }

    private static ClinicalInput classified(String concept, String classification, SubjectAttribution subject) {
        ClinicalInput plain = finding(concept + "-" + name(subject.subject()), concept, InformationState.POSITIVE,
                subject);
        return new ClinicalInput(plain.id(), concept, plain.state(),
                JsonMapper.builder().build().createObjectNode().put("classification", classification), subject,
                plain.provenance());
    }

    private static Set<String> candidates(AssessmentResult result) {
        return Stream.of(result.differential().group1(), result.differential().group2(),
                result.differential().contextual()).flatMap(List::stream)
                .map(CandidatePresentation::candidateNodeId).collect(Collectors.toSet());
    }

    private static List<String> ids(List<CandidatePresentation> candidates) {
        return candidates.stream().map(CandidatePresentation::candidateNodeId).toList();
    }

    private static Set<String> investigations(AssessmentResult result) {
        return result.investigations().investigations().stream().flatMap(entry -> entry.questions().stream()
                .map(question -> name(entry.subject()) + " " + entry.investigationId() + " " + question.status()))
                .collect(Collectors.toSet());
    }

    private static String name(Subject subject) {
        return subject.name().replace("PARTNER_", "");
    }
}
