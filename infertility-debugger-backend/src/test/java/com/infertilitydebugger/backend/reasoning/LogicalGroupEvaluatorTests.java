package com.infertilitydebugger.backend.reasoning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution;

import tools.jackson.databind.json.JsonMapper;

import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;

class LogicalGroupEvaluatorTests {
    private final JsonMapper mapper = JsonMapper.builder().build();
    private KnowledgeGraph graph;
    private LogicalGroupEvaluator evaluator;

    @BeforeEach
    void setUp() {
        graph = new GraphLoader(mapper).load(Path.of(
                "..", "fertility-knowledge-graph", "fertility-knowledge-graph.json"));
        evaluator = new LogicalGroupEvaluator();
    }

    @Test
    void lg001ResolvesItsActualE014AndE015MembersFromTheGraph() {
        KnowledgeGraph.LogicalGroup lg001 = lg001();
        assertEquals("PCOS", lg001.targetNode());
        assertEquals(KnowledgeGraph.GroupOperator.OR, lg001.operator());
        assertEquals(List.of("E014", "E015"),
                lg001.members().stream()
                        .map(KnowledgeGraph.MemberReference::refId)
                        .toList());

        LogicalGroupEvaluator.LogicalGroupEvaluationResult result =
                evaluator.evaluateWithProvenance(lg001, Map.of(
                        "E014", edgeResult("E014", EvaluationOutcome.SATISFIED),
                        "E015", edgeResult("E015", EvaluationOutcome.INDETERMINATE)), context());

        assertEquals("LG001", result.groupId());
        assertEquals("PCOS", result.targetNodeId());
        assertEquals(KnowledgeGraph.GroupOperator.OR, result.operator());
        assertEquals(EvaluationOutcome.SATISFIED, result.outcome());
        assertEquals(2, result.memberEvaluations().size());
        assertEquals(List.of("E014", "E015"),
                result.memberEvaluations().stream()
                        .map(member -> member.memberReference().refId())
                        .toList());
        assertEquals(EvaluationOutcome.SATISFIED,
                result.memberEvaluations().get(0).memberOutcome());
        assertEquals(EvaluationOutcome.INDETERMINATE,
                result.memberEvaluations().get(1).memberOutcome());
        assertNotNull(result.memberEvaluations().get(0).edgeResult());
        assertNotNull(result.memberEvaluations().get(1).edgeResult());
        assertFalse(result.evidence().isEmpty());
    }

    @Test
    void missingMemberOutcomeIsIndeterminateAndAnUnknownMemberGroupIsUnsupported() {
        KnowledgeGraph.LogicalGroup lg001 = lg001();

        LogicalGroupEvaluator.LogicalGroupEvaluationResult missing =
                evaluator.evaluateWithProvenance(lg001, Map.of(
                        "E014", edgeResult("E014", EvaluationOutcome.NOT_SATISFIED)), context());
        assertEquals(EvaluationOutcome.INDETERMINATE, missing.outcome());
        assertNull(missing.memberEvaluations().get(1).edgeResult());
        assertEquals(EvaluationOutcome.INDETERMINATE,
                missing.memberEvaluations().get(1).memberOutcome());

        KnowledgeGraph.LogicalGroup nestedMember = new KnowledgeGraph.LogicalGroup(
                "FIXTURE", "PCOS", KnowledgeGraph.GroupOperator.OR,
                null, List.of(new KnowledgeGraph.LogicalGroupMemberReference("OTHER_GROUP")),
                "Nested fixture", List.of());
        LogicalGroupEvaluator.LogicalGroupEvaluationResult unsupported =
                evaluator.evaluateWithProvenance(nestedMember, Map.of(), context());
        assertEquals(EvaluationOutcome.UNSUPPORTED, unsupported.outcome());
        assertEquals(EvaluationOutcome.UNSUPPORTED,
                unsupported.memberEvaluations().getFirst().memberOutcome());
        assertInstanceOf(KnowledgeGraph.LogicalGroupMemberReference.class,
                unsupported.memberEvaluations().getFirst().memberReference());
    }

