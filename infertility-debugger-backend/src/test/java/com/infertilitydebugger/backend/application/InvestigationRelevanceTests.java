package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.age;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.investigation;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.menstrual;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget.Basis;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Indication;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.RelevanceRule;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;

import tools.jackson.databind.json.JsonMapper;

/** The relevance rules of Next-Step Prioritization Section 3 with the resulting statuses, through the engine. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class InvestigationRelevanceTests {
    private static final ClinicalInput AGE = age("30", ONE);
    private static final ClinicalInput TESTOSTERONE = classified("t", "lab.testosterone_result", "RAISED", ONE);
    private static final ClinicalInput OVARIES = finding("u", "imaging.pcom_report", InformationState.POSITIVE, ONE);
    private static final ClinicalInput PAIN = finding("d", "symptom.dysmenorrhea", InformationState.POSITIVE, ONE);
    private static final ClinicalInput LOW_FSH = classified("fsh", "lab.fsh_result", "LOW", ONE);
    private static final String PCOM = "POLYCYSTIC_OVARIAN_MORPHOLOGY";

    @Autowired
    private AssessmentService service;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private RelationshipEligibilityPolicy policy;
    @Autowired
    private GraphTraversalEngine engine;
    @Autowired
    private RelationshipEvaluator relationships;
    @Autowired
    private LogicalGroupEvaluator groups;
    @Autowired
    private CandidateAggregator aggregator;
    @Autowired
    private ConditionEvaluator conditions;
    @Autowired
    private ExplanationBuilder builder;
    @Autowired
    private InvestigationTargetMappingCatalog catalog;

    @Test
    void aSupportedCauseMakesItsInvestigationRelevant() {
        assertEquals(Set.of("E043 OUTSTANDING"), statuses(PAIN));
        assertEquals(Set.of("E041 OUTSTANDING"),
                statuses(finding("c", "history.chlamydia_treatment", InformationState.POSITIVE, ONE)));
        assertEquals(Set.of("E039 RESULT_RECORDED"), statuses(classified("a", "lab.amh_result", "LOW", ONE)));
        // A question that is only open makes nothing relevant, and is not called Not evaluable.
        AssessmentResult open = service.evaluate(caseWith(
                finding("d", "symptom.dysmenorrhea", InformationState.UNKNOWN, ONE)));
        assertEquals(Set.of(), statuses(open));
        assertEquals(List.of("ENDOMETRIOSIS"), open.unresolvedTargets().stream()
                .filter(target -> target.discoverable()).map(target -> target.targetId()).toList());
        assertEquals(Set.of(), statuses(finding("d", "symptom.dysmenorrhea", InformationState.NEGATIVE, ONE)));
        assertEquals(Set.of(), statuses());
    }

    /** One step from an established finding or a supported cause. The listed cause is never a candidate. */
    @Test
    void aListedCauseIsRelevantForOneStepOnly() {
        for (String periods : List.of("OLIGOMENORRHEA", "AMENORRHEA")) {
            AssessmentResult derived = service.evaluate(caseWith(menstrual("m", periods, ONE)));
            assertTrue(statuses(derived).containsAll(Set.of("E025 OUTSTANDING", "E032 OUTSTANDING")));
            assertListed(derived, "HYPERPROLACTINEMIA", "THYROID_DYSFUNCTION");
        }
        AssessmentResult supported = service.evaluate(caseWith(classified("p", "lab.prolactin_result", "RAISED", ONE)));
        assertEquals(Set.of("E032 OUTSTANDING"), statuses(supported));
        assertListed(supported, "THYROID_DYSFUNCTION");
        // An open question lists nothing: irregular periods establish no finding.
        assertEquals(Set.of("E058 OUTSTANDING", "E070 OUTSTANDING"), statuses(menstrual("m", "IRREGULAR", ONE)));
        // Thyroid dysfunction to consider is not a supported cause, so what the graph lists for it stays out.
        assertEquals(Set.of(), statuses(classified("s", "lab.tsh_result", "RAISED", ONE)));
        // His prolactin does not lead to an investigation that applies to her only.
        assertEquals(Set.of(), statuses(classified("p", "lab.prolactin_result", "RAISED", TWO)));
    }

    private static void assertListed(AssessmentResult result, String... causes) {
        for (String cause : causes) {
            var question = result.unresolvedTargets().stream().filter(target -> target.targetId().equals(cause))
                    .findFirst().orElseThrow();
            assertEquals(Set.of(Basis.LISTED_CAUSE), question.bases());
            var differential = result.differential();
            assertTrue(java.util.stream.Stream.of(differential.group1(), differential.group2(), differential.contextual())
                    .flatMap(List::stream).noneMatch(candidate -> candidate.candidateNodeId().equals(cause)));
        }
    }

    @Test
    void aSatisfiedConditionMakesItsOwnInvestigationRelevant() {
        assertEquals(Set.of("E058", "E070"), conditional("IRREGULAR"));
        assertEquals(Set.of("E058"), conditional("OTHER_OR_AMBIGUOUS"));
        assertEquals(Set.of("E070"), conditional("OLIGOMENORRHEA"));
        assertEquals(Set.of("E070"), conditional("AMENORRHEA"));
        // Both relationships that make the question relevant are named, beside the undecided one of the finding.
        assertEquals(List.of("E001", "E058", "E070"), service.evaluate(caseWith(menstrual("m", "IRREGULAR", ONE)))
                .unresolvedTargets().stream().filter(target -> target.targetId().equals("OVULATORY_DYSFUNCTION"))
                .findFirst().orElseThrow().upstreamEdgeIds());
        assertEquals(Set.of(), conditional("REGULAR"));
        assertEquals(Set.of(), conditional("SOMETIMES"));
        for (String value : List.of("RAISED", "NORMAL", "LOW")) {
            assertEquals(value.equals("RAISED"), statuses(classified("t", "lab.testosterone_result", value, ONE))
                    .contains("E069 OUTSTANDING"), value);
        }
        // Contradictory records satisfy no condition.
        assertEquals(Set.of(), statuses(menstrual("m1", "REGULAR", ONE), menstrual("m2", "IRREGULAR", ONE)));
        assertEquals(Set.of(), statuses(menstrual("m", "IRREGULAR", TWO)));
    }

    private Set<String> conditional(String periods) {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m", periods, ONE)));
        Set<String> found = new TreeSet<>();
        for (var link : result.investigations().relevantLinks()) {
            if (link.link().relevanceRule() != RelevanceRule.CONDITION) continue;
            found.add(link.link().edgeId());
            assertEquals(List.of("m"), link.inputIds());
            assertTrue(result.unresolvedTargets().stream().filter(target -> target.targetId()
                    .equals(link.link().targetId())).findFirst().orElseThrow().bases()
                    .contains(Basis.RELATIONSHIP_CONDITION));
        }
        return found;
    }

    /** NONE: a uterine finding or an ovulation question alone suggests nothing. */
    @Test
    void contextLinksAreNeverRelevant() {
        for (String value : List.of("CAVITY_AFFECTED", "UNCLEAR", "NORMAL")) {
            assertEquals(Set.of(), statuses(classified("r", "imaging.uterine_structural_report", value, ONE)));
        }
    }

    /** Criterion 6. */
    @Test
    void theTestOfAMissingFeatureIsRelevantOnlyWhileTheFeatureIsOpenAndCounts() {
        // Raised testosterone: the ovaries are open and count from 18 years.
        assertEquals("OUTSTANDING", of("E019", TESTOSTERONE, age("18", ONE)));
        assertEquals("OUTSTANDING", of("E019", TESTOSTERONE, AGE));
        assertEquals(null, of("E019", TESTOSTERONE, age("17", ONE)));
        assertEquals(null, of("E019", TESTOSTERONE, age("17.9", ONE)));
        assertEquals(null, of("E019", TESTOSTERONE));
        assertEquals(null, of("E019", TESTOSTERONE, age("30", TWO)));
        // Androgen excess counts at every age.
        ClinicalInput periods = menstrual("m", "OLIGOMENORRHEA", ONE);
        assertEquals("OUTSTANDING", of("E018", periods, AGE));
        assertEquals("OUTSTANDING", of("E018", periods, age("17", ONE)));
        assertEquals(null, of("E018", periods));
        // Nothing is present, the criterion is met, or the feature is no longer open.
        assertEquals(null, of("E019", AGE));
        assertEquals(null, of("E018", menstrual("m", "IRREGULAR", ONE), AGE));
        assertEquals(null, of("E019", TESTOSTERONE, periods, AGE));
        assertEquals(null, of("E019", TESTOSTERONE, AGE,
                finding("u", "imaging.pcom_report", InformationState.NEGATIVE, ONE)));
        assertEquals(null, of("E018", periods, age("17", ONE),
                finding("h", "symptom.hirsutism", InformationState.POSITIVE, ONE)));
        // An unknown feature is as open as an unrecorded one.
        assertEquals("OUTSTANDING", of("E019", TESTOSTERONE, AGE,
                finding("u", "imaging.pcom_report", InformationState.UNKNOWN, ONE)));
        // The question is about the feature of the cause to consider.
        AssessmentResult result = service.evaluate(caseWith(TESTOSTERONE, AGE));
        var question = result.unresolvedTargets().stream().filter(target -> target.targetId().equals(PCOM))
                .findFirst().orElseThrow();
        assertTrue(question.bases().contains(Basis.GROUP_2_CANDIDATE));
        assertEquals(List.of("t"), question.upstreamInputIds());
    }

    @Test
    void underTheLimitTheUltrasoundIsStillSuggestedForEndometriosis() {
        AssessmentResult result = service.evaluate(caseWith(TESTOSTERONE, PAIN, age("17", ONE)));
        assertEquals("OUTSTANDING", of("E043", result));
        assertEquals(null, of("E019", result));
        assertEquals(1, ultrasound(result).size());
    }

    /** Criteria 7 and 8: every other suggestion of the case is unchanged. */
    @Test
    void lowFshWithholdsOnlyTheTwoTestsOfItsRule() {
        ClinicalInput periods = menstrual("m", "OLIGOMENORRHEA", ONE);
        AssessmentResult without = service.evaluate(caseWith(periods, PAIN, AGE));
        for (ClinicalInput low : List.of(LOW_FSH, classified("e2", "lab.estradiol_result", "LOW", ONE))) {
            AssessmentResult with = service.evaluate(caseWith(periods, PAIN, AGE, low));
            Set<String> expected = new TreeSet<>(statuses(without));
            assertTrue(expected.removeAll(Set.of("E018 OUTSTANDING", "E019 OUTSTANDING")));
            expected.addAll(Set.of("E018 WITHHELD", "E019 WITHHELD"));
            assertEquals(expected, statuses(with));
            assertEquals("OUTSTANDING", of("E043", with));
            for (QuestionStatus status : questions(with)) {
                boolean withheld = status.status() == Status.WITHHELD;
                assertEquals(withheld ? List.of(low.id()) : List.of(), status.withheldBy());
                if (withheld) assertEquals("SRC-003", status.link().withheldWhen().sourceReference());
            }
            assertTrue(with.investigations().alternatives().stream().flatMap(option -> option.covering().stream())
                    .noneMatch(status -> status.status() != Status.OUTSTANDING));
        }
        // Performed and Not applicable come first, for every question of the ultrasound.
        String ultrasound = "investigation.pelvic_ultrasound";
        AssessmentResult performed = service.evaluate(caseWith(periods, PAIN, AGE, LOW_FSH, investigation("i",
                ultrasound, ONE, Applicability.APPLICABLE, Performance.PERFORMED, null)));
        assertEquals("PERFORMED", of("E019", performed));
        assertEquals("PERFORMED", of("E043", performed));
        assertEquals("WITHHELD", of("E018", performed));
        assertEquals("NOT_APPLICABLE", of("E019", service.evaluate(caseWith(periods, AGE, LOW_FSH, investigation("i",
                ultrasound, ONE, Applicability.KNOWN_NOT_APPLICABLE, null, null)))));
    }

    /** Criterion 4. */
    @Test
    void fshAloneLeavesTheMeasurementSuggestedAndNamesLh() {
        ClinicalInput periods = menstrual("m", "OLIGOMENORRHEA", ONE);
        ClinicalInput fsh = classified("fsh", "lab.fsh_result", "NORMAL", ONE);
        QuestionStatus status = question("E070", service.evaluate(caseWith(periods, fsh)));
        assertEquals(Status.OUTSTANDING, status.status());
        assertEquals(List.of("lab.lh_result"), status.missingInputKeys());
        assertEquals("RESULT_RECORDED", of("E070", periods, fsh, classified("lh", "lab.lh_result", "NORMAL", ONE)));
    }

    /** Criterion 3, for each step a fresh evaluation of the whole case. */
    @Test
    void aSuggestionEndsWithARecordAndReturnsWithoutIt() {
        String ultrasound = "investigation.pelvic_ultrasound";
        ClinicalInput notPerformed = investigation("n", ultrasound, ONE, Applicability.APPLICABLE,
                Performance.NOT_PERFORMED, null);
        ClinicalInput performed = investigation("p", ultrasound, ONE, Applicability.APPLICABLE,
                Performance.PERFORMED, null);
        AssessmentResult before = service.evaluate(caseWith(PAIN));
        assertEquals("OUTSTANDING", of("E043", before));
        assertEquals("OUTSTANDING", of("E043", PAIN, notPerformed));
        assertEquals("OUTSTANDING", of("E043", PAIN, investigation("x", ultrasound, ONE, Applicability.UNKNOWN,
                Performance.UNKNOWN, null)));
        assertEquals("PERFORMED", of("E043", PAIN, performed));
        assertEquals("NOT_APPLICABLE", of("E043", PAIN, investigation("a", ultrasound, ONE,
                Applicability.KNOWN_NOT_APPLICABLE, null, null)));
        assertEquals("RECORD_UNCLEAR", of("E043", PAIN, notPerformed, performed));
        assertEquals(before, service.evaluate(caseWith(PAIN)));
        // Removing the finding that made it relevant removes the investigation. Its record and conflict stay.
        AssessmentResult conflict = service.evaluate(caseWith(notPerformed, performed));
        assertEquals(Set.of(), statuses(conflict));
        assertEquals(1, conflict.recordConflicts().size());
        // The related result ends the suggestion for its own question only.
        assertEquals("OUTSTANDING", of("E043", PAIN, OVARIES));
    }

    @Test
    void theOrderOfTheRecordsChangesNoStatus() {
        List<ClinicalInput> inputs = new ArrayList<>(List.of(menstrual("m", "OLIGOMENORRHEA", ONE), PAIN, AGE,
                LOW_FSH, classified("p", "lab.prolactin_result", "RAISED", ONE)));
        Set<String> expected = statuses(inputs.toArray(ClinicalInput[]::new));
        for (int i = 0; i < inputs.size(); i++) {
            java.util.Collections.rotate(inputs, 1);
            assertEquals(expected, statuses(inputs.toArray(ClinicalInput[]::new)));
        }
    }

    @Test
    void eachPartnerHasOnlyTheirOwnRelevantInvestigations() {
        AssessmentResult result = service.evaluate(caseWith(classified("p1", "lab.prolactin_result", "RAISED", ONE),
                classified("p2", "lab.prolactin_result", "RAISED", TWO)));
        assertTrue(result.investigations().investigations().stream()
                .allMatch(investigation -> investigation.subject() == ONE.subject()));
        for (var link : result.investigations().relevantLinks()) assertEquals(List.of("p1"), link.inputIds());
    }

    /** Amendment 3.1, indication: the symptom leads to the measurement, for the partner who has it. */
    @Test
    void anIndicatingSymptomMakesTheMeasurementRelevantWhileItHasNoResult() {
        for (SubjectAttribution partner : List.of(ONE, TWO)) {
            ClinicalInput discharge = finding("g", "symptom.galactorrhea", InformationState.POSITIVE, partner);
            AssessmentResult result = service.evaluate(caseWith(discharge));
            assertEquals("OUTSTANDING", of("E025", result));
            assertEquals(partner.subject(), question("E025", result).subject());
            var link = result.investigations().relevantLinks().stream()
                    .filter(relevant -> relevant.link().edgeId().equals("E025")).findFirst().orElseThrow();
            assertEquals(List.of("g"), link.inputIds());
            assertEquals(List.of("E060"), link.edgeIds());
            // The symptom is not a result, and the other partner's result says nothing about this partner.
            assertTrue(result.investigations().investigations().stream()
                    .allMatch(investigation -> investigation.relatedResults().isEmpty()));
            SubjectAttribution other = partner == ONE ? TWO : ONE;
            assertEquals("OUTSTANDING", of("E025", discharge,
                    classified("p", "lab.prolactin_result", "NORMAL", other)));
            // Any recorded result ends the indication, also one without a classification.
            for (String value : List.of("LOW", "NORMAL", "RAISED", "not classified")) {
                assertNull(of("E025", discharge, classified("p", "lab.prolactin_result", value, partner)), value);
            }
            assertEquals("OUTSTANDING", of("E025", discharge,
                    finding("p", "lab.prolactin_result", InformationState.UNKNOWN, partner)));
        }
    }

    @Test
    void onlyAPresentSymptomIsAnIndication() {
        for (InformationState state : List.of(InformationState.NEGATIVE, InformationState.UNKNOWN,
                InformationState.NOT_ASSESSED)) {
            assertEquals(Set.of(), statuses(finding("g", "symptom.galactorrhea", state, ONE)), state.name());
        }
        assertEquals(Set.of(), statuses(finding("g1", "symptom.galactorrhea", InformationState.POSITIVE, ONE),
                finding("g2", "symptom.galactorrhea", InformationState.NEGATIVE, ONE)));
    }

    /** Infrequent periods keep their own rule. With galactorrhea both reasons are named. */
    @Test
    void anIndicationStandsBesideTheRuleOfAListedCause() {
        AssessmentResult both = service.evaluate(caseWith(menstrual("m", "OLIGOMENORRHEA", ONE),
                finding("g", "symptom.galactorrhea", InformationState.POSITIVE, ONE)));
        assertEquals(Set.of("LISTED_CAUSE", "SUPPORTED_CAUSE"), both.investigations().relevantLinks().stream()
                .filter(link -> link.link().edgeId().equals("E025")).map(link -> link.relevance().name())
                .collect(java.util.stream.Collectors.toSet()));
        assertEquals(1, questions(both).stream().filter(status -> status.link().edgeId().equals("E025")).count());
    }

    /** The code knows no symptom or test: another catalog entry with an indication behaves the same. */
    @Test
    void anIndicationWorksForAnyLink() {
        ClinicalInput infection = finding("c", "history.chlamydia_treatment", InformationState.POSITIVE, ONE);
        ClinicalInput ectopic = finding("e", "history.ectopic_pregnancy", InformationState.POSITIVE, ONE);
        AssessmentService service = synthetic("E041", RelevanceRule.LISTED_CAUSE, null,
                new Indication("E056", "SRC-006", "p. 1"));
        assertEquals(Set.of("E041 OUTSTANDING"), statuses(service.evaluate(caseWith(infection))));
        // Tubal factor is supported here too, but by another relationship than the indicating one.
        assertEquals(Set.of(), statuses(service.evaluate(caseWith(ectopic))));
    }

    /** The rule belongs to the catalog entry: the same link behaves as another rule says. */
    @Test
    void theRuleOfTheEntryDecidesForAnyLink() {
        ClinicalInput prolactin = classified("p", "lab.prolactin_result", "RAISED", ONE);
        for (RelevanceRule rule : RelevanceRule.values()) {
            // Hyperprolactinemia is supported, not listed for anything established here, and E025 has no condition.
            assertEquals(rule == RelevanceRule.OPEN_CAUSE ? Set.of("E025 RESULT_RECORDED") : Set.of(),
                    statuses(synthetic("E025", rule, null).evaluate(caseWith(prolactin))), rule.name());
            // Endometriosis is supported. The graph lists it for nothing.
            assertEquals(rule == RelevanceRule.OPEN_CAUSE ? Set.of("E043 OUTSTANDING") : Set.of(),
                    statuses(synthetic("E043", rule, null).evaluate(caseWith(PAIN))), rule.name());
        }
        // Raised TSH only raises consideration, which is enough for the rule of an open cause.
        ClinicalInput tsh = classified("s", "lab.tsh_result", "RAISED", ONE);
        assertEquals(Set.of("E032 RESULT_RECORDED"),
                statuses(synthetic("E032", RelevanceRule.OPEN_CAUSE, null).evaluate(caseWith(tsh))));
        // Without the marker, a finding is not a cause and its test is not relevant.
        assertEquals(Set.of(), statuses(synthetic("E019", RelevanceRule.OPEN_CAUSE, null)
                .evaluate(caseWith(TESTOSTERONE, AGE))));
        assertEquals(Set.of("E019 OUTSTANDING"), statuses(synthetic("E019", RelevanceRule.OPEN_CAUSE, "LG006")
                .evaluate(caseWith(TESTOSTERONE, AGE))));
    }

    private AssessmentService synthetic(String edgeId, RelevanceRule rule, String group) {
        return synthetic(edgeId, rule, group, null);
    }

    private AssessmentService synthetic(String edgeId, RelevanceRule rule, String group, Indication indication) {
        Entry real = catalog.entries().stream().filter(entry -> entry.edgeId().equals(edgeId)).findFirst().orElseThrow();
        Entry changed = new Entry(real.edgeId(), real.investigationId(), real.targetId(), real.sourceReferences(),
                real.catalogueInclusion(), real.discoveryAuthorization(), real.subjectApplicabilityAuthorization(),
                real.resultInterpretationAuthorization(), null, rule, group, null,
                indication);
        return SyntheticAssessments.service(new InvestigationTargetMappingCatalog("test", "1", catalog.graphId(),
                catalog.graphVersion(), List.of(changed), catalog.resultAssociations()), graph, mapping, engine,
                relationships, groups, aggregator, policy, conditions, builder);
    }

    private Set<String> statuses(ClinicalInput... inputs) {
        return statuses(service.evaluate(caseWith(inputs)));
    }

    private static Set<String> statuses(AssessmentResult result) {
        Set<String> statuses = new TreeSet<>();
        questions(result).forEach(status -> statuses.add(status.link().edgeId() + " " + status.status()));
        return statuses;
    }

    private static List<QuestionStatus> questions(AssessmentResult result) {
        return result.investigations().investigations().stream()
                .flatMap(investigation -> investigation.questions().stream()).toList();
    }

    private static List<QuestionStatus> ultrasound(AssessmentResult result) {
        return questions(result).stream()
                .filter(status -> status.link().investigationId().equals("PELVIC_ULTRASOUND")).toList();
    }

    private String of(String edgeId, ClinicalInput... inputs) {
        return of(edgeId, service.evaluate(caseWith(inputs)));
    }

    /** The status of the link, or {@code null} if it is not relevant. */
    private static String of(String edgeId, AssessmentResult result) {
        QuestionStatus status = question(edgeId, result);
        return status == null ? null : status.status().name();
    }

    private static QuestionStatus question(String edgeId, AssessmentResult result) {
        return questions(result).stream().filter(status -> status.link().edgeId().equals(edgeId)).findFirst()
                .orElse(null);
    }

    private static ClinicalInput classified(String id, String concept, String value, SubjectAttribution subject) {
        ClinicalInput plain = finding(id, concept, InformationState.POSITIVE, subject);
        return new ClinicalInput(id, concept, plain.state(), JsonMapper.builder().build().createObjectNode()
                .put("classification", value), subject, plain.provenance());
    }
}
