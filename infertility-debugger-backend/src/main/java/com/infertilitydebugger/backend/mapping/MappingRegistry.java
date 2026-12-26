package com.infertilitydebugger.backend.mapping;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;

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

    /** Looks up the graph nodes for one record, leaving out targets whose recorded-value condition is not met. */
    public GraphNodeLookupResult lookupGraphNodes(ClinicalInput input) {
        GraphNodeLookupResult lookup = lookupGraphNodes(input.concept());
        GraphNodeMapping mapping = graphNodeMappings.get(input.concept());
        if (mapping == null || mapping.targetConditions().isEmpty()) return lookup;
        return new GraphNodeLookupResult(lookup.inputKey(), lookup.status(),
                lookup.graphNodeTargets().stream().filter(target -> mapping.targetConditions().stream()
                        .filter(condition -> condition.graphNodeTarget().equals(target))
                        .allMatch(condition -> hasRecordedValue(input, condition))).toList(),
                lookup.meaning(), lookup.subjectScope(), lookup.restrictions());
    }

    /** Whether a record can show this node itself. Otherwise the node exists only as a derived finding. */
    public boolean hasInput(String graphNodeId) {
        return graphNodeMappings.values().stream()
                .anyMatch(mapping -> mapping.graphNodeTargets().contains(graphNodeId));
    }

    private static boolean hasRecordedValue(ClinicalInput input, GraphNodeMapping.TargetCondition condition) {
        if (input.value() == null) return false;
        var recorded = input.value().at(condition.valuePath());
        return recorded.isString() && condition.oneOf().contains(recorded.asString());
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
