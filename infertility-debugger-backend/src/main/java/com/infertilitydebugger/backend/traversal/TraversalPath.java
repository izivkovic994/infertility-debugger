package com.infertilitydebugger.backend.traversal;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;

public record TraversalPath(
        Subject subject,
        List<String> orderedEdgeIds,
        List<String> orderedNodeIds,
        Set<String> originalInputIds) {
    public TraversalPath {
        Objects.requireNonNull(subject);
        orderedEdgeIds = List.copyOf(Objects.requireNonNull(orderedEdgeIds));
        orderedNodeIds = List.copyOf(Objects.requireNonNull(orderedNodeIds));
        originalInputIds = Set.copyOf(Objects.requireNonNull(originalInputIds));
    }
}
