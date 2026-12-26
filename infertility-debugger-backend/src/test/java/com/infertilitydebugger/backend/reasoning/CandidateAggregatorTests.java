package com.infertilitydebugger.backend.reasoning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;

import tools.jackson.databind.json.JsonMapper;

class CandidateAggregatorTests {
    private final JsonMapper mapper = JsonMapper.builder().build();
    private KnowledgeGraph graph;
    private CandidateAggregator aggregator;

    @BeforeEach
    void setUp() {
        graph = new GraphLoader(mapper).load(Path.of(
                "..", "fertility-knowledge-graph", "fertility-knowledge-graph.json"));
        RelationshipEligibilityPolicy policy = new RelationshipEligibilityPolicyLoader(mapper).load(
                Path.of("..", "app-specification",
                        "task-011-v1-relationship-eligibility-policy.json"),
                Path.of("..", "app-specification",
                        "task-011-v1-relationship-eligibility-policy.schema.json"),
                graph);
        aggregator = new CandidateAggregator(graph, policy);
    }

    @Test
    void satisfiedSupportEdgeProducesTiedGroupOneCandidate() {
        EdgeEvaluationResult e052 = edgeResult("E052", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("m1"));

        CandidateAggregator.CandidateDifferential differential =
                aggregator.aggregate(List.of(e052), List.of());

        assertEquals(1, differential.group1().size());
        assertEquals("ENDOMETRIOSIS", differential.group1().getFirst().candidateNodeId());
        assertEquals(CandidateAggregator.CandidateCategory.GROUP_1_GRAPH_SUPPORTED_PROVISIONAL,
                differential.group1().getFirst().category());
        assertTrue(differential.group1().getFirst().provisional());
        assertEquals(1, differential.group1().getFirst().supportTraces().size());
        assertEquals(Set.of("m1"),
                differential.group1().getFirst().supportTraces().getFirst().originalInputIds());
    }

    @Test
    void indeterminateCandidateRemainsInGroupTwoWithoutNegativePenalty() {
        EdgeEvaluationResult e052 = edgeResult("E052", EvaluationOutcome.INDETERMINATE,
                SubjectAttribution.Subject.PARTNER_ONE, input("m1"));

        CandidateAggregator.CandidateDifferential differential =
                aggregator.aggregate(List.of(e052), List.of());

        CandidateAggregator.CandidatePresentation endometriosis =
                differential.group2().stream()
                        .filter(candidate -> candidate.candidateNodeId().equals("ENDOMETRIOSIS"))
                        .findFirst().orElseThrow();
        assertTrue(endometriosis.supportTraces().isEmpty());
        assertEquals(CandidateAggregator.D7_4Presentation.ORDINARY,
                endometriosis.d7_4Presentation());
    }

    @Test
    void unsupportedAndNotSatisfiedCandidatesRemainInTheirContextualCategories() {
        EdgeEvaluationResult unsupported = edgeResult("E052", EvaluationOutcome.UNSUPPORTED,
                SubjectAttribution.Subject.PARTNER_ONE, input("m1"));
        EdgeEvaluationResult notSatisfied = edgeResult("E053", EvaluationOutcome.NOT_SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("m2"));

        CandidateAggregator.CandidateDifferential differential =
                aggregator.aggregate(List.of(unsupported, notSatisfied), List.of());

        assertTrue(differential.contextual().stream().anyMatch(candidate ->
                candidate.candidateNodeId().equals("ENDOMETRIOSIS")
                        && candidate.contextCategory()
                                == CandidateAggregator.ContextCategory.STRUCTURAL_OR_UNSUPPORTED));
    }

