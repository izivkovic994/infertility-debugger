package com.infertilitydebugger.backend.reasoning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.CoupleContext;
import com.infertilitydebugger.backend.casemodel.EvaluationContext;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.Partner;
import com.infertilitydebugger.backend.casemodel.PartnerSlot;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.MappingCatalogLoader;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.mapping.VocabularyRegistryLoader;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class RelationshipEvaluatorTests {
    private static final Path GRAPH = Path.of("..", "fertility-knowledge-graph", "fertility-knowledge-graph.json");
    private static final Path POLICY = Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.json");
    private static final Path POLICY_SCHEMA = Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.schema.json");
    private final JsonMapper mapper = JsonMapper.builder().build();
    private KnowledgeGraph graph;
    private RelationshipEvaluator evaluator;
    private LogicalGroupEvaluator groups;

    @BeforeEach
    void setUp() {
        graph = new GraphLoader(mapper).load(GRAPH);
        var catalog = new MappingCatalogLoader(mapper).load(
                new ClassPathResource("mappings/clinical-input-to-graph-v2.json"),
                new ClassPathResource("mappings/clinical-input-to-graph-v2.schema.json"), graph);
        MappingRegistry registry = new MappingRegistry(catalog);
        var vocabulary = new VocabularyRegistryLoader(mapper).load(
                new ClassPathResource("clinical-inputs/clinical-input-value-vocabularies-v1.json"),
                new ClassPathResource("clinical-inputs/clinical-input-value-vocabularies-v1.schema.json"));
        var policy = new RelationshipEligibilityPolicyLoader(mapper).load(POLICY, POLICY_SCHEMA, graph);
        evaluator = new RelationshipEvaluator(graph, policy, registry, new ConditionEvaluator(registry, vocabulary));
        groups = new LogicalGroupEvaluator();
    }

    @Test
    void samePartnerPresentConditionIsSatisfiedWithoutConfirmingTarget() {
        var result = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("d1", "symptom.dysmenorrhea", InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EdgeEligibilityDisposition.ELIGIBLE_PERSON, result.eligibilityDisposition());
        assertEquals(EvaluationOutcome.SATISFIED, result.conditionOutcome());
        assertEquals(EvaluationOutcome.SATISFIED, result.outcome());
        assertEquals(List.of("d1"), result.contributingInputs().stream().map(ClinicalInput::id).toList());
    }

    @Test
    void otherPartnerInputCannotSatisfyPersonEdge() {
        var result = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("d1", "symptom.dysmenorrhea", InformationState.POSITIVE, SubjectAttribution.partnerTwo())));
        assertEquals(EvaluationOutcome.INDETERMINATE, result.outcome());
        assertTrue(result.contributingInputs().isEmpty());
        assertEquals(List.of("d1"), result.excludedInputs().stream().map(ClinicalInput::id).toList());
        var trace = result.inputTraces().getFirst();
        assertEquals(EdgeEvaluationResult.InputApplicabilityDisposition.NOT_EVALUABLE,
                trace.applicabilityDisposition());
        assertEquals("d1", trace.input().id());
        assertEquals(SubjectAttribution.Subject.PARTNER_TWO, trace.input().attribution().subject());
        assertEquals(InformationState.POSITIVE, trace.input().state());
        assertEquals(Instant.parse("2026-12-22T10:00:00Z"), trace.input().provenance().recordedAt());
        assertEquals("d1", trace.input().provenance().sourceReference());
    }

    @Test
    void coupleInputIsNotConvertedToPersonInput() {
        var result = evaluator.evaluate("E053", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("dd", "symptom.deep_dyspareunia", InformationState.POSITIVE, SubjectAttribution.couple())));
        assertEquals(EvaluationOutcome.INDETERMINATE, result.outcome());
        assertTrue(result.contributingInputs().isEmpty());
        assertEquals(1, result.excludedInputs().size());
    }

    @Test
    void coupleEdgesUseTheEligiblePartnerAndDoNotAggregateTarget() {
        var result = evaluator.evaluate("E045", SubjectAttribution.Subject.COUPLE, caseWith(
                input("m1", "history.menstrual_pattern", InformationState.POSITIVE, SubjectAttribution.partnerOne()),
                input("m2", "history.menstrual_pattern", InformationState.NEGATIVE, SubjectAttribution.partnerTwo())));
        assertEquals(EdgeEligibilityDisposition.ELIGIBLE_COUPLE, result.eligibilityDisposition());
        assertEquals(EvaluationOutcome.UNSUPPORTED, result.outcome());
        assertEquals(List.of("m1"), result.contributingInputs().stream().map(ClinicalInput::id).toList());
        assertEquals(List.of("m2"), result.excludedInputs().stream().map(ClinicalInput::id).toList());
        assertFalse(result.explanation().isBlank());
        assertEquals("MENSTRUAL_PATTERN", result.graphEdge().source());
        assertEquals("UNEXPLAINED_INFERTILITY", result.graphEdge().target());
        assertEquals(KnowledgeGraph.RelationshipType.SUPPORTS, result.graphEdge().type());
        assertFalse(result.graphEdge().description().isBlank());
        assertFalse(result.graphEdge().evidence().isEmpty());
        assertEquals(2, result.inputTraces().size());
        assertTrue(result.inputTraces().stream().allMatch(trace ->
                trace.mappingStatus() == MappingStatus.MAPPED));
        assertEquals(List.of("m1", "m2"),
                result.inputTraces().stream().map(trace -> trace.input().id()).toList());
    }

    @Test
    void coupleInvestigationIdentityIsNotMistakenForAResult() {
        var result = evaluator.evaluate("E049", SubjectAttribution.Subject.COUPLE,
                caseWith(input("sa", "investigation.semen_analysis", InformationState.POSITIVE,
                        SubjectAttribution.partnerOne())));
        assertEquals(EdgeEligibilityDisposition.ELIGIBLE_COUPLE, result.eligibilityDisposition());
        assertEquals(EvaluationOutcome.UNSUPPORTED, result.outcome());
        assertTrue(result.contributingInputs().isEmpty());
        assertEquals(List.of("sa"), result.excludedInputs().stream().map(ClinicalInput::id).toList());
    }

    @Test
    void structuralAndUnresolvedPoliciesDoNotBecomeClinicalNegatives() {
        var structural = evaluator.evaluate("E006", SubjectAttribution.Subject.PARTNER_ONE, caseWith());
        var unresolved = evaluator.evaluate("E004", SubjectAttribution.Subject.PARTNER_ONE, caseWith());
        assertEquals(EvaluationOutcome.UNSUPPORTED, structural.outcome());
        assertEquals(EvaluationOutcome.UNSUPPORTED, unresolved.outcome());
        assertNotSame(EvaluationOutcome.NOT_SATISFIED, structural.outcome());
    }

    @Test
    void presentConditionKeepsNegativeUnknownMissingAndUnassessedDistinct() {
        assertEquals(EvaluationOutcome.NOT_SATISFIED, evaluateSymptom(InformationState.NEGATIVE));
        assertEquals(EvaluationOutcome.INDETERMINATE, evaluateSymptom(InformationState.UNKNOWN));
        assertEquals(EvaluationOutcome.INDETERMINATE, evaluateSymptom(InformationState.MISSING_NOT_RECORDED));
        assertEquals(EvaluationOutcome.INDETERMINATE, evaluateSymptom(InformationState.NOT_ASSESSED));
        assertEquals(EvaluationOutcome.NOT_EVALUABLE, evaluateSymptom(InformationState.NOT_APPLICABLE));
        var notApplicable = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("na", "symptom.dysmenorrhea", InformationState.NOT_APPLICABLE,
                        SubjectAttribution.partnerOne())));
        assertEquals(EdgeEvaluationResult.InputApplicabilityDisposition.ELIGIBLE,
                notApplicable.inputTraces().getFirst().applicabilityDisposition());
        assertEquals(EvaluationOutcome.NOT_EVALUABLE, notApplicable.outcome());
    }

    @Test
    void onlyApprovedMappedFieldAndOperatorAreUsed() {
        assertEquals(EvaluationOutcome.SATISFIED, evaluateSymptom(InformationState.POSITIVE));
        var e053 = evaluator.evaluate("E053", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("dd", "symptom.deep_dyspareunia", InformationState.POSITIVE,
                        SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.SATISFIED, e053.conditionOutcome());
        var otherKey = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("wrong", "symptom.acne", InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.INDETERMINATE, otherKey.outcome());
    }

    @Test
    void repeatedAndConflictingRecordsRemainSeparate() {
        var repeated = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE, caseWith(
                input("d1", "symptom.dysmenorrhea", InformationState.POSITIVE, SubjectAttribution.partnerOne()),
                input("d2", "symptom.dysmenorrhea", InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.SATISFIED, repeated.outcome());
        assertEquals(List.of("d1", "d2"), repeated.contributingInputs().stream().map(ClinicalInput::id).toList());
        var conflict = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE, caseWith(
                input("d1", "symptom.dysmenorrhea", InformationState.POSITIVE, SubjectAttribution.partnerOne()),
                input("d2", "symptom.dysmenorrhea", InformationState.NEGATIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.INDETERMINATE, conflict.outcome());
        assertEquals(2, conflict.contributingInputs().size());
    }

    @Test
    void investigationIdentityOrPerformanceDoesNotCreateResult() {
        var result = evaluator.evaluate("E002", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("ov", "investigation.ovulation_assessment", InformationState.POSITIVE,
                        SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.UNSUPPORTED, result.outcome());
        assertTrue(result.contributingInputs().isEmpty());
        assertEquals(List.of("ov"), result.excludedInputs().stream().map(ClinicalInput::id).toList());
    }

    @Test
    void unresolvedAttributionProducesIndeterminateNotNotSatisfied() {
        var result = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("u1", "symptom.dysmenorrhea", InformationState.POSITIVE,
                        SubjectAttribution.unresolved())));
        assertEquals(EvaluationOutcome.INDETERMINATE, result.outcome());
        assertTrue(result.contributingInputs().isEmpty());
        assertEquals(List.of("u1"), result.excludedInputs().stream().map(ClinicalInput::id).toList());
        assertEquals(SubjectAttribution.Subject.UNRESOLVED,
                result.excludedInputs().getFirst().attribution().subject());
        assertEquals(EdgeEvaluationResult.InputApplicabilityDisposition.INDETERMINATE,
                result.inputTraces().getFirst().applicabilityDisposition());
    }

    @Test
    void unresolvedPolicyScopeIsUnsupportedInInputTraceNotKnownInapplicable() {
        var result = evaluator.evaluate("E004", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("energy-context", "context.reported_diet_exercise_training",
                        InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.UNSUPPORTED, result.outcome());
        assertEquals(EdgeEligibilityDisposition.UNRESOLVED, result.eligibilityDisposition());
        assertEquals(EdgeEvaluationResult.InputApplicabilityDisposition.UNSUPPORTED,
                result.inputTraces().getFirst().applicabilityDisposition());
        assertNotSame(EvaluationOutcome.NOT_SATISFIED, result.outcome());
    }

    @Test
    void mappedUnmappedAndOutOfContractInputsRemainSeparatelyRepresented() {
        var result = evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE, caseWith(
                input("m", "symptom.dysmenorrhea", InformationState.POSITIVE, SubjectAttribution.partnerOne()),
                input("n", "symptom.acne", InformationState.POSITIVE, SubjectAttribution.partnerOne()),
                input("o", "not.in.approved.catalog", InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(MappingStatus.MAPPED,
                result.inputTraces().stream().filter(trace -> trace.input().id().equals("m"))
                        .findFirst().orElseThrow().mappingStatus());
        assertEquals(MappingStatus.UNMAPPED,
                result.inputTraces().stream().filter(trace -> trace.input().id().equals("n"))
                        .findFirst().orElseThrow().mappingStatus());
        assertEquals(MappingStatus.OUT_OF_CONTRACT,
                result.inputTraces().stream().filter(trace -> trace.input().id().equals("o"))
                        .findFirst().orElseThrow().mappingStatus());
    }

    @Test
    void allFiveCoupleEligibleEdgesPreservePartnerResultsAndRemainUnresolved() {
        List<String[]> edges = List.of(
                new String[]{"E045", "history.menstrual_pattern"},
                new String[]{"E046", "investigation.ovulation_assessment"},
                new String[]{"E047", "investigation.tubal_patency_assessment"},
                new String[]{"E048", "investigation.pelvic_ultrasound"},
                new String[]{"E049", "investigation.semen_analysis"});
        for (String[] edge : edges) {
            var one = evaluator.evaluate(edge[0], SubjectAttribution.Subject.COUPLE, caseWith(
                    input("p1-" + edge[0], edge[1], InformationState.POSITIVE, SubjectAttribution.partnerOne())));
            var two = evaluator.evaluate(edge[0], SubjectAttribution.Subject.COUPLE, caseWith(
                    input("p2-" + edge[0], edge[1], InformationState.POSITIVE, SubjectAttribution.partnerTwo())));
            var couple = evaluator.evaluate(edge[0], SubjectAttribution.Subject.COUPLE, caseWith(
                    input("c-" + edge[0], edge[1], InformationState.POSITIVE, SubjectAttribution.couple())));
            assertEquals(EdgeEligibilityDisposition.ELIGIBLE_COUPLE, one.eligibilityDisposition());
            assertEquals(EdgeEligibilityDisposition.ELIGIBLE_COUPLE, two.eligibilityDisposition());
            assertEquals(EvaluationOutcome.UNSUPPORTED, one.outcome());
            assertEquals(EvaluationOutcome.UNSUPPORTED, two.outcome());
            assertTrue(one.inputTraces().stream()
                    .anyMatch(trace -> trace.input().id().equals("p1-" + edge[0])
                            && trace.input().attribution().subject() == SubjectAttribution.Subject.PARTNER_ONE));
            assertTrue(two.inputTraces().stream()
                    .anyMatch(trace -> trace.input().id().equals("p2-" + edge[0])
                            && trace.input().attribution().subject() == SubjectAttribution.Subject.PARTNER_TWO));
            assertTrue(couple.contributingInputs().isEmpty());
            assertEquals("UNEXPLAINED_INFERTILITY", one.graphEdge().target());
            assertEquals(EdgeEvaluationResult.ProcessingStatus.RELEVANT_BUT_UNRESOLVED,
                    one.processingStatus());
            assertEquals("PARTNER_ONE", one.inputTraces().getFirst().input().attribution().subject().name());
            assertEquals("PARTNER_TWO", two.inputTraces().getFirst().input().attribution().subject().name());
            assertEquals(InformationState.POSITIVE, one.inputTraces().getFirst().input().state());
            assertFalse(one.inputTraces().getFirst().input().provenance().recordedAt().toString().isBlank());
        }
    }

    @Test
    void semenAnalysisAppliesToTheMalePartnerOnly() {
        var clinicalCase = caseWith(input("semen", "investigation.semen_analysis", InformationState.POSITIVE,
                SubjectAttribution.partnerTwo()));
        var other = evaluator.evaluate("E042", SubjectAttribution.Subject.PARTNER_ONE, clinicalCase);
        assertEquals(SubjectAttribution.Subject.PARTNER_ONE, other.evaluatedSubject());
        assertEquals(EvaluationOutcome.NOT_EVALUABLE, other.outcome());
        assertTrue(other.contributingInputs().isEmpty());
        assertEquals(List.of("semen"), other.excludedInputs().stream().map(ClinicalInput::id).toList());
        assertEquals(EdgeEvaluationResult.InputApplicabilityDisposition.NOT_EVALUABLE,
                other.inputTraces().getFirst().applicabilityDisposition());

        var provider = evaluator.evaluate("E042", SubjectAttribution.Subject.PARTNER_TWO, clinicalCase);
        assertEquals(SubjectAttribution.Subject.PARTNER_TWO, provider.evaluatedSubject());
        assertEquals(EvaluationOutcome.UNSUPPORTED, provider.outcome());
        assertEquals(EdgeEvaluationResult.InputApplicabilityDisposition.ELIGIBLE,
                provider.inputTraces().getFirst().applicabilityDisposition());
    }

    @Test
    void orGroupUsesApprovedOutcomePrecedence() {
        assertEquals(EvaluationOutcome.SATISFIED, groups.evaluateOr(List.of(
                EvaluationOutcome.NOT_SATISFIED, EvaluationOutcome.SATISFIED)));
        assertEquals(EvaluationOutcome.UNSUPPORTED, groups.evaluateOr(List.of(
                EvaluationOutcome.NOT_SATISFIED, EvaluationOutcome.UNSUPPORTED)));
        assertEquals(EvaluationOutcome.INDETERMINATE, groups.evaluateOr(List.of(
                EvaluationOutcome.NOT_SATISFIED, EvaluationOutcome.INDETERMINATE)));
        assertEquals(EvaluationOutcome.NOT_EVALUABLE, groups.evaluateOr(List.of(
                EvaluationOutcome.NOT_EVALUABLE, EvaluationOutcome.NOT_EVALUABLE)));
        assertEquals(EvaluationOutcome.NOT_SATISFIED, groups.evaluateOr(List.of(
                EvaluationOutcome.NOT_SATISFIED, EvaluationOutcome.NOT_EVALUABLE)));
        var lg001 = graph.logicalGroups().stream().filter(group -> group.id().equals("LG001")).findFirst().orElseThrow();
        assertEquals(EvaluationOutcome.SATISFIED, groups.evaluate(lg001, java.util.Map.of(
                "E014", EvaluationOutcome.SATISFIED, "E015", EvaluationOutcome.UNSUPPORTED)));
        assertEquals(EvaluationOutcome.UNSUPPORTED, groups.evaluate(lg001, java.util.Map.of(
                "E014", EvaluationOutcome.NOT_SATISFIED, "E015", EvaluationOutcome.UNSUPPORTED)));
    }

    @Test
    void e001RecognizesQualifyingAndNonqualifyingClassifications() {
        var qualifying = evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(menstrualInput("m1", "OLIGOMENORRHEA",
                        InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.SATISFIED, qualifying.conditionOutcome());
        assertEquals(EvaluationOutcome.SATISFIED, qualifying.outcome());
        assertNotNull(qualifying.derivedConceptResult());
        assertEquals("OVULATORY_DYSFUNCTION", qualifying.derivedConceptResult().targetConcept());

        var regular = evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(menstrualInput("m2", "REGULAR",
                        InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.NOT_SATISFIED, regular.conditionOutcome());
        assertEquals(EvaluationOutcome.INDETERMINATE, regular.outcome());
        assertNull(regular.derivedConceptResult());

        var unknown = evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(menstrualInput("m3", "NEW_UNKNOWN_VALUE",
                        InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.UNSUPPORTED, unknown.conditionOutcome());
        assertEquals(EvaluationOutcome.UNSUPPORTED, unknown.outcome());
        assertNull(unknown.derivedConceptResult());
    }

    @Test
    void e001PreservesInformationStatesAndMissingOrMalformedValues() {
        assertEquals(EvaluationOutcome.INDETERMINATE,
                evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_ONE,
                        caseWith(menstrualInput("n1", null,
                                InformationState.POSITIVE, SubjectAttribution.partnerOne()))).outcome());
        assertEquals(EvaluationOutcome.INDETERMINATE,
                evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_ONE,
                        caseWith(menstrualInput("n2", "AMENORRHEA",
                                InformationState.NEGATIVE, SubjectAttribution.partnerOne()))).outcome());
        assertEquals(EvaluationOutcome.UNSUPPORTED,
                evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_ONE,
                        caseWith(menstrualInput("n3", 42,
                                InformationState.POSITIVE, SubjectAttribution.partnerOne()))).outcome());
    }

    @Test
    void e001DerivedResultRequiresSamePartnerAndNoTraversalAvailability() {
        var wrongPartner = evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_TWO,
                caseWith(menstrualInput("m1", "OLIGOMENORRHEA",
                        InformationState.POSITIVE, SubjectAttribution.partnerOne())));
        assertEquals(EvaluationOutcome.NOT_EVALUABLE, wrongPartner.outcome());
        assertNull(wrongPartner.derivedConceptResult());
    }

    @Test
    void e001NotApplicableHandlesAbsentValuesAndDetectsConflictingClassification() {
        ObjectNode nullClassification = mapper.createObjectNode().putNull("classification");
        for (JsonNode value : java.util.Arrays.asList(null, mapper.createObjectNode(),
                nullClassification, mapper.createArrayNode())) {
            assertEquals(EvaluationOutcome.NOT_EVALUABLE, notApplicableE001(value), String.valueOf(value));
        }
        assertEquals(EvaluationOutcome.INDETERMINATE,
                notApplicableE001(mapper.createObjectNode().put("classification", "AMENORRHEA")));
    }

    private EvaluationOutcome notApplicableE001(JsonNode value) {
        var input = new ClinicalInput("na", "history.menstrual_pattern", InformationState.NOT_APPLICABLE,
                value, SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.CLINICIAN_OBSERVED, "source", "na",
                        Instant.parse("2026-12-22T10:00:00Z"), null));
        return evaluator.evaluate("E001", SubjectAttribution.Subject.PARTNER_ONE, caseWith(input))
                .conditionOutcome();
    }

    private EvaluationOutcome evaluateSymptom(InformationState state) {
        return evaluator.evaluate("E052", SubjectAttribution.Subject.PARTNER_ONE,
                caseWith(input("d", "symptom.dysmenorrhea", state, SubjectAttribution.partnerOne()))).outcome();
    }

    private static ClinicalInput input(String id, String concept, InformationState state,
            SubjectAttribution attribution) {
        return new ClinicalInput(id, concept, state, null, attribution,
                new InputProvenance(InputProvenance.Origin.PATIENT_REPORTED, "source", id,
                        Instant.parse("2026-12-22T10:00:00Z"), null));
    }

    private ClinicalInput menstrualInput(String id, Object classification,
            InformationState state, SubjectAttribution attribution) {
        ObjectNode value = mapper.createObjectNode();
        if (classification != null) {
            value.set("classification", mapper.valueToTree(classification));
        }
        return new ClinicalInput(id, "history.menstrual_pattern", state, value, attribution,
                new InputProvenance(InputProvenance.Origin.CLINICIAN_OBSERVED,
                        "clinician-recorded menstrual history", id,
                        Instant.parse("2026-12-22T10:00:00Z"), null));
    }

    private static ClinicalCase caseWith(ClinicalInput... inputs) {
        List<ClinicalInput> one = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.PARTNER_ONE).toList();
        List<ClinicalInput> two = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.PARTNER_TWO).toList();
        List<ClinicalInput> couple = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.COUPLE).toList();
        List<ClinicalInput> unresolved = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.UNRESOLVED).toList();
        return new ClinicalCase("case", new Partner(PartnerSlot.PARTNER_ONE, "p1", one),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", two), new CoupleContext(couple), unresolved,
                new EvaluationContext(Instant.parse("2026-12-22T11:00:00Z"), "test"));
    }
}
