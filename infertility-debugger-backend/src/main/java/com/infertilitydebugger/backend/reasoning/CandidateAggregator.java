package com.infertilitydebugger.backend.reasoning;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;

/** Consumes evaluated results and presents the approved two-group differential only. */
public final class CandidateAggregator {
    public enum CandidateCategory {
        GROUP_1_GRAPH_SUPPORTED_PROVISIONAL,
        GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
        CONTEXTUAL
    }

    public enum ContextCategory {
        NONE,
        STRUCTURAL_OR_UNSUPPORTED,
        NO_CURRENT_GRAPH_SUPPORTED_SUPPORT,
        NOT_EVALUABLE
    }

    public enum D7_4Presentation {
        ORDINARY,
        PARALLEL_UNRESOLVED_COUPLE_CANDIDATE
    }

    public record CandidateSupportTrace(
            String candidateNodeId,
            CandidateSupportKind kind,
            String edgeId,
            String logicalGroupId,
            Subject subject,
            Set<String> originalInputIds,
            List<ClinicalInput> originalInputs,
            List<KnowledgeGraph.EvidenceReference> evidence) {
        public CandidateSupportTrace {
            Objects.requireNonNull(candidateNodeId);
            Objects.requireNonNull(kind);
            Objects.requireNonNull(subject);
            originalInputIds = Set.copyOf(Objects.requireNonNull(originalInputIds));
            originalInputs = List.copyOf(Objects.requireNonNull(originalInputs));
            evidence = List.copyOf(Objects.requireNonNull(evidence));
        }
    }

    public enum CandidateSupportKind {
        EDGE_RESULT,
        LOGICAL_GROUP_RESULT,
        D7_4_POLICY_PRESENTATION
    }

    public record CandidatePresentation(
            String candidateNodeId,
            String candidateName,
            CandidateCategory category,
            ContextCategory contextCategory,
            D7_4Presentation d7_4Presentation,
            boolean provisional,
            List<CandidateSupportTrace> supportTraces,
            List<EdgeEvaluationResult> secondaryEdgeResults,
            List<LogicalGroupEvaluator.LogicalGroupEvaluationResult> logicalGroupResults,
            List<RelationshipEligibilityPolicy.EdgePolicy> policyContext,
            String limitation) {
        public CandidatePresentation {
            Objects.requireNonNull(candidateNodeId);
            Objects.requireNonNull(category);
            Objects.requireNonNull(contextCategory);
            Objects.requireNonNull(d7_4Presentation);
            supportTraces = List.copyOf(Objects.requireNonNull(supportTraces));
            secondaryEdgeResults = List.copyOf(Objects.requireNonNull(secondaryEdgeResults));
            logicalGroupResults = List.copyOf(Objects.requireNonNull(logicalGroupResults));
            policyContext = List.copyOf(Objects.requireNonNull(policyContext));
        }
    }

    public record CandidateDifferential(
            List<CandidatePresentation> group1,
            List<CandidatePresentation> group2,
            List<CandidatePresentation> contextual) {
        public CandidateDifferential {
            group1 = List.copyOf(Objects.requireNonNull(group1));
            group2 = List.copyOf(Objects.requireNonNull(group2));
            contextual = List.copyOf(Objects.requireNonNull(contextual));
        }
    }

    private final KnowledgeGraph graph;
    private final RelationshipEligibilityPolicy policy;

    public CandidateAggregator(KnowledgeGraph graph, RelationshipEligibilityPolicy policy) {
        this.graph = Objects.requireNonNull(graph);
        this.policy = Objects.requireNonNull(policy);
    }

