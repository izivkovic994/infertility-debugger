package com.infertilitydebugger.backend.mapping;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Immutable deterministic lookup over the validated catalog. */
public final class MappingRegistry {

    private final Map<String, GraphNodeMapping> graphNodeMappings;
    private final Map<String, ConditionFieldMapping> conditionFieldMappings;

    public MappingRegistry(MappingCatalog catalog) {
        Objects.requireNonNull(catalog, "catalog");
        graphNodeMappings = catalog.graphNodeMappings().stream()
                .collect(Collectors.toUnmodifiableMap(GraphNodeMapping::inputKey, Function.identity()));
        conditionFieldMappings = catalog.conditionFieldMappings().stream()
                .collect(Collectors.toUnmodifiableMap(
                        mapping -> mapping.edgeId() + "\u0000" + mapping.conditionField(),
                        Function.identity()));
    }

    public GraphNodeLookupResult lookupGraphNodes(String inputKey) {
        Objects.requireNonNull(inputKey, "inputKey");
        GraphNodeMapping mapping = graphNodeMappings.get(inputKey);
        return mapping == null ? GraphNodeLookupResult.outOfContract(inputKey)
                : GraphNodeLookupResult.from(mapping);
    }

    /** Looks up condition-field metadata only; it does not evaluate information states or graph edges. */
    public Optional<ConditionFieldMapping> lookupConditionField(String inputKey) {
        Objects.requireNonNull(inputKey, "inputKey");
        return conditionFieldMappings.values().stream()
                .filter(mapping -> mapping.inputKey().equals(inputKey)).findFirst();
    }

    public Optional<ConditionFieldMapping> lookupConditionField(String edgeId, String conditionField) {
        Objects.requireNonNull(edgeId, "edgeId");
        Objects.requireNonNull(conditionField, "conditionField");
        return Optional.ofNullable(conditionFieldMappings.get(edgeId + "\u0000" + conditionField));
    }

    public Optional<ConditionFieldMapping> lookupConditionField(
            String edgeId, String conditionField, String inputKey) {
        return lookupConditionField(edgeId, conditionField)
                .filter(mapping -> mapping.inputKey().equals(inputKey));
    }
}
