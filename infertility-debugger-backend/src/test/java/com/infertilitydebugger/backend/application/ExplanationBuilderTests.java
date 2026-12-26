package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.dysmenorrhea;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.investigation;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.menstrual;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.notPerformed;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.synthetic;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.traversal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentExplanation.CandidateExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EdgeTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InvestigationExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation.Code;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Authorization;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult.ProcessingStatus;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@SpringBootTest
class ExplanationBuilderTests {
    private static final Path REGISTRY = Path.of("..", "fertility-knowledge-graph", "data", "sources.json");

    @Autowired
    private AssessmentService service;
    @Autowired
    private ExplanationBuilder builder;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private GraphTraversalEngine engine;
    @Autowired
    private LogicalGroupEvaluator groupEvaluator;
    @Autowired
    private RelationshipEvaluator relationships;
    @Autowired
    private ConditionEvaluator conditions;
    @Autowired
    private CandidateAggregator aggregator;
    @Autowired
    private RelationshipEligibilityPolicy policy;
    @Autowired
    private CauseCoverage causes;
    @Autowired
    private CandidateCardBuilder cards;
    @Autowired
    private FurtherInformationBuilder furtherInformation;

    @TempDir
    Path directory;

    @Test
    void candidateLinksToOriginalInputMappingEdgeAndEvidence() {
        ClinicalInput input = dysmenorrhea("d1", InformationState.POSITIVE, ONE);
        AssessmentExplanation explanation = service.assess(caseWith(input));

        CandidateExplanation candidate = candidate(explanation, "ENDOMETRIOSIS");
        assertEquals(CandidateAggregator.CandidateCategory.GROUP_1_GRAPH_SUPPORTED_PROVISIONAL,
                candidate.presentation().category());
        assertEquals(List.of(Subject.PARTNER_ONE),
                candidate.reasoning().stream().map(reasoning -> reasoning.subject()).toList());
        EdgeTrace edge = candidate.reasoning().getFirst().edges().getFirst();
        assertEquals("E052", edge.edge().id());
        assertEquals("DYSMENORRHEA", edge.edge().source());
        assertEquals("ENDOMETRIOSIS", edge.edge().target());
        assertEquals(EvaluationOutcome.SATISFIED, edge.result().outcome());
        assertSame(input, edge.result().contributingInputs().getFirst());
        assertEquals(MappingStatus.MAPPED, edge.result().inputTraces().getFirst().mappingStatus());
        assertEquals(edge.edge().evidence(),
                edge.evidence().stream().map(evidence -> evidence.reference()).toList());
        assertEquals("SRC-008", edge.evidence().getFirst().source().sourceId());
        assertEquals(List.of("E052"), explanation.inputs().getFirst().reachedEdgeIds());
        assertEquals(List.of(Code.PROVISIONAL_DECISION_SUPPORT_ONLY), codes(candidate.limitations()));
    }

    @Test
    void everyReachedTraceLinksToOriginalInputsAndGraphEvidence() {
        var clinicalCase = caseWith(menstrual("m1", "AMENORRHEA", ONE),
                dysmenorrhea("d1", InformationState.UNKNOWN, TWO),
                finding("l1", "lab.lh_result", InformationState.POSITIVE, ONE));
        AssessmentExplanation explanation = service.assess(clinicalCase);

        List<EdgeTrace> reached = explanation.edgeTraces().stream().filter(t -> t.result() != null).toList();
        assertTrue(reached.size() > 3);
        for (EdgeTrace trace : reached) {
            assertFalse(trace.path().originalInputs().isEmpty());
            assertTrue(clinicalCase.allInputs().containsAll(trace.path().originalInputs()));
            assertTrue(trace.path().originalInputs().stream()
                    .allMatch(input -> input.attribution().subject() == trace.subject()));
            assertFalse(trace.evidence().isEmpty());
            assertTrue(trace.evidence().stream().allMatch(evidence -> evidence.source() != null));
        }
        for (CandidateExplanation candidate : explanation.candidates()) {
            assertFalse(candidate.reasoning().isEmpty());
            assertTrue(candidate.reasoning().stream().flatMap(reasoning -> reasoning.edges().stream())
                    .allMatch(trace -> reached.contains(trace) && !trace.path().originalInputs().isEmpty()));
        }
    }

