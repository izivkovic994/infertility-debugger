package com.infertilitydebugger.backend.mapping;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Machine-readable recognized values owned by the Clinical Input Model. */
public final class VocabularyRegistry {
    /**
     * @param recognizedValues in the order of the vocabulary
     * @param inconclusiveValues recognized values that record an unclear finding
     */
    public record FieldDefinition(
            String inputKey,
            String valuePath,
            String expectedValueType,
            String vocabularyId,
            Set<String> recognizedValues,
            Set<String> inconclusiveValues) {
        public FieldDefinition {
            Objects.requireNonNull(inputKey);
            Objects.requireNonNull(valuePath);
            Objects.requireNonNull(expectedValueType);
            Objects.requireNonNull(vocabularyId);
            recognizedValues = Collections.unmodifiableSet(
                    new LinkedHashSet<>(Objects.requireNonNull(recognizedValues)));
            inconclusiveValues = Set.copyOf(Objects.requireNonNull(inconclusiveValues));
        }
    }

    private final String registryVersion;
    private final Map<String, FieldDefinition> definitions;

    public VocabularyRegistry(String registryVersion, List<FieldDefinition> definitions) {
        this.registryVersion = Objects.requireNonNull(registryVersion);
        this.definitions = List.copyOf(Objects.requireNonNull(definitions)).stream()
                .collect(Collectors.toUnmodifiableMap(
                        definition -> definition.inputKey() + "\u0000" + definition.valuePath(),
                        Function.identity()));
    }

    public String registryVersion() {
        return registryVersion;
    }

    /** Every vocabulary of an input. */
    public List<FieldDefinition> definitions(String inputKey) {
        return definitions.values().stream().filter(definition -> definition.inputKey().equals(inputKey)).toList();
    }

    public FieldDefinition definition(String inputKey, String valuePath) {
        return definitions.get(inputKey + "\u0000" + valuePath);
    }
}
