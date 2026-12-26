package com.infertilitydebugger.backend.traversal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.GraphNodeLookupResult;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;

/** Deterministic, path-local graph traversal without candidate aggregation or traversal seeding by implication. */
public final class GraphTraversalEngine {
    private final KnowledgeGraph graph;
    private final MappingRegistry mapping;
    private final TraversalPropagationPolicy propagationPolicy;
    private final RelationshipEvaluator relationshipEvaluator;

    public GraphTraversalEngine(KnowledgeGraph graph, MappingRegistry mapping,
            TraversalPropagationPolicy propagationPolicy,
            RelationshipEvaluator relationshipEvaluator) {
        this.graph = Objects.requireNonNull(graph);
        this.mapping = Objects.requireNonNull(mapping);
        this.propagationPolicy = Objects.requireNonNull(propagationPolicy);
        this.relationshipEvaluator = Objects.requireNonNull(relationshipEvaluator);
    }

    public TraversalResult traverse(ClinicalCase clinicalCase) {
        Objects.requireNonNull(clinicalCase);
        return traverseCore(clinicalCase, createDirectSeeds(clinicalCase));
    }

    public TraversalResult traverse(ClinicalCase clinicalCase,
            List<TraversalWorkItem> initialSeeds) {
        Objects.requireNonNull(clinicalCase);
        return traverseCore(clinicalCase, initialSeeds);
    }

    private TraversalResult traverseCore(ClinicalCase clinicalCase,
            List<TraversalWorkItem> initialSeeds) {
        PriorityQueue<TraversalWorkItem> queue = new PriorityQueue<>(workItemComparator());
        Set<String> processedEdges = new HashSet<>();
        Set<TraversalPath> paths = new LinkedHashSet<>();
        List<TraversalWorkItem> workItems = new ArrayList<>();
        List<EdgeEvaluationResult> evaluatedEdges = new ArrayList<>();
        List<TraversedEdge> traversedEdges = new ArrayList<>();
        List<CycleBoundary> cycleBoundaries = new ArrayList<>();

        for (TraversalWorkItem seed : initialSeeds) {
            queue.add(seed);
            workItems.add(seed);
        }

        while (!queue.isEmpty()) {
            TraversalWorkItem item = queue.remove();
            if (item.outgoingEdgeId() == null) {
                enqueueOutgoingEdges(queue, item);
                continue;
            }

            KnowledgeGraph.GraphEdge edge = findEdge(item.outgoingEdgeId());
            if (edge == null || !edge.source().equals(item.currentNodeId())) continue;

            String dedupeKey = item.subject().name() + "\u0000"
                    + item.outgoingEdgeId() + "\u0000"
                    + String.join("\u0000", sortedInputIds(item.originalInputIds()))
                    + "\u0000" + String.join("\u0000", item.edgePath());
            if (!processedEdges.add(dedupeKey)) continue;

            Set<String> availableIntermediateNodes = item.availability()
                    == TraversalAvailability.AUTHORIZED_DERIVED_INTERMEDIATE
                    ? Set.of(item.currentNodeId()) : Set.of();
            EdgeEvaluationResult result = relationshipEvaluator.evaluate(
                    edge.id(), item.subject(), clinicalCase,
                    availableIntermediateNodes, item.originalInputs());

            if (item.availability() == TraversalAvailability.AUTHORIZED_DERIVED_INTERMEDIATE
                    && (result.outcome() == EvaluationOutcome.INDETERMINATE
                            || result.outcome() == EvaluationOutcome.UNSUPPORTED
                            || result.outcome() == EvaluationOutcome.NOT_EVALUABLE)) {
                result = asRelevantButUnresolved(result);
            }

            evaluatedEdges.add(result);
            traversedEdges.add(new TraversedEdge(item, result));
            paths.add(item.pathIdentity());

            if (edge.target().equals(item.currentNodeId())
                    || item.visitedNodeIds().contains(edge.target())) {
                CycleBoundary boundary = new CycleBoundary(
                        edge.id(), edge.target(), item.nodePath(), item.edgePath());
                cycleBoundaries.add(boundary);
                continue;
            }

            if (result.derivedConceptResult() != null
                    && result.outcome() == EvaluationOutcome.SATISFIED) {
                enqueueAuthorizedDerivedTargets(queue, item, edge, result, workItems);
            }

        }

        Map<String, EdgeEvaluationResult.ProcessingStatus> completeStatus =
                new HashMap<>();
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            completeStatus.put(edge.id(),
                    evaluatedEdges.stream()
                            .filter(result -> result.edgeId().equals(edge.id()))
                            .map(EdgeEvaluationResult::processingStatus)
                            .findFirst()
                            .orElse(EdgeEvaluationResult.ProcessingStatus.NOT_REACHED_OR_NOT_RELEVANT));
        }

