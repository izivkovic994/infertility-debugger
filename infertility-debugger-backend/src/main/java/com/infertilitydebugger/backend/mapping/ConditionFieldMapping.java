package com.infertilitydebugger.backend.mapping;

import java.util.List;
import java.util.Objects;

/** Approved input-to-condition-field association; it performs no condition evaluation. */
public record ConditionFieldMapping(
        String inputKey,
        String meaning,
        String edgeId,
        String conditionField,
        String operator,
        String valuePath,
        List<String> restrictions) {

    public ConditionFieldMapping {
        Objects.requireNonNull(inputKey, "inputKey");
        Objects.requireNonNull(meaning, "meaning");
        Objects.requireNonNull(edgeId, "edgeId");
        Objects.requireNonNull(conditionField, "conditionField");
        restrictions = restrictions == null ? List.of() : List.copyOf(restrictions);
    }
}
