package com.infertilitydebugger.backend.mapping;

import java.util.List;
import java.util.Objects;

/** Immutable catalog entry associating an input key with graph-node identifiers. */
public record GraphNodeMapping(
        String inputKey,
        String meaning,
        MappingStatus status,
        List<String> graphNodeTargets,
        String subjectScope,
        List<String> restrictions) {

    public GraphNodeMapping {
        Objects.requireNonNull(inputKey, "inputKey");
        Objects.requireNonNull(meaning, "meaning");
        Objects.requireNonNull(status, "status");
        graphNodeTargets = List.copyOf(Objects.requireNonNull(graphNodeTargets, "graphNodeTargets"));
        Objects.requireNonNull(subjectScope, "subjectScope");
        restrictions = List.copyOf(Objects.requireNonNull(restrictions, "restrictions"));
    }
}
