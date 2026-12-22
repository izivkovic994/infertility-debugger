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
                .collect(Collectors.toUnmodifiableMap(ConditionFieldMapping::inputKey, Function.identity()));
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
        return Optional.ofNullable(conditionFieldMappings.get(inputKey));
    }
}