    /** Androgen excess is one feature, however many of its relationships are satisfied. */
    @Test
    void theCountedGroupIsTheOnlySupportAndItsMembersAreNotCountedTwice() {
        EdgeEvaluationResult e14 = edgeResult("E014", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("a"));
        EdgeEvaluationResult e15 = edgeResult("E015", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("a"));
        EdgeEvaluationResult e17 = edgeResult("E017", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("u"));

        var oneFeature = aggregator.aggregate(List.of(e14, e15), groups(e14, e15));
        assertTrue(oneFeature.group1().isEmpty());
        var toConsider = oneFeature.group2().getFirst();
        assertEquals("PCOS", toConsider.candidateNodeId());
        assertTrue(toConsider.toConsider());
        assertTrue(toConsider.supportTraces().isEmpty());

        var candidate = aggregator.aggregate(List.of(e14, e15, e17), groups(e14, e15, e17)).group1().getFirst();
        assertEquals("PCOS", candidate.candidateNodeId());
        assertEquals(1, candidate.supportTraces().size());
        assertEquals(CandidateAggregator.CandidateSupportKind.LOGICAL_GROUP_RESULT,
                candidate.supportTraces().getFirst().kind());
        assertEquals("LG006", candidate.supportTraces().getFirst().logicalGroupId());
        assertEquals(List.of("a", "u"), candidate.supportTraces().getFirst().originalInputs().stream()
                .map(ClinicalInput::id).toList());
        assertEquals(2, candidate.logicalGroupResults().size());
    }

    @Test
    void aMemberOfACountedGroupNeverPlacesItsCauseByItself() {
        for (String edgeId : List.of("E014", "E015", "E016", "E017")) {
            var result = aggregator.aggregate(List.of(edgeResult(edgeId, EvaluationOutcome.SATISFIED,
                    SubjectAttribution.Subject.PARTNER_ONE, input("a"))), List.of());
            assertTrue(result.group1().isEmpty() && result.group2().isEmpty(), edgeId);
        }
    }

    @Test
    void unexplainedInfertilityIsOmittedWhenNoneOfItsRelationshipsWasReached() {
        CandidateAggregator.CandidateDifferential empty = aggregator.aggregate(List.of(), List.of());
        assertTrue(empty.group1().isEmpty() && empty.group2().isEmpty() && empty.contextual().isEmpty());

        CandidateAggregator.CandidateDifferential unrelated = aggregator.aggregate(
                List.of(edgeResult("E052", EvaluationOutcome.SATISFIED,
                        SubjectAttribution.Subject.PARTNER_ONE, input("a"))), List.of());
        assertTrue(unrelated.group2().isEmpty() && unrelated.contextual().isEmpty());
    }

    @Test
    void eachUnexplainedInfertilityRelationshipCanMakeTheCandidateRelevant() {
        for (String edgeId : List.of("E045", "E046", "E047", "E048", "E049")) {
            var differential = aggregator.aggregate(List.of(edgeResult(edgeId, EvaluationOutcome.UNSUPPORTED,
                    edgeId.equals("E049") ? SubjectAttribution.Subject.PARTNER_TWO
                            : SubjectAttribution.Subject.PARTNER_ONE, input("a"))), List.of());
            assertEquals(List.of("UNEXPLAINED_INFERTILITY"), differential.group2().stream()
                    .map(CandidateAggregator.CandidatePresentation::candidateNodeId).toList(), edgeId);
        }
    }

    @Test
    void d7_4CreatesOnlyParallelUnresolvedUnexplainedInfertilityCandidate() {
        CandidateAggregator.CandidateDifferential differential = aggregator.aggregate(
                List.of(edgeResult("E045", EvaluationOutcome.UNSUPPORTED,
                        SubjectAttribution.Subject.PARTNER_ONE, input("m"))), List.of());

        CandidateAggregator.CandidatePresentation ui = differential.group2().stream()
                .filter(candidate -> candidate.candidateNodeId().equals("UNEXPLAINED_INFERTILITY"))
                .findFirst().orElseThrow();
        assertEquals(CandidateAggregator.CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
                ui.category());
        assertEquals(CandidateAggregator.D7_4Presentation.PARALLEL_UNRESOLVED_COUPLE_CANDIDATE,
                ui.d7_4Presentation());
        assertTrue(ui.supportTraces().isEmpty());
        assertEquals(5, ui.policyContext().size());
        assertTrue(ui.policyContext().stream()
                .allMatch(edge -> edge.coupleTargetStatus()
                        .equals("UNRESOLVED_PENDING_SUFFICIENT_COMPLETION_SEMANTICS")));
        assertTrue(ui.limitation().contains("does not establish unexplained infertility"));
    }

