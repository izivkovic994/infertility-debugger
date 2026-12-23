package com.infertilitydebugger.backend.traversal;

import java.util.List;
import java.util.Map;
import java.util.Objects;

import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;

public record TraversalResult(
        List<TraversalPath> paths,
        List<EdgeEvaluationResult> evaluatedEdges,
        List<CycleBoundary> cycleBoundaries,
        Map<String, EdgeEvaluationResult.ProcessingStatus> processingStatusByEdge,
        List<TraversalWorkItem> workItems,
        List<TraversedEdge> traversedEdges) {
    public TraversalResult {
        paths = List.copyOf(Objects.requireNonNull(paths));
        evaluatedEdges = List.copyOf(Objects.requireNonNull(evaluatedEdges));
        cycleBoundaries = List.copyOf(Objects.requireNonNull(cycleBoundaries));
        Objects.requireNonNull(processingStatusByEdge);
        workItems = List.copyOf(Objects.requireNonNull(workItems));
        traversedEdges = List.copyOf(Objects.requireNonNull(traversedEdges));
    }
}