    /** Results of a relationship that does not apply to the evaluated partner never make a candidate. */
    public CandidateDifferential aggregate(
            List<EdgeEvaluationResult> allEdgeResults,
            List<LogicalGroupEvaluator.LogicalGroupEvaluationResult> logicalGroupResults) {
        Objects.requireNonNull(allEdgeResults);
        Objects.requireNonNull(logicalGroupResults);
        List<EdgeEvaluationResult> edgeResults = allEdgeResults.stream()
                .filter(result -> policy.appliesTo(result.edgeId(), result.evaluatedSubject())).toList();

        Map<String, CandidatePresentationBuilder> builders = new LinkedHashMap<>();

        for (EdgeEvaluationResult edgeResult : edgeResults) {
            if (edgeResult.graphEdge() == null) continue;
            String candidateId = edgeResult.graphEdge().target();
            KnowledgeGraph.GraphNode candidateNode = findNode(candidateId);
            if (!isCandidateNode(candidateNode)) continue;
            CandidatePresentationBuilder builder = builders.computeIfAbsent(
                    candidateId, id -> new CandidatePresentationBuilder(
                            candidateId, candidateNode.name()));
            builder.edgeResults.add(edgeResult);
        }

        for (LogicalGroupEvaluator.LogicalGroupEvaluationResult groupResult :
                logicalGroupResults) {
            KnowledgeGraph.GraphNode candidateNode = findNode(groupResult.targetNodeId());
            if (!isCandidateNode(candidateNode)) continue;
            CandidatePresentationBuilder builder = builders.computeIfAbsent(
                    groupResult.targetNodeId(), id -> new CandidatePresentationBuilder(
                            groupResult.targetNodeId(), candidateNode.name()));
            builder.groupResults.add(groupResult);
        }

        // DR-031: present the unresolved couple candidate only if one of its relationships was reached.
        List<RelationshipEligibilityPolicy.EdgePolicy> couplePolicies =
                policy.unresolvedCoupleCandidatePolicies();
        Set<String> reachedCoupleTargets = couplePolicies.stream()
                .filter(couplePolicy -> edgeResults.stream().anyMatch(result ->
                        result.edgeId().equals(couplePolicy.edgeId())
                                && result.processingStatus()
                                        != EdgeEvaluationResult.ProcessingStatus.NOT_REACHED_OR_NOT_RELEVANT))
                .map(RelationshipEligibilityPolicy.EdgePolicy::targetNodeId)
                .collect(java.util.stream.Collectors.toSet());
        for (RelationshipEligibilityPolicy.EdgePolicy unresolved : couplePolicies) {
            if (!reachedCoupleTargets.contains(unresolved.targetNodeId())) continue;
            KnowledgeGraph.GraphNode candidateNode = findNode(unresolved.targetNodeId());
            if (!isCandidateNode(candidateNode)) continue;
            CandidatePresentationBuilder builder = builders.computeIfAbsent(
                    candidateNode.id(), id -> new CandidatePresentationBuilder(
                            candidateNode.id(), candidateNode.name()));
            builder.d7_4Policies.add(unresolved);
        }

        List<CandidatePresentation> group1 = new ArrayList<>();
        List<CandidatePresentation> group2 = new ArrayList<>();
        List<CandidatePresentation> contextual = new ArrayList<>();

        List<CandidatePresentationBuilder> orderedBuilders =
                builders.values().stream()
                        .sorted(Comparator.comparing(CandidatePresentationBuilder::candidateId))
                        .toList();
        for (CandidatePresentationBuilder builder : orderedBuilders) {
            CandidatePresentation presentation = buildPresentation(builder);
            switch (presentation.category()) {
                case GROUP_1_GRAPH_SUPPORTED_PROVISIONAL -> group1.add(presentation);
                case GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION -> group2.add(presentation);
                case CONTEXTUAL -> contextual.add(presentation);
            }
        }

        return new CandidateDifferential(group1, group2, contextual);
    }