    @Test
    void d7_4PreservesIndividualPossibleCandidateAlongsideUnresolvedUI() {
        EdgeEvaluationResult e52 = edgeResult("E052", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("a"));
        EdgeEvaluationResult e45 = edgeResult("E045", EvaluationOutcome.UNSUPPORTED,
                SubjectAttribution.Subject.PARTNER_ONE, input("m"));

        CandidateAggregator.CandidateDifferential differential =
                aggregator.aggregate(List.of(e52, e45), List.of());

        assertTrue(differential.group1().stream()
                .anyMatch(candidate -> candidate.candidateNodeId().equals("ENDOMETRIOSIS")));
        assertTrue(differential.group2().stream()
                .anyMatch(candidate -> candidate.candidateNodeId().equals("UNEXPLAINED_INFERTILITY")
                        && candidate.d7_4Presentation()
                                == CandidateAggregator.D7_4Presentation.PARALLEL_UNRESOLVED_COUPLE_CANDIDATE));
    }

    @Test
    void notEvaluableCandidateIsContextualAndNotNegative() {
        EdgeEvaluationResult e52 = edgeResult("E052", EvaluationOutcome.NOT_EVALUABLE,
                SubjectAttribution.Subject.PARTNER_ONE, input("m1"));

        CandidateAggregator.CandidateDifferential differential =
                aggregator.aggregate(List.of(e52), List.of());

        assertTrue(differential.contextual().stream()
                .anyMatch(candidate -> candidate.candidateNodeId().equals("ENDOMETRIOSIS")
                        && candidate.contextCategory()
                                == CandidateAggregator.ContextCategory.NOT_EVALUABLE));
    }

    @Test
    void repeatedAndDistinctInputSupportBasesRemainSeparated() {
        EdgeEvaluationResult repeated1 = edgeResult("E052", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("a"));
        EdgeEvaluationResult repeated2 = edgeResult("E052", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("a"));
        EdgeEvaluationResult distinct = edgeResult("E052", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("b"));

        CandidateAggregator.CandidateDifferential differential =
                aggregator.aggregate(List.of(repeated1, repeated2, distinct), List.of());
        CandidateAggregator.CandidatePresentation candidate =
                differential.group1().getFirst();

        assertEquals(2, candidate.supportTraces().size());
        assertTrue(candidate.supportTraces().stream()
                .anyMatch(trace -> trace.originalInputIds().equals(Set.of("a"))));
        assertTrue(candidate.supportTraces().stream()
                .anyMatch(trace -> trace.originalInputIds().equals(Set.of("b"))));
    }

    @Test
    void findingNodesAndPcOsWithoutApprovedSupportAreNotConfirmedCandidates() {
        EdgeEvaluationResult e1 = edgeResult("E001", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("m1"));

        CandidateAggregator.CandidateDifferential differential =
                aggregator.aggregate(List.of(e1), List.of());

        assertFalse(differential.group1().stream()
                .anyMatch(candidate -> candidate.candidateNodeId().equals("OVULATORY_DYSFUNCTION")));
        assertTrue(differential.group1().stream()
                .noneMatch(candidate -> candidate.candidateNodeId().equals("PCOS")));
    }