        return new TraversalResult(List.copyOf(paths),
                evaluatedEdges, cycleBoundaries, completeStatus, workItems, traversedEdges);
    }

    private void enqueueOutgoingEdges(PriorityQueue<TraversalWorkItem> queue,
            TraversalWorkItem item) {
        if (item.availability() == TraversalAvailability.AUTHORIZED_DERIVED_INTERMEDIATE) {
            for (TraversalPropagationPolicy.Rule rule : propagationPolicy.rules()) {
                if (!rule.derivedNodeId().equals(item.currentNodeId())) continue;
                KnowledgeGraph.GraphEdge downstream = findEdge(rule.downstreamEdgeId());
                if (downstream == null || !downstream.source().equals(item.currentNodeId())) continue;
                TraversalWorkItem edgeItem = item.withOutgoingEdge(downstream.id());
                queue.add(edgeItem);
            }
            return;
        }
        for (KnowledgeGraph.GraphEdge edge : graph.edges().stream()
                .filter(candidate -> candidate.source().equals(item.currentNodeId()))
                .sorted(Comparator.comparing(KnowledgeGraph.GraphEdge::id))
                .toList()) {
            queue.add(item.withOutgoingEdge(edge.id()));
        }
    }

    private void enqueueAuthorizedDerivedTargets(PriorityQueue<TraversalWorkItem> queue,
            TraversalWorkItem item, KnowledgeGraph.GraphEdge upstream,
            EdgeEvaluationResult result, List<TraversalWorkItem> workItems) {
        for (TraversalPropagationPolicy.Rule rule : propagationPolicy.rules()) {
            if (!rule.upstreamEdgeId().equals(upstream.id())) continue;
            KnowledgeGraph.GraphEdge downstream = findEdge(rule.downstreamEdgeId());
            if (downstream == null || !downstream.source().equals(rule.derivedNodeId())) continue;
            if (!rule.derivedNodeId().equals(upstream.target())) continue;

            List<String> nodePath = append(item.nodePath(), rule.derivedNodeId());
            List<String> edgePath = append(item.edgePath(), upstream.id());
            TraversalWorkItem derived = new TraversalWorkItem(
                    item.subject(), rule.derivedNodeId(), null,
                    TraversalAvailability.AUTHORIZED_DERIVED_INTERMEDIATE,
                    item.originalInputIds(), item.originalInputs(),
                    nodePath, edgePath, result, result.derivedConceptResult(),
                    rule, List.of(), append(item.visitedNodeIds(), rule.derivedNodeId()));
            queue.add(derived);
            workItems.add(derived);
        }
    }

    private KnowledgeGraph.GraphEdge findEdge(String edgeId) {
        return graph.edges().stream()
                .filter(edge -> edge.id().equals(edgeId))
                .findFirst()
                .orElse(null);
    }

    private EdgeEvaluationResult asRelevantButUnresolved(EdgeEvaluationResult result) {
        return new EdgeEvaluationResult(result.edgeId(), result.evaluatedSubject(),
                result.eligibilityDisposition(), result.outcome(), result.conditionOutcome(),
                result.contributingInputs(), result.excludedInputs(), result.explanation(),
                result.graphEdge(), result.edgeDirection(),
                EdgeEvaluationResult.ProcessingStatus.RELEVANT_BUT_UNRESOLVED,
                result.inputTraces(), result.derivedConceptResult(), result.rangeComparisons());
    }

    private List<TraversalWorkItem> createDirectSeeds(ClinicalCase clinicalCase) {
        // Records of one subject for one graph node are evaluated together so conflicts stay visible.
        Map<Subject, Map<String, List<ClinicalInput>>> inputsByNode = new LinkedHashMap<>();
        for (ClinicalInput input : clinicalCase.allInputs()) {
            if (input.attribution().subject() == Subject.UNRESOLVED
                    || input.attribution().subject() == null) continue;
            GraphNodeLookupResult lookup = mapping.lookupGraphNodes(input);
            if (lookup.status() != MappingStatus.MAPPED) continue;
            for (String nodeId : lookup.graphNodeTargets()) {
                inputsByNode.computeIfAbsent(input.attribution().subject(), key -> new LinkedHashMap<>())
                        .computeIfAbsent(nodeId, key -> new ArrayList<>()).add(input);
            }
        }
        List<TraversalWorkItem> seeds = new ArrayList<>();
        inputsByNode.forEach((subject, byNode) -> byNode.forEach((nodeId, inputs) ->
                seeds.add(new TraversalWorkItem(
                        subject, nodeId, null, TraversalAvailability.DIRECT_MAPPING,
                        inputs.stream().map(ClinicalInput::id).collect(Collectors.toSet()),
                        inputs, List.of(nodeId), List.of(), null, null,
                        null, List.of(), List.of(nodeId)))));
        return seeds;
    }

    private static Comparator<TraversalWorkItem> workItemComparator() {
        return Comparator
                .comparingInt((TraversalWorkItem item) -> subjectOrder(item.subject()))
                .thenComparing(TraversalWorkItem::currentNodeId)
                .thenComparing(item -> String.join("\u0000",
                        sortedInputIds(item.originalInputIds())))
                .thenComparing(item -> String.join("\u0000", item.edgePath()))
                .thenComparing(item -> item.outgoingEdgeId() == null
                        ? "" : item.outgoingEdgeId());
    }

    private static int subjectOrder(Subject subject) {
        return switch (subject) {
            case PARTNER_ONE -> 0;
            case PARTNER_TWO -> 1;
            case COUPLE -> 2;
            case UNRESOLVED -> 3;
        };
    }

    private static List<String> sortedInputIds(Set<String> inputIds) {
        return new ArrayList<>(new TreeSet<>(inputIds));
    }

    private static List<String> append(List<String> values, String value) {
        List<String> result = new ArrayList<>(values);
        result.add(value);
        return List.copyOf(result);
    }
}