    private CandidatePresentation buildPresentation(CandidatePresentationBuilder builder) {
        List<EdgeEvaluationResult> edgeResults = builder.edgeResults;
        List<LogicalGroupEvaluator.LogicalGroupEvaluationResult> groups =
                builder.groupResults;

        if (!builder.d7_4Policies.isEmpty()) {
            return new CandidatePresentation(
                    builder.candidateId,
                    builder.candidateName,
                    CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
                    ContextCategory.NONE,
                    D7_4Presentation.PARALLEL_UNRESOLVED_COUPLE_CANDIDATE,
                    true,
                    List.of(),
                    List.copyOf(edgeResults),
                    List.copyOf(groups),
                    List.copyOf(builder.d7_4Policies),
                    "Parallel unresolved couple-level candidate; incomplete or missing "
                            + "E045-E049 sufficiency does not establish unexplained infertility.");
        }

        List<CandidateSupportTrace> supportTraces = new ArrayList<>();
        Set<String> supportKeys = new HashSet<>();

        for (LogicalGroupEvaluator.LogicalGroupEvaluationResult group : groups) {
            if (group.outcome() == EvaluationOutcome.SATISFIED) {
                addGroupSupport(builder.candidateId, group, supportTraces, supportKeys);
            }
        }

        for (EdgeEvaluationResult edgeResult : edgeResults) {
            if (edgeResult.graphEdge() == null) continue;
            // Members of a satisfied group are already represented by it and are not independent support.
            if (groups.stream().anyMatch(group -> group.outcome() == EvaluationOutcome.SATISFIED
                    && group.memberEvaluations().stream().anyMatch(member ->
                            member.memberReference().refId().equals(edgeResult.edgeId())))) {
                continue;
            }
            if (isEligibleSatisfiedSupport(edgeResult)) {
                addEdgeSupport(builder.candidateId, edgeResult, supportTraces, supportKeys);
            }
        }

        if (!supportTraces.isEmpty()) {
            return new CandidatePresentation(
                    builder.candidateId, builder.candidateName,
                    CandidateCategory.GROUP_1_GRAPH_SUPPORTED_PROVISIONAL,
                    ContextCategory.NONE,
                    D7_4Presentation.ORDINARY,
                    true, supportTraces, edgeResults, groups, List.of(),
                    "Provisional graph-supported candidate; no diagnosis is established.");
        }

        boolean indeterminate = edgeResults.stream()
                .anyMatch(edge -> edge.outcome() == EvaluationOutcome.INDETERMINATE);
        if (!indeterminate) {
            indeterminate = groups.stream()
                    .anyMatch(group -> group.outcome() == EvaluationOutcome.INDETERMINATE);
        }
        if (indeterminate) {
            return new CandidatePresentation(
                    builder.candidateId, builder.candidateName,
                    CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
                    ContextCategory.NONE,
                    D7_4Presentation.ORDINARY,
                    true, supportTraces, edgeResults, groups, List.of(),
                    "Relevant information is incomplete or conflicting; candidate remains provisional.");
        }

        boolean unsupported = edgeResults.stream()
                .anyMatch(edge -> edge.outcome() == EvaluationOutcome.UNSUPPORTED);
        if (!unsupported) {
            unsupported = groups.stream()
                    .anyMatch(group -> group.outcome() == EvaluationOutcome.UNSUPPORTED);
        }
        if (unsupported) {
            return contextual(builder, ContextCategory.STRUCTURAL_OR_UNSUPPORTED,
                    "Relevant patient-specific semantics remain unsupported or unresolved.");
        }

        if (!edgeResults.isEmpty()
                && edgeResults.stream().allMatch(edge ->
                        edge.outcome() == EvaluationOutcome.NOT_EVALUABLE)) {
            return contextual(builder, ContextCategory.NOT_EVALUABLE,
                    "All relevant candidate relationships are known not to apply.");
        }

        boolean applicableEvaluated = edgeResults.stream()
                .anyMatch(edge -> edge.outcome() != EvaluationOutcome.UNSUPPORTED
                        && edge.outcome() != EvaluationOutcome.INDETERMINATE);
        if (applicableEvaluated) {
            return contextual(builder, ContextCategory.NO_CURRENT_GRAPH_SUPPORTED_SUPPORT,
                    "Applicable evaluated relationships provide no eligible satisfied support.");
        }
        if (!groups.isEmpty() && groups.stream().anyMatch(group ->
                group.outcome() != EvaluationOutcome.UNSUPPORTED
                        && group.outcome() != EvaluationOutcome.INDETERMINATE)) {
            return contextual(builder, ContextCategory.NO_CURRENT_GRAPH_SUPPORTED_SUPPORT,
                    "Applicable logical-group evaluation provides no eligible satisfied support.");
        }
        return contextual(builder, ContextCategory.STRUCTURAL_OR_UNSUPPORTED,
                "No established patient-specific candidate relationship is available.");
    }

