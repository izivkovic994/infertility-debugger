package com.infertilitydebugger.backend.reasoning;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.ArrayList;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;

/** Generic V1 OR-group evaluation using the approved outcome precedence. */
public final class LogicalGroupEvaluator {
    public record MemberEvaluation(
            KnowledgeGraph.MemberReference memberReference,
            EdgeEvaluationResult edgeResult,
            EvaluationOutcome memberOutcome) {
        public MemberEvaluation {
            Objects.requireNonNull(memberReference);
            Objects.requireNonNull(memberOutcome);
        }
    }

    public record LogicalGroupEvaluationResult(
            String groupId,
            String targetNodeId,
            KnowledgeGraph.GroupOperator operator,
            String description,
            List<KnowledgeGraph.EvidenceReference> evidence,
            List<MemberEvaluation> memberEvaluations,
            EvaluationOutcome outcome) {
        public LogicalGroupEvaluationResult {
            Objects.requireNonNull(groupId);
            Objects.requireNonNull(targetNodeId);
            Objects.requireNonNull(operator);
            Objects.requireNonNull(description);
            evidence = List.copyOf(Objects.requireNonNull(evidence));
            memberEvaluations = List.copyOf(Objects.requireNonNull(memberEvaluations));
            Objects.requireNonNull(outcome);
        }
    }

    public EvaluationOutcome evaluateOr(List<EvaluationOutcome> members) {
        Objects.requireNonNull(members);
        if (members.isEmpty()) return EvaluationOutcome.UNSUPPORTED;
        if (members.stream().anyMatch(outcome -> outcome == EvaluationOutcome.SATISFIED)) {
            return EvaluationOutcome.SATISFIED;
        }
        if (members.stream().anyMatch(outcome -> outcome == EvaluationOutcome.UNSUPPORTED)) {
            return EvaluationOutcome.UNSUPPORTED;
        }
        if (members.stream().anyMatch(outcome -> outcome == EvaluationOutcome.INDETERMINATE)) {
            return EvaluationOutcome.INDETERMINATE;
        }
        if (members.stream().allMatch(outcome -> outcome == EvaluationOutcome.NOT_EVALUABLE)) {
            return EvaluationOutcome.NOT_EVALUABLE;
        }
        return EvaluationOutcome.NOT_SATISFIED;
    }

    /** Evaluates only the graph's approved V1 OR group and edge-member references. */
    public EvaluationOutcome evaluate(KnowledgeGraph.LogicalGroup group,
            Map<String, EvaluationOutcome> edgeOutcomes) {
        Objects.requireNonNull(group);
        Objects.requireNonNull(edgeOutcomes);
        if (group.operator() != KnowledgeGraph.GroupOperator.OR || group.members().isEmpty()) {
            return EvaluationOutcome.UNSUPPORTED;
        }
        java.util.ArrayList<EvaluationOutcome> outcomes = new java.util.ArrayList<>();
        for (KnowledgeGraph.MemberReference member : group.members()) {
            if (!(member instanceof KnowledgeGraph.EdgeMemberReference(String edgeId))) {
                return EvaluationOutcome.UNSUPPORTED;
            }
            EvaluationOutcome outcome = edgeOutcomes.get(edgeId);
            if (outcome == null) return EvaluationOutcome.INDETERMINATE;
            outcomes.add(outcome);
        }
        return evaluateOr(outcomes);
    }

    /**
     * Resolves graph member references to complete edge results and preserves
     * member-level provenance. This implementation only executes approved OR
     * semantics; nested logical-group references and unsupported operators
     * remain explicit and unevaluated.
     */
    public LogicalGroupEvaluationResult evaluateWithProvenance(
            KnowledgeGraph.LogicalGroup group,
            Map<String, EdgeEvaluationResult> edgeResults) {
        Objects.requireNonNull(group);
        Objects.requireNonNull(edgeResults);

        if (group.members().isEmpty()) {
            return new LogicalGroupEvaluationResult(group.id(), group.targetNode(),
                    group.operator(), group.description(), group.evidence(),
                    List.of(), EvaluationOutcome.UNSUPPORTED);
        }

        List<MemberEvaluation> memberEvaluations = new ArrayList<>();
        List<EvaluationOutcome> memberOutcomes = new ArrayList<>();
        if (group.operator() != KnowledgeGraph.GroupOperator.OR) {
            for (KnowledgeGraph.MemberReference member : group.members()) {
                if (member instanceof KnowledgeGraph.EdgeMemberReference(String edgeId)) {
                    EdgeEvaluationResult edgeResult = edgeResults.get(edgeId);
                    memberEvaluations.add(new MemberEvaluation(
                            member, edgeResult,
                            edgeResult == null ? EvaluationOutcome.UNSUPPORTED
                                    : edgeResult.outcome()));
                } else {
                    memberEvaluations.add(new MemberEvaluation(
                            member, null, EvaluationOutcome.UNSUPPORTED));
                }
            }
            return new LogicalGroupEvaluationResult(
                    group.id(), group.targetNode(), group.operator(), group.description(),
                    group.evidence(), memberEvaluations, EvaluationOutcome.UNSUPPORTED);
        }
        for (KnowledgeGraph.MemberReference member : group.members()) {
            if (!(member instanceof KnowledgeGraph.EdgeMemberReference(String edgeId))) {
                memberEvaluations.add(new MemberEvaluation(
                        member, null, EvaluationOutcome.UNSUPPORTED));
                memberOutcomes.add(EvaluationOutcome.UNSUPPORTED);
                continue;
            }
            EdgeEvaluationResult edgeResult = edgeResults.get(edgeId);
            if (edgeResult == null) {
                memberEvaluations.add(new MemberEvaluation(
                        member, null, EvaluationOutcome.INDETERMINATE));
                memberOutcomes.add(EvaluationOutcome.INDETERMINATE);
            } else {
                memberEvaluations.add(new MemberEvaluation(
                        member, edgeResult, edgeResult.outcome()));
                memberOutcomes.add(edgeResult.outcome());
            }
        }
        return new LogicalGroupEvaluationResult(
                group.id(), group.targetNode(), group.operator(), group.description(),
                group.evidence(), memberEvaluations, evaluateOr(memberOutcomes));
    }

    /** Resolves and evaluates every logical group in the loaded graph. */
    public List<LogicalGroupEvaluationResult> evaluateGroups(
            KnowledgeGraph graph,
            Map<String, EdgeEvaluationResult> edgeResults) {
        Objects.requireNonNull(graph);
        Objects.requireNonNull(edgeResults);
        List<LogicalGroupEvaluationResult> results = new ArrayList<>();
        for (KnowledgeGraph.LogicalGroup group : graph.logicalGroups()) {
            results.add(evaluateWithProvenance(group, edgeResults));
        }
        return List.copyOf(results);
    }
}
