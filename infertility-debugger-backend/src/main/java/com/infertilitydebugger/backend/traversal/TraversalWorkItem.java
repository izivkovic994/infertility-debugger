package com.infertilitydebugger.backend.traversal;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.reasoning.DerivedConceptResult;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;

public record TraversalWorkItem(
        Subject subject,
        String currentNodeId,
        String outgoingEdgeId,
        TraversalAvailability availability,
        Set<String> originalInputIds,
        List<ClinicalInput> originalInputs,
        List<String> nodePath,
        List<String> edgePath,
        EdgeEvaluationResult upstreamEdgeResult,
        DerivedConceptResult derivedConceptResult,
        TraversalPropagationPolicy.Rule traversalRule,
        List<CycleBoundary> cycleBoundaries,
        List<String> visitedNodeIds) {
    public TraversalWorkItem {
        Objects.requireNonNull(subject);
        Objects.requireNonNull(currentNodeId);
        Objects.requireNonNull(availability);
        originalInputIds = Set.copyOf(Objects.requireNonNull(originalInputIds));
        originalInputs = List.copyOf(Objects.requireNonNull(originalInputs));
        nodePath = List.copyOf(Objects.requireNonNull(nodePath));
        edgePath = List.copyOf(Objects.requireNonNull(edgePath));
        cycleBoundaries = List.copyOf(Objects.requireNonNull(cycleBoundaries));
        visitedNodeIds = List.copyOf(Objects.requireNonNull(visitedNodeIds));
    }

    public TraversalPath pathIdentity() {
        return new TraversalPath(subject, edgePath, nodePath, originalInputIds);
    }

    public TraversalWorkItem withOutgoingEdge(String edgeId) {
        return new TraversalWorkItem(subject, currentNodeId, edgeId, availability,
                originalInputIds, originalInputs, nodePath, edgePath, upstreamEdgeResult,
                derivedConceptResult, traversalRule, cycleBoundaries, visitedNodeIds);
    }
}
