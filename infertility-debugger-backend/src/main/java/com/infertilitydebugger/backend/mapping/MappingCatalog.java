package com.infertilitydebugger.backend.mapping;

import java.util.List;
import java.util.Objects;

/** Immutable parsed view of the owner-approved mapping resource. */
public record MappingCatalog(
        String catalogVersion,
        String description,
        List<GraphNodeMapping> graphNodeMappings,
        List<ConditionFieldMapping> conditionFieldMappings) {

    public MappingCatalog {
        Objects.requireNonNull(catalogVersion, "catalogVersion");
        Objects.requireNonNull(description, "description");
        graphNodeMappings = List.copyOf(Objects.requireNonNull(graphNodeMappings, "graphNodeMappings"));
        conditionFieldMappings = List.copyOf(
                Objects.requireNonNull(conditionFieldMappings, "conditionFieldMappings"));
    }
}
