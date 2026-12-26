package com.infertilitydebugger.backend.application;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphEdge;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphNode;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.NodeType;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.RelationshipType;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.ContributionLimit;
import com.infertilitydebugger.backend.traversal.TraversalPropagationPolicy;

/**
 * Which causes this version can find support for (Explainability Section 3.8). It is derived from the loaded
 * artifacts only and says nothing about a case. All lists follow graph order, which has no clinical meaning.
 */
public final class CauseCoverage {
    private static final List<Subject> PARTNERS = List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO);

    private final KnowledgeGraph graph;
    private final RelationshipEligibilityPolicy policy;
    private final TraversalPropagationPolicy propagation;
    private final ConditionEvaluator conditions;
    private final Set<String> mappedNodes;
    private final List<GraphNode> causes;
    private final Map<Subject, List<GraphEdge>> supporting;

    public CauseCoverage(KnowledgeGraph graph, MappingCatalog mapping, RelationshipEligibilityPolicy policy,
            TraversalPropagationPolicy propagation, ConditionEvaluator conditions) {
        this.graph = Objects.requireNonNull(graph);
        this.policy = Objects.requireNonNull(policy);
        this.propagation = Objects.requireNonNull(propagation);
        this.conditions = Objects.requireNonNull(conditions);
        this.mappedNodes = mapping.graphNodeMappings().stream()
                .filter(node -> node.status() == MappingStatus.MAPPED)
                .flatMap(node -> node.graphNodeTargets().stream()).collect(Collectors.toUnmodifiableSet());
        Set<String> coupleTargets = policy.unresolvedCoupleCandidatePolicies().stream()
                .map(RelationshipEligibilityPolicy.EdgePolicy::targetNodeId).collect(Collectors.toSet());
        this.causes = graph.nodes().stream()
                .filter(node -> node.type() == NodeType.CONDITION || node.type() == NodeType.DIAGNOSIS)
                .filter(node -> !coupleTargets.contains(node.id())).toList();
        Set<String> causeIds = causes.stream().map(GraphNode::id).collect(Collectors.toSet());
        this.supporting = PARTNERS.stream().collect(Collectors.toUnmodifiableMap(Function.identity(),
                partner -> graph.edges().stream().filter(edge -> isSupportType(edge)
                        && causeIds.contains(edge.target())
                        && canBeSatisfied(edge, partner, new HashSet<>())).toList()));
    }

    /** All conditions and diagnoses except Unexplained infertility, which the policy marks as couple-level. */
    public List<GraphNode> causes() {
        return causes;
    }

    public List<GraphNode> supportable(Subject partner) {
        return causes.stream().filter(cause -> canFindSupport(cause.id(), partner)).toList();
    }

    /** Causes that a result can raise for consideration, but never support. */
    public List<GraphNode> considerOnly(Subject partner) {
        return causes.stream().filter(cause -> canEvaluate(cause.id(), partner)
                && !canFindSupport(cause.id(), partner)).toList();
    }

    /** Causes that can be neither supported nor raised for consideration, for either partner. */
    public List<GraphNode> notEvaluated() {
        return causes.stream().filter(cause -> PARTNERS.stream()
                .noneMatch(partner -> canEvaluate(cause.id(), partner))).toList();
    }

    public boolean canFindSupport(String causeId, Subject partner) {
        return supporting.getOrDefault(partner, List.of()).stream().anyMatch(edge -> edge.target().equals(causeId)
                && policy.forEdge(edge.id()).contributionLimit() != ContributionLimit.CONSIDERATION_ONLY);
    }

    /** Whether this version can support the cause, or at least raise it for consideration. */
    public boolean canEvaluate(String causeId, Subject partner) {
        return supporting.getOrDefault(partner, List.of()).stream().anyMatch(edge -> edge.target().equals(causeId));
    }

    /** The relationships that can support a cause, or only raise its consideration, for at least one partner. */
    public List<GraphEdge> supportingRelationships() {
        return graph.edges().stream().filter(edge -> PARTNERS.stream()
                .anyMatch(partner -> supporting.get(partner).contains(edge))).toList();
    }

    static boolean isSupportType(GraphEdge edge) {
        return edge.type() == RelationshipType.SUPPORTS || edge.type() == RelationshipType.INDICATES;
    }

    /** @param visited the relationships already on this path, so that a cycle of derived findings ends */
    private boolean canBeSatisfied(GraphEdge edge, Subject partner, Set<String> visited) {
        var edgePolicy = policy.forEdge(edge.id());
        return visited.add(edge.id()) && policy.permits(edgePolicy, partner)
                && policy.permitsInput(edgePolicy, partner, partner)
                && !isInvestigation(edge.source()) && conditions.canExecute(edge)
                && (mappedNodes.contains(edge.source()) || propagation.rules().stream()
                        .filter(rule -> rule.downstreamEdgeId().equals(edge.id()))
                        .flatMap(rule -> graph.edges().stream()
                                .filter(upstream -> upstream.id().equals(rule.upstreamEdgeId())))
                        .anyMatch(upstream -> canBeSatisfied(upstream, partner, new HashSet<>(visited))));
    }

    /** The evaluator keeps an investigation as context and never as a result. */
    private boolean isInvestigation(String nodeId) {
        return graph.nodes().stream().anyMatch(node -> node.id().equals(nodeId)
                && node.type() == NodeType.INVESTIGATION);
    }
}
