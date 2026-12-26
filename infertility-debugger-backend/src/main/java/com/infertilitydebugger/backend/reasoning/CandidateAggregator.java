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
import java.util.stream.Stream;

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

    /**
     * @param toConsider whether a Group 2 cause has a recorded feature or result that points to it, without
     *        being enough to support it. Otherwise a Group 2 cause is only an open question.
     * @param considerationTraces satisfied relationships that may only raise consideration. They are never
     *        support, also when something else supports the cause.
     */
    public record CandidatePresentation(
            String candidateNodeId,
            String candidateName,
            CandidateCategory category,
            ContextCategory contextCategory,
            D7_4Presentation d7_4Presentation,
            boolean provisional,
            boolean toConsider,
            List<CandidateSupportTrace> supportTraces,
            List<CandidateSupportTrace> considerationTraces,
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
            considerationTraces = List.copyOf(Objects.requireNonNull(considerationTraces));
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
                    false,
                    List.of(),
                    List.of(),
                    List.copyOf(edgeResults),
                    List.copyOf(groups),
                    List.copyOf(builder.d7_4Policies),
                    "Parallel unresolved couple-level candidate; incomplete or missing "
                            + "E045-E049 sufficiency does not establish unexplained infertility.");
        }

        // The members of a counted group contribute only through it (Section 7.1).
        Set<String> onlyThroughGroup = membersOfCountedGroups(builder.candidateId);
        List<EdgeEvaluationResult> freeEdges = edgeResults.stream()
                .filter(edge -> !onlyThroughGroup.contains(edge.edgeId())).toList();
        List<LogicalGroupEvaluator.LogicalGroupEvaluationResult> freeGroups = groups.stream()
                .filter(group -> !onlyThroughGroup.contains(group.groupId())).toList();

        List<CandidateSupportTrace> supportTraces = new ArrayList<>();
        List<CandidateSupportTrace> considerationTraces = new ArrayList<>();
        Set<String> supportKeys = new HashSet<>();

        for (LogicalGroupEvaluator.LogicalGroupEvaluationResult group : freeGroups) {
            if (group.outcome() == EvaluationOutcome.SATISFIED) {
                addGroupSupport(builder.candidateId, group, supportTraces, supportKeys);
            }
        }

        for (EdgeEvaluationResult edgeResult : freeEdges) {
            // Members of a satisfied group are already represented by it and are not independent support.
            if (freeGroups.stream().anyMatch(group -> group.outcome() == EvaluationOutcome.SATISFIED
                    && group.memberEvaluations().stream().anyMatch(member ->
                            member.memberReference().refId().equals(edgeResult.edgeId())))) {
                continue;
            }
            if (isEligibleSatisfiedSupport(edgeResult)) {
                addEdgeSupport(builder.candidateId, edgeResult,
                        raisesConsiderationOnly(edgeResult) ? considerationTraces : supportTraces, supportKeys);
            }
        }

        if (!supportTraces.isEmpty()) {
            return presentation(builder, CandidateCategory.GROUP_1_GRAPH_SUPPORTED_PROVISIONAL,
                    ContextCategory.NONE, false, supportTraces, considerationTraces,
                    "Provisional graph-supported candidate; no diagnosis is established.");
        }
        if (!considerationTraces.isEmpty()) {
            return presentation(builder, CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
                    ContextCategory.NONE, true, List.of(), considerationTraces,
                    "A recorded result raises consideration only; it does not support or confirm this cause.");
        }

        List<EvaluationOutcome> outcomes = Stream.concat(
                freeEdges.stream().map(EdgeEvaluationResult::outcome),
                freeGroups.stream().map(LogicalGroupEvaluator.LogicalGroupEvaluationResult::outcome)).toList();
        if (outcomes.contains(EvaluationOutcome.INDETERMINATE)) {
            boolean featurePresent = freeGroups.stream().anyMatch(group ->
                    group.outcome() == EvaluationOutcome.INDETERMINATE && group.criterion() != null
                            && !group.criterion().present().isEmpty());
            return presentation(builder, CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION,
                    ContextCategory.NONE, featurePresent, List.of(), List.of(),
                    "Relevant information is incomplete or conflicting; candidate remains provisional.");
        }
        if (outcomes.contains(EvaluationOutcome.UNSUPPORTED)) {
            return contextual(builder, ContextCategory.STRUCTURAL_OR_UNSUPPORTED,
                    "Relevant patient-specific semantics remain unsupported or unresolved.");
        }
        if (outcomes.isEmpty()) {
            return contextual(builder, ContextCategory.STRUCTURAL_OR_UNSUPPORTED,
                    "No established patient-specific candidate relationship is available.");
        }
        if (outcomes.stream().allMatch(outcome -> outcome == EvaluationOutcome.NOT_EVALUABLE)) {
            return contextual(builder, ContextCategory.NOT_EVALUABLE,
                    "All relevant candidate relationships are known not to apply.");
        }
        return contextual(builder, ContextCategory.NO_CURRENT_GRAPH_SUPPORTED_SUPPORT,
                freeEdges.isEmpty() ? "Applicable logical-group evaluation provides no eligible satisfied support."
                        : "Applicable evaluated relationships provide no eligible satisfied support.");
    }

    /** Whether a group places the cause itself and is not only a member of another counted group of the cause. */
    public boolean countsDirectly(String candidateId, String groupId) {
        return !membersOfCountedGroups(candidateId).contains(groupId);
    }

    /** The relationships and groups that belong, directly or through a group, to a counted group of the cause. */
    private Set<String> membersOfCountedGroups(String candidateId) {
        List<KnowledgeGraph.LogicalGroup> open = new ArrayList<>(graph.logicalGroups().stream()
                .filter(group -> group.targetNode().equals(candidateId)
                        && group.operator() == KnowledgeGraph.GroupOperator.AT_LEAST).toList());
        Set<String> members = new HashSet<>();
        while (!open.isEmpty()) {
            for (KnowledgeGraph.MemberReference member : open.removeLast().members()) {
                if (members.add(member.refId()) && member instanceof KnowledgeGraph.LogicalGroupMemberReference) {
                    graph.logicalGroups().stream().filter(group -> group.id().equals(member.refId()))
                            .forEach(open::add);
                }
            }
        }
        return members;
    }

    private boolean raisesConsiderationOnly(EdgeEvaluationResult edgeResult) {
        return policy.forEdge(edgeResult.edgeId()).contributionLimit()
                == RelationshipEligibilityPolicy.ContributionLimit.CONSIDERATION_ONLY;
    }

    private static CandidatePresentation presentation(CandidatePresentationBuilder builder,
            CandidateCategory category, ContextCategory context, boolean toConsider,
            List<CandidateSupportTrace> support, List<CandidateSupportTrace> consideration, String limitation) {
        return new CandidatePresentation(builder.candidateId, builder.candidateName, category, context,
                D7_4Presentation.ORDINARY, true, toConsider, support, consideration, builder.edgeResults,
                builder.groupResults, List.of(), limitation);
    }

    private CandidatePresentation contextual(CandidatePresentationBuilder builder,
            ContextCategory category, String limitation) {
        return presentation(builder, CandidateCategory.CONTEXTUAL, category, false, List.of(), List.of(),
                limitation);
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
        // Only the present features of a counted group support the cause.
        for (EdgeEvaluationResult member : group.criterion() != null
                ? group.presentEdgeResults() : group.countedEdgeResults()) {
            subject = member.evaluatedSubject();
            for (ClinicalInput input : member.contributingInputs()) {
                if (inputIds.add(input.id()) || group.criterion() == null) inputs.add(input);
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
