package com.infertilitydebugger.backend.traversal;

import java.util.Objects;

import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;

/** Links one edge result to the exact path and inputs through which the edge was reached. */
public record TraversedEdge(TraversalWorkItem workItem, EdgeEvaluationResult result) {
    public TraversedEdge {
        Objects.requireNonNull(workItem);
        Objects.requireNonNull(result);
    }
}