    /** The schema also allows AND, for which no evaluation is approved. */
    @Test
    void aGroupOperatorWithoutApprovedSemanticsRemainsUnsupported() {
        KnowledgeGraph.LogicalGroup and = new KnowledgeGraph.LogicalGroup(
                "FIXTURE_AND", "PCOS", KnowledgeGraph.GroupOperator.AND,
                null, List.of(new KnowledgeGraph.EdgeMemberReference("E014")),
                "Unsupported operator fixture", List.of());

        LogicalGroupEvaluator.LogicalGroupEvaluationResult result =
                evaluator.evaluateWithProvenance(and, Map.of(
                        "E014", edgeResult("E014", EvaluationOutcome.SATISFIED)), context());

        assertEquals(EvaluationOutcome.UNSUPPORTED, result.outcome());
        assertEquals(KnowledgeGraph.GroupOperator.AND, result.operator());
        assertEquals("E014", result.memberEvaluations().getFirst().memberReference().refId());
        assertNull(result.criterion());
    }

    @Test
    void lg001DoesNotCreatePCOSDerivedConceptOrPropagationPermission() {
        KnowledgeGraph.LogicalGroup lg001 = lg001();
        EdgeEvaluationResult e14 = edgeResult("E014", EvaluationOutcome.SATISFIED);
        EdgeEvaluationResult e15 = edgeResult("E015", EvaluationOutcome.SATISFIED);

        LogicalGroupEvaluator.LogicalGroupEvaluationResult result =
                evaluator.evaluateWithProvenance(lg001, Map.of("E014", e14, "E015", e15), context());

        assertEquals(EvaluationOutcome.SATISFIED, result.outcome());
        assertEquals("PCOS", result.targetNodeId());
        assertTrue(result.memberEvaluations().stream()
                .allMatch(member -> member.edgeResult() == null
                        || member.edgeResult().derivedConceptResult() == null));
    }

    @Test
    void everyGroupOfTheGraphKeepsTheResultsOfItsMembers() {
        EdgeEvaluationResult e14 = edgeResult("E014", EvaluationOutcome.NOT_SATISFIED);
        EdgeEvaluationResult e15 = edgeResult("E015", EvaluationOutcome.SATISFIED);

        for (KnowledgeGraph.LogicalGroup group : graph.logicalGroups()) {
            var result = evaluator.evaluateWithProvenance(group, Map.of("E014", e14, "E015", e15), context());
            assertEquals(group.members(), result.memberEvaluations().stream()
                    .map(LogicalGroupEvaluator.MemberEvaluation::memberReference).toList());
            assertEquals(List.of(e14, e15), result.countedEdgeResults(), group.id());
        }
        assertEquals(EvaluationOutcome.INDETERMINATE,
                evaluator.evaluateWithProvenance(lg001(), Map.of(), context()).outcome());
    }

    private LogicalGroupEvaluator.Context context() {
        return new LogicalGroupEvaluator.Context(graph.logicalGroups().stream().collect(java.util.stream.Collectors
                .toMap(KnowledgeGraph.LogicalGroup::id, group -> group)), Map.of(), Map.of(), List.of());
    }

    private KnowledgeGraph.LogicalGroup lg001() {
        return graph.logicalGroups().stream()
                .filter(group -> group.id().equals("LG001"))
                .findFirst()
                .orElseThrow();
    }

    private EdgeEvaluationResult edgeResult(String edgeId, EvaluationOutcome outcome) {
        KnowledgeGraph.GraphEdge edge = graph.edges().stream()
                .filter(candidate -> candidate.id().equals(edgeId))
                .findFirst()
                .orElseThrow();
        return new EdgeEvaluationResult(
                edgeId, SubjectAttribution.Subject.PARTNER_ONE,
                EdgeEligibilityDisposition.ELIGIBLE_PERSON,
                outcome, outcome, List.of(), List.of(),
                "fixture", edge, EdgeEvaluationResult.EdgeDirection.SOURCE_TO_TARGET,
                outcome == EvaluationOutcome.SATISFIED
                        ? EdgeEvaluationResult.ProcessingStatus.EVALUATED
                        : EdgeEvaluationResult.ProcessingStatus.RELEVANT_BUT_UNRESOLVED,
                List.of());
    }
}
