package com.infertilitydebugger.backend.traversal;

import java.util.List;
import java.util.Objects;

public record CycleBoundary(
        String edgeId,
        String repeatedNodeId,
        List<String> nodePath,
        List<String> edgePath) {
    public CycleBoundary {
        Objects.requireNonNull(edgeId);
        Objects.requireNonNull(repeatedNodeId);
        nodePath = List.copyOf(Objects.requireNonNull(nodePath));
        edgePath = List.copyOf(Objects.requireNonNull(edgePath));
    }
}
