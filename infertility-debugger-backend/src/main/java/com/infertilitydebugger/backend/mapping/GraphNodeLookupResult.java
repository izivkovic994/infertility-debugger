package com.infertilitydebugger.backend.mapping;

import java.util.List;
import java.util.Objects;

/** Explicit result of graph-node mapping lookup. */
public record GraphNodeLookupResult(
        String inputKey,
        MappingStatus status,
        List<String> graphNodeTargets,
        String meaning,
        String subjectScope,
        List<String> restrictions) {

    public GraphNodeLookupResult {
        Objects.requireNonNull(inputKey, "inputKey");
        Objects.requireNonNull(status, "status");
        graphNodeTargets = List.copyOf(Objects.requireNonNull(graphNodeTargets, "graphNodeTargets"));
        restrictions = List.copyOf(Objects.requireNonNull(restrictions, "restrictions"));
    }

    static GraphNodeLookupResult from(GraphNodeMapping mapping) {
        return new GraphNodeLookupResult(mapping.inputKey(), mapping.status(), mapping.graphNodeTargets(),
                mapping.meaning(), mapping.subjectScope(), mapping.restrictions());
    }

    static GraphNodeLookupResult outOfContract(String inputKey) {
        return new GraphNodeLookupResult(inputKey, MappingStatus.OUT_OF_CONTRACT, List.of(), null, null, List.of());
    }
}