    @Test
    void unreachedUnresolvedAndEvaluatedEdgesStayDistinctPerPartner() {
        AssessmentExplanation explanation = service.assess(caseWith(
                menstrual("m1", "OLIGOMENORRHEA", ONE), menstrual("m2", "NEW_UNKNOWN_VALUE", TWO)));

        assertEquals(ProcessingStatus.EVALUATED, only(explanation, "E001", Subject.PARTNER_ONE).status());
        EdgeTrace inapplicable = only(explanation, "E001", Subject.PARTNER_TWO);
        assertEquals(EvaluationOutcome.NOT_EVALUABLE, inapplicable.result().outcome());
        assertTrue(codes(inapplicable.limitations()).contains(Code.RELATIONSHIP_NOT_EVALUABLE));
        assertEquals(ProcessingStatus.EVALUATED, only(explanation, "E016", Subject.PARTNER_ONE).status());
        EdgeTrace unreached = only(explanation, "E016", Subject.PARTNER_TWO);
        assertEquals(ProcessingStatus.NOT_REACHED_OR_NOT_RELEVANT, unreached.status());
        assertNull(unreached.result());
        assertNull(unreached.path());
        assertFalse(codes(unreached.limitations()).contains(Code.RELATIONSHIP_UNSUPPORTED));
        for (Subject subject : List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO, Subject.COUPLE)) {
            assertEquals(graph.edges().size(), explanation.edgeTraces().stream()
                    .filter(trace -> trace.subject() == subject).map(trace -> trace.edge().id())
                    .distinct().count());
        }
    }

    @Test
    void derivedConceptKeepsItsUpstreamChain() {
        AssessmentExplanation explanation = service.assess(caseWith(menstrual("m1", "OLIGOMENORRHEA", ONE)));

        EdgeTrace e016 = candidate(explanation, "PCOS").reasoning().getFirst().edges().getFirst();
        assertEquals("E016", e016.edge().id());
        assertEquals(List.of("E001"), e016.path().edgePath());
        assertEquals("E001", e016.upstream().edge().id());
        assertSame(only(explanation, "E001", Subject.PARTNER_ONE), e016.upstream());
        assertEquals("OVULATORY_DYSFUNCTION", e016.path().derivedConceptResult().targetConcept());
        assertEquals("m1", e016.upstream().result().contributingInputs().getFirst().id());
    }

    @Test
    void equalResultsFromDifferentPathsStaySeparate() {
        var input = dysmenorrhea("d1", InformationState.POSITIVE, ONE);
        var first = synthetic(graph, "E052", EvaluationOutcome.SATISFIED, input, List.of("E006", "E007"));
        var second = synthetic(graph, "E052", EvaluationOutcome.SATISFIED, input, List.of("E071", "E007"));
        assertEquals(first.result(), second.result());

        AssessmentExplanation explanation = builder.build(
                service.evaluate(caseWith(input), traversal(first, second)));

        CandidateExplanation candidate = candidate(explanation, "ENDOMETRIOSIS");
        assertEquals(List.of(List.of("E006", "E007"), List.of("E071", "E007")),
                candidate.reasoning().getFirst().edges().stream().map(edge -> edge.path().edgePath()).toList());
        assertEquals(1, candidate.presentation().supportTraces().size());
    }

    @Test
    void groupExplanationShowsReachedAndUnreachedMembersForItsPartner() {
        var input = dysmenorrhea("i1", InformationState.POSITIVE, ONE);
        AssessmentExplanation explanation = builder.build(service.evaluate(caseWith(input),
                traversal(synthetic(graph, "E014", EvaluationOutcome.SATISFIED, input, List.of()))));

        var reasoning = candidate(explanation, "PCOS").reasoning();
        assertEquals(1, reasoning.size());
        assertEquals(Subject.PARTNER_ONE, reasoning.getFirst().subject());
        var group = reasoning.getFirst().groups().getFirst();
        assertEquals("LG001", group.group().result().groupId());
        assertSame(reasoning.getFirst().edges().getFirst(), group.reachedMembers().getFirst());
        assertTrue(group.limitations().contains(Limitation.of(Code.GROUP_MEMBER_NOT_REACHED, "LG001", "E015")));
        assertEquals("SRC-007", group.evidence().getFirst().source().sourceId());
    }

    @Test
    void conflictingRecordsStayVisibleWithoutChoosingOne() {
        AssessmentExplanation explanation = service.assess(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE),
                dysmenorrhea("d2", InformationState.NEGATIVE, ONE)));

        CandidateExplanation candidate = candidate(explanation, "ENDOMETRIOSIS");
        assertEquals(CandidateAggregator.CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
                candidate.presentation().category());
        assertTrue(candidate.limitations().contains(
                Limitation.of(Code.DIFFERING_RECORDS_INDETERMINATE, "d1", "d2")));
        assertEquals(List.of("ref-d1", "ref-d2"), candidate.reasoning().getFirst().edges().getFirst()
                .result().contributingInputs().stream()
                .map(input -> input.provenance().sourceReference()).toList());
    }

    @Test
    void informationStatesAndUnusedInputsAreRetainedExactlyAsRecorded() {
        List<ClinicalInput> inputs = new ArrayList<>();
        for (InformationState state : InformationState.values()) {
            inputs.add(finding("acne-" + state, "symptom.acne", state, ONE));
        }
        inputs.add(finding("x", "not.in.catalog", InformationState.POSITIVE, TWO));
        inputs.add(dysmenorrhea("u", InformationState.POSITIVE, SubjectAttribution.unresolved()));
        AssessmentExplanation explanation = service.assess(caseWith(inputs.toArray(ClinicalInput[]::new)));

        assertEquals(inputs, explanation.inputs().stream().map(trace -> trace.input()).toList());
        assertTrue(explanation.inputs().stream().allMatch(trace -> trace.reachedEdgeIds().isEmpty()));
        for (var trace : explanation.inputs().subList(0, InformationState.values().length)) {
            boolean notEstablished = switch (trace.input().state()) {
                case UNKNOWN, MISSING_NOT_RECORDED, NOT_ASSESSED -> true;
                case POSITIVE, NEGATIVE, NOT_APPLICABLE -> false;
            };
            assertTrue(codes(trace.limitations()).contains(Code.INPUT_UNMAPPED));
            assertEquals(notEstablished, codes(trace.limitations()).contains(Code.INFORMATION_NOT_ESTABLISHED));
        }
        assertEquals(List.of(Code.INPUT_OUT_OF_CONTRACT),
                codes(explanation.inputs().get(inputs.size() - 2).limitations()));
        assertEquals(List.of(Code.SUBJECT_UNRESOLVED), codes(explanation.inputs().getLast().limitations()));
    }

    @Test
    void coupleCandidateExplainsItsUnresolvedPolicyRelationships() {
        CandidateExplanation candidate = candidate(service.assess(caseWith(
                menstrual("m1", "REGULAR", ONE))), "UNEXPLAINED_INFERTILITY");

        assertTrue(candidate.presentation().provisional());
        assertTrue(candidate.presentation().supportTraces().isEmpty());
        assertEquals(List.of("E045"), candidate.reasoning().getFirst().edges().stream()
                .map(trace -> trace.edge().id()).toList());
        assertEquals("m1", candidate.reasoning().getFirst().edges().getFirst().path()
                .originalInputs().getFirst().id());
        assertEquals(List.of("E045", "E046", "E047", "E048", "E049"),
                candidate.policyRelationships().stream().map(trace -> trace.edge().id()).toList());
        assertTrue(candidate.policyRelationships().stream().allMatch(trace ->
                trace.status() == ProcessingStatus.NOT_REACHED_OR_NOT_RELEVANT && !trace.evidence().isEmpty()));
    }

    @Test
    void evidenceLimitationsAreExplicitAndNeverChangeOutcomes() throws IOException {
        JsonMapper mapper = JsonMapper.builder().build();
        ObjectNode registry = (ObjectNode) mapper.readTree(Files.readString(REGISTRY));
        ArrayNode sources = (ArrayNode) registry.path("sources");
        for (int i = sources.size() - 1; i >= 0; i--) {
            ObjectNode source = (ObjectNode) sources.get(i);
            switch (source.path("source_id").asString()) {
                case "SRC-008" -> source.putObject("source_material_availability")
                        .put("status", "AVAILABLE_LOCALLY");
                case "SRC-007" -> source.remove("source_material_availability");
                case "SRC-009" -> sources.remove(i);
                default -> { }
            }
        }
        Path file = directory.resolve("sources.json");
        Files.writeString(file, mapper.writeValueAsString(registry));
        var limitedBuilder = new ExplanationBuilder(graph, mapping, SourceRegistry.load(mapper, file), causes, cards,
                furtherInformation);

        AssessmentResult result = service.evaluate(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE), menstrual("m1", "OLIGOMENORRHEA", ONE)));
        AssessmentExplanation normal = builder.build(result);
        AssessmentExplanation limited = limitedBuilder.build(result);

        CandidateExplanation endometriosis = candidate(limited, "ENDOMETRIOSIS");
        assertTrue(endometriosis.limitations().contains(
                Limitation.of(Code.SOURCE_LOCATION_NOT_RECORDED, "SRC-008")));
        assertFalse(codes(endometriosis.limitations()).contains(Code.SOURCE_REGISTRY_ENTRY_INCOMPLETE));
        assertTrue(candidate(limited, "PCOS").limitations().contains(
                Limitation.of(Code.SOURCE_REGISTRY_ENTRY_INCOMPLETE, "SRC-007")));
        assertTrue(limited.edgeTraces().stream().flatMap(trace -> trace.limitations().stream())
                .anyMatch(Limitation.of(Code.SOURCE_NOT_REGISTERED, "SRC-009")::equals));
        assertEquals(normal.candidates().stream().map(CandidateExplanation::presentation).toList(),
                limited.candidates().stream().map(CandidateExplanation::presentation).toList());
        assertEquals(normal.edgeTraces().stream().map(EdgeTrace::result).toList(),
                limited.edgeTraces().stream().map(EdgeTrace::result).toList());
        assertEquals(candidate(normal, "ENDOMETRIOSIS").reasoning().getFirst().edges().getFirst()
                        .evidence().getFirst().reference(),
                endometriosis.reasoning().getFirst().edges().getFirst().evidence().getFirst().reference());
        assertTrue(codes(limited.limitations()).containsAll(List.of(Code.EVIDENCE_SOURCES_NOT_OPENED,
                Code.NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION)));
    }

    @Test
    void investigationExplanationKeepsTargetEdgeEvidenceAndLifecycleSeparate() {
        ClinicalInput ultrasound = notPerformed("u1", "investigation.pelvic_ultrasound", ONE);
        AssessmentExplanation explanation = service.assess(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE), ultrasound));

        InvestigationExplanation investigation = explanation.investigations().getFirst();
        assertEquals("PELVIC_ULTRASOUND", investigation.investigationId());
        assertEquals(Subject.PARTNER_ONE, investigation.subject());
        var question = investigation.questions().getFirst();
        assertEquals("ENDOMETRIOSIS", question.link().targetId());
        assertEquals("E043", question.link().edgeId());
        assertEquals("PELVIC_ULTRASOUND", question.link().investigationId());
        assertSame(ultrasound, investigation.records().getFirst().input());
        assertEquals(Status.OUTSTANDING, question.status());
        assertEquals(List.of(Code.NOT_AN_INSTRUCTION_TO_ORDER), codes(investigation.limitations()));
        // The evidence of the link stays available with its relationship.
        EdgeTrace link = explanation.edgeTraces().stream()
                .filter(trace -> trace.edge().id().equals("E043")).findFirst().orElseThrow();
        assertFalse(link.evidence().isEmpty());
        assertEquals(link.edge().evidence(), link.evidence().stream().map(evidence -> evidence.reference()).toList());
        assertEquals(List.of(false), explanation.coverage().alternatives().stream()
                .map(option -> option.tied()).toList());
        assertEquals("E043", explanation.coverage().alternatives().getFirst().covering()
                .getFirst().link().edgeId());
    }

    @Test
    void investigationLimitationsDistinguishReportApplicabilityPerformanceAndResult() {
        assertEquals(List.of(Code.REPORT_UNAVAILABLE, Code.TIMING_NOT_RECORDED), recordCodes(
                Applicability.APPLICABLE, Performance.PERFORMED, ResultAvailability.REPORT_UNAVAILABLE));
        assertEquals(List.of(Code.RESULT_INTERPRETATION_NOT_APPROVED, Code.TIMING_NOT_RECORDED), recordCodes(
                Applicability.APPLICABLE, Performance.PERFORMED, ResultAvailability.AVAILABLE));
        assertEquals(List.of(Code.PERFORMANCE_UNKNOWN), recordCodes(
                Applicability.APPLICABLE, Performance.UNKNOWN, ResultAvailability.NO_RESULT_RECORD));
        assertEquals(List.of(Code.APPLICABILITY_UNKNOWN), recordCodes(
                Applicability.UNKNOWN, Performance.NOT_PERFORMED, ResultAvailability.NO_RESULT_RECORD));
    }

    @Test
    void knownNotApplicableInvestigationIsReturnedWithoutBecomingASuggestion() {
        AssessmentExplanation explanation = service.assess(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE),
                investigation("u1", "investigation.pelvic_ultrasound", ONE, Applicability.KNOWN_NOT_APPLICABLE,
                        Performance.NOT_PERFORMED, ResultAvailability.NO_RESULT_RECORD)));

        InvestigationExplanation ultrasound = explanation.investigations().getFirst();
        assertEquals(Status.NOT_APPLICABLE, ultrasound.questions().getFirst().status());
        assertTrue(ultrasound.limitations().isEmpty());
        assertTrue(ultrasound.records().getFirst().limitations().isEmpty());
        assertEquals(InformationState.NOT_APPLICABLE, explanation.inputs().getLast().input().state());
        assertFalse(codes(explanation.inputs().getLast().limitations()).contains(Code.INFORMATION_NOT_ESTABLISHED));
        assertTrue(codes(explanation.coverage().limitations()).contains(Code.NO_COMPLETE_COVERAGE_COMBINATION));
    }

    @Test
    void equallySmallCoverageIsTiedAndUncoverableTargetsAreNamed() {
        // V1 has one investigation per target, so a tie needs a synthetic second mapping.
        var catalog = new InvestigationTargetMappingCatalog("test", "1", "graph", "2.0.0", List.of(
                entry("E043", "PELVIC_ULTRASOUND"), entry("E041", "TUBAL_PATENCY_ASSESSMENT")));
        var tiedService = SyntheticAssessments.service(catalog, graph, mapping, engine, relationships, groupEvaluator, aggregator,
                policy, conditions, builder);
        AssessmentExplanation explanation = tiedService.assess(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE), menstrual("m1", "REGULAR", ONE),
                notPerformed("u1", "investigation.pelvic_ultrasound", ONE),
                notPerformed("t1", "investigation.tubal_patency_assessment", ONE)));

        assertEquals(List.of(List.of("PELVIC_ULTRASOUND"), List.of("TUBAL_PATENCY_ASSESSMENT")),
                explanation.coverage().alternatives().stream()
                        .map(option -> option.investigationIds()).toList());
        assertTrue(explanation.coverage().alternatives().stream().allMatch(option -> option.tied()));
        assertTrue(explanation.coverage().limitations().contains(Limitation.of(
                Code.TARGET_WITHOUT_APPROVED_INVESTIGATION, "PARTNER_ONE", "OVULATORY_DYSFUNCTION")));
        assertTrue(codes(explanation.coverage().limitations())
                .contains(Code.GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY));
    }

    @Test
    void validUnmappedInvestigationRecordsStayVisibleWithTheirMappingStatus() {
        ClinicalInput unmapped = notPerformed("i1", "test.pregnancy_result", ONE);
        ClinicalInput outside = notPerformed("i2", "PELVIC_ULTRASOUND", TWO);
        AssessmentExplanation explanation = service.assess(caseWith(unmapped, outside));

        assertEquals(List.of(unmapped, outside), explanation.inputs().stream().map(t -> t.input()).toList());
        assertEquals(List.of(MappingStatus.UNMAPPED, MappingStatus.OUT_OF_CONTRACT),
                explanation.inputs().stream().map(trace -> trace.mapping().status()).toList());
        assertTrue(codes(explanation.inputs().getFirst().limitations()).contains(Code.INPUT_UNMAPPED));
        assertTrue(codes(explanation.inputs().getLast().limitations()).contains(Code.INPUT_OUT_OF_CONTRACT));
        assertTrue(explanation.investigations().isEmpty());
        assertTrue(explanation.candidates().isEmpty());
    }

    @Test
    void notPerformedInvestigationKeepsUnexplainedInfertilityUnresolvedWithoutSupport() {
        ClinicalInput semenAnalysis = notPerformed("s1", "investigation.semen_analysis", TWO);
        AssessmentExplanation explanation = service.assess(caseWith(semenAnalysis));

        CandidateExplanation candidate = candidate(explanation, "UNEXPLAINED_INFERTILITY");
        assertEquals(CandidateAggregator.CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
                candidate.presentation().category());
        assertTrue(candidate.presentation().provisional());
        assertTrue(candidate.presentation().supportTraces().isEmpty());
        assertTrue(candidate.presentation().limitation().contains("does not establish unexplained infertility"));
        assertEquals(List.of(Subject.PARTNER_TWO),
                candidate.reasoning().stream().map(reasoning -> reasoning.subject()).toList());
        EdgeTrace e049 = candidate.reasoning().getFirst().edges().getFirst();
        assertEquals("E049", e049.edge().id());
        assertEquals(EvaluationOutcome.UNSUPPORTED, e049.result().outcome());
        assertTrue(e049.result().contributingInputs().isEmpty());
        ClinicalInput traced = e049.path().originalInputs().getFirst();
        assertSame(semenAnalysis, traced);
        assertEquals(Performance.NOT_PERFORMED, traced.investigationLifecycle().performance());
        assertEquals(ResultAvailability.NO_RESULT_RECORD, traced.investigationLifecycle().resultAvailability());
        assertEquals(InformationState.NOT_ASSESSED, traced.state());
    }

    @Test
    void notApplicableInvestigationStatesItsApplicabilityAndMayOmitPerformanceDetails() {
        ClinicalInput withoutLifecycle = finding("i1", "investigation.pelvic_ultrasound",
                InformationState.NOT_APPLICABLE, ONE);
        var failure = assertThrows(IllegalArgumentException.class,
                () -> service.assess(caseWith(withoutLifecycle)));
        assertTrue(failure.getMessage().contains("requires KNOWN_NOT_APPLICABLE"), failure.getMessage());

        ClinicalInput withoutPerformance = new ClinicalInput("i2", "investigation.pelvic_ultrasound",
                InformationState.NOT_APPLICABLE, null, TWO, withoutLifecycle.provenance(), null, null, null,
                new InvestigationLifecycle(Applicability.KNOWN_NOT_APPLICABLE, null, null, null));
        AssessmentExplanation explanation = service.assess(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE), withoutPerformance,
                dysmenorrhea("d2", InformationState.NOT_APPLICABLE, TWO)));

        assertEquals(List.of("d1", "i2", "d2"),
                explanation.inputs().stream().map(trace -> trace.input().id()).toList());
        assertEquals(InformationState.NOT_APPLICABLE, explanation.inputs().get(1).input().state());
        assertNull(explanation.inputs().get(1).input().investigationLifecycle().performance());
        // The record belongs to partner two and does not answer the question of partner one.
        assertEquals(List.of(Subject.PARTNER_ONE),
                explanation.investigations().stream().map(InvestigationExplanation::subject).toList());
        assertTrue(explanation.investigations().getFirst().records().isEmpty());
        assertEquals(Status.OUTSTANDING,
                explanation.investigations().getFirst().questions().getFirst().status());
    }

    private List<Code> recordCodes(Applicability applicability, Performance performance,
            ResultAvailability availability) {
        AssessmentExplanation explanation = service.assess(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE), investigation("u1",
                        "investigation.pelvic_ultrasound", ONE, applicability, performance, availability)));
        InvestigationExplanation ultrasound = explanation.investigations().getFirst();
        // Only a performed investigation ends the suggestion. An unknown answer does not.
        boolean performed = performance == Performance.PERFORMED;
        assertEquals(performed ? Status.PERFORMED : Status.OUTSTANDING,
                ultrasound.questions().getFirst().status());
        assertEquals(performed ? List.of() : List.of(Code.NOT_AN_INSTRUCTION_TO_ORDER),
                codes(ultrasound.limitations()));
        var record = ultrasound.records().getFirst();
        assertEquals(performed, explanation.coverage().alternatives().isEmpty());
        return codes(record.limitations());
    }

    static InvestigationTargetMappingCatalog.Entry entry(String edgeId, String investigationId) {
        return new InvestigationTargetMappingCatalog.Entry(edgeId, investigationId, "ENDOMETRIOSIS", List.of(),
                Authorization.APPROVED, Authorization.APPROVED, Authorization.APPROVED, Authorization.BLOCKED);
    }

    private static CandidateExplanation candidate(AssessmentExplanation explanation, String nodeId) {
        return explanation.candidates().stream()
                .filter(candidate -> candidate.presentation().candidateNodeId().equals(nodeId))
                .findFirst().orElseThrow();
    }

    private static EdgeTrace only(AssessmentExplanation explanation, String edgeId, Subject subject) {
        List<EdgeTrace> traces = explanation.edgeTraces().stream()
                .filter(trace -> trace.edge().id().equals(edgeId) && trace.subject() == subject).toList();
        assertEquals(1, traces.size());
        return traces.getFirst();
    }

    private static List<Code> codes(List<Limitation> limitations) {
        return limitations.stream().map(Limitation::code).toList();
    }
}