    @Test
    void samePartnerAttributionIsRetainedForEachPartnersSupport() {
        EdgeEvaluationResult one = edgeResult("E068", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_ONE, input("m1"));
        EdgeEvaluationResult two = edgeResult("E068", EvaluationOutcome.SATISFIED,
                SubjectAttribution.Subject.PARTNER_TWO, input("m2", SubjectAttribution.partnerTwo()));

        var traces = aggregator.aggregate(List.of(one, two), List.of())
                .group1().getFirst().supportTraces();

        assertEquals(2, traces.size());
        assertEquals(SubjectAttribution.Subject.PARTNER_ONE, traces.get(0).subject());
        assertEquals(Set.of("m1"), traces.get(0).originalInputIds());
        assertEquals(SubjectAttribution.Subject.PARTNER_TWO, traces.get(1).subject());
        assertEquals(Set.of("m2"), traces.get(1).originalInputIds());
    }

    @Test
    void aRelationshipThatDoesNotApplyToThePartnerNeverMakesACandidate() {
        for (EvaluationOutcome outcome : EvaluationOutcome.values()) {
            var differential = aggregator.aggregate(List.of(
                    edgeResult("E016", outcome, SubjectAttribution.Subject.PARTNER_TWO, input("a")),
                    edgeResult("E045", outcome, SubjectAttribution.Subject.PARTNER_TWO, input("b")),
                    edgeResult("E042", outcome, SubjectAttribution.Subject.PARTNER_ONE, input("c"))), List.of());
            assertTrue(differential.group1().isEmpty() && differential.group2().isEmpty()
                    && differential.contextual().isEmpty(), outcome.name());
        }
    }

    private List<LogicalGroupEvaluator.LogicalGroupEvaluationResult> groups(EdgeEvaluationResult... results) {
        var context = new LogicalGroupEvaluator.Context(graph.logicalGroups().stream().collect(
                java.util.stream.Collectors.toMap(KnowledgeGraph.LogicalGroup::id, group -> group)),
                Map.of(), Map.of(), List.of());
        Map<String, EdgeEvaluationResult> byEdge = java.util.Arrays.stream(results).collect(
                java.util.stream.Collectors.toMap(EdgeEvaluationResult::edgeId, result -> result));
        return graph.logicalGroups().stream().map(group -> new LogicalGroupEvaluator()
                .evaluateWithProvenance(group, byEdge, context)).toList();
    }

    private EdgeEvaluationResult edgeResult(String edgeId, EvaluationOutcome outcome,
            SubjectAttribution.Subject subject, ClinicalInput input) {
        KnowledgeGraph.GraphEdge edge = graph.edges().stream()
                .filter(candidate -> candidate.id().equals(edgeId))
                .findFirst().orElseThrow();
        List<ClinicalInput> inputs = input == null ? List.of() : List.of(input);
        EdgeEvaluationResult.ProcessingStatus status =
                outcome == EvaluationOutcome.SATISFIED
                        ? EdgeEvaluationResult.ProcessingStatus.EVALUATED
                        : EdgeEvaluationResult.ProcessingStatus.RELEVANT_BUT_UNRESOLVED;
        return new EdgeEvaluationResult(
                edgeId, subject,
                subject == SubjectAttribution.Subject.PARTNER_ONE
                        || subject == SubjectAttribution.Subject.PARTNER_TWO
                                ? EdgeEligibilityDisposition.ELIGIBLE_PERSON
                                : EdgeEligibilityDisposition.ELIGIBLE_COUPLE,
                outcome, outcome, inputs, List.of(), "fixture", edge,
                EdgeEvaluationResult.EdgeDirection.SOURCE_TO_TARGET,
                status, List.of());
    }

    private ClinicalInput input(String id) {
        return input(id, SubjectAttribution.partnerOne());
    }

    private ClinicalInput input(String id, SubjectAttribution attribution) {
        return new ClinicalInput(id, "history.menstrual_pattern",
                InformationState.POSITIVE, mapper.createObjectNode(),
                attribution,
                new InputProvenance(InputProvenance.Origin.CLINICIAN_OBSERVED,
                        "fixture", id, Instant.parse("2026-12-22T10:00:00Z"), null));
    }
}