    private CandidatePresentation contextual(CandidatePresentationBuilder builder,
            ContextCategory category, String limitation) {
        return new CandidatePresentation(
                builder.candidateId, builder.candidateName,
                CandidateCategory.CONTEXTUAL, category,
                D7_4Presentation.ORDINARY,
                true, List.of(), builder.edgeResults, builder.groupResults,
                List.of(), limitation);
    }

    private boolean isEligibleSatisfiedSupport(EdgeEvaluationResult edgeResult) {
        if (edgeResult.graphEdge() == null
                || edgeResult.outcome() != EvaluationOutcome.SATISFIED) return false;
        if (edgeResult.eligibilityDisposition() != EdgeEligibilityDisposition.ELIGIBLE_PERSON
                && edgeResult.eligibilityDisposition() != EdgeEligibilityDisposition.ELIGIBLE_COUPLE) {
            return false;
        }
        return edgeResult.graphEdge().type() == KnowledgeGraph.RelationshipType.SUPPORTS
                || edgeResult.graphEdge().type() == KnowledgeGraph.RelationshipType.INDICATES;
    }

    private void addEdgeSupport(String candidateId, EdgeEvaluationResult edgeResult,
            List<CandidateSupportTrace> traces, Set<String> keys) {
        Set<String> inputIds = edgeResult.contributingInputs().stream()
                .map(ClinicalInput::id)
                .collect(java.util.stream.Collectors.toCollection(TreeSet::new));
        String key = candidateId + "\u0000" + edgeResult.evaluatedSubject().name()
                + "\u0000EDGE\u0000" + edgeResult.edgeId()
                + "\u0000" + String.join("\u0000", inputIds);
        if (!keys.add(key)) return;
        traces.add(new CandidateSupportTrace(
                candidateId, CandidateSupportKind.EDGE_RESULT, edgeResult.edgeId(),
                null, edgeResult.evaluatedSubject(), inputIds,
                edgeResult.contributingInputs(),
                edgeResult.graphEdge() == null
                        ? List.of() : edgeResult.graphEdge().evidence()));
    }

    private void addGroupSupport(String candidateId,
            LogicalGroupEvaluator.LogicalGroupEvaluationResult group,
            List<CandidateSupportTrace> traces, Set<String> keys) {
        Set<String> inputIds = new TreeSet<>();
        List<ClinicalInput> inputs = new ArrayList<>();
        Subject subject = Subject.UNRESOLVED;
        for (var member : group.memberEvaluations()) {
            if (member.edgeResult() != null) {
                subject = member.edgeResult().evaluatedSubject();
                member.edgeResult().contributingInputs().stream()
                        .map(ClinicalInput::id)
                        .forEach(inputIds::add);
                inputs.addAll(member.edgeResult().contributingInputs());
            }
        }
        String key = candidateId + "\u0000GROUP\u0000" + group.groupId()
                + "\u0000" + String.join("\u0000", inputIds);
        if (!keys.add(key)) return;
        traces.add(new CandidateSupportTrace(
                candidateId, CandidateSupportKind.LOGICAL_GROUP_RESULT,
                null, group.groupId(), subject,
                inputIds, inputs, group.evidence()));
    }

    private KnowledgeGraph.GraphNode findNode(String nodeId) {
        return graph.nodes().stream()
                .filter(node -> node.id().equals(nodeId))
                .findFirst()
                .orElse(null);
    }

    private boolean isCandidateNode(KnowledgeGraph.GraphNode node) {
        return node != null
                && (node.type() == KnowledgeGraph.NodeType.DIAGNOSIS
                        || node.type() == KnowledgeGraph.NodeType.CONDITION);
    }

    private static final class CandidatePresentationBuilder {
        private final String candidateId;
        private final String candidateName;
        private final List<EdgeEvaluationResult> edgeResults = new ArrayList<>();
        private final List<LogicalGroupEvaluator.LogicalGroupEvaluationResult> groupResults =
                new ArrayList<>();
        private final List<RelationshipEligibilityPolicy.EdgePolicy> d7_4Policies =
                new ArrayList<>();

        private CandidatePresentationBuilder(String candidateId, String candidateName) {
            this.candidateId = candidateId;
            this.candidateName = candidateName;
        }

        private String candidateId() {
            return candidateId;
        }
    }
}
