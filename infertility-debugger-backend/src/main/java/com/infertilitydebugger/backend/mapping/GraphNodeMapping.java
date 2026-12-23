package com.infertilitydebugger.backend.mapping;

import java.util.List;
import java.util.Objects;

/** Immutable catalog entry associating an input key with graph-node identifiers. */
public record GraphNodeMapping(
        String inputKey,
        String meaning,
        MappingStatus status,
        List<String> graphNodeTargets,
        List<TargetCondition> targetConditions,
        String subjectScope,
        List<String> restrictions) {

    public GraphNodeMapping {
        Objects.requireNonNull(inputKey, "inputKey");
        Objects.requireNonNull(meaning, "meaning");
        Objects.requireNonNull(status, "status");
        graphNodeTargets = List.copyOf(Objects.requireNonNull(graphNodeTargets, "graphNodeTargets"));
        targetConditions = List.copyOf(Objects.requireNonNull(targetConditions, "targetConditions"));
        Objects.requireNonNull(subjectScope, "subjectScope");
        restrictions = List.copyOf(Objects.requireNonNull(restrictions, "restrictions"));
    }

    /** Limits one target to records whose value at the JSON Pointer is one of the listed strings. */
    public record TargetCondition(String graphNodeTarget, String valuePath, List<String> oneOf) {
        public TargetCondition {
            Objects.requireNonNull(graphNodeTarget, "graphNodeTarget");
            Objects.requireNonNull(valuePath, "valuePath");
            oneOf = List.copyOf(Objects.requireNonNull(oneOf, "oneOf"));
        }
    }
}
