package com.infertilitydebugger.backend.mapping;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.core.io.Resource;

import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Loads and structurally validates the Clinical Input Model vocabulary registry. */
public final class VocabularyRegistryLoader {
    private final ObjectMapper mapper;

    public VocabularyRegistryLoader(ObjectMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper);
    }

    public VocabularyRegistry load(Resource registryResource, Resource schemaResource) {
        try (var registryInput = registryResource.getInputStream();
                var schemaInput = schemaResource.getInputStream()) {
            String registryJson = new String(registryInput.readAllBytes(), StandardCharsets.UTF_8);
            String schemaJson = new String(schemaInput.readAllBytes(), StandardCharsets.UTF_8);
            return load(registryJson, schemaJson);
        } catch (Exception exception) {
            throw new IllegalStateException("Could not load vocabulary registry resources", exception);
        }
    }

    public VocabularyRegistry load(String registryJson, String schemaJson) {
        try {
            JsonNode registryDocument = mapper.readTree(registryJson);
            JsonNode schemaDocument = mapper.readTree(schemaJson);
            if (!"https://json-schema.org/draft/2020-12/schema".equals(
                    schemaDocument.path("$schema").asString())) {
                throw new IllegalArgumentException("vocabulary schema must declare Draft 2020-12");
            }
            var schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema(schemaDocument);
            schema.initializeValidators();
            var errors = schema.validate(registryJson, InputFormat.JSON,
                    context -> context.executionConfig(config -> config.formatAssertionsEnabled(true)));
            if (!errors.isEmpty()) {
                throw new IllegalArgumentException("vocabulary registry schema errors: " + errors);
            }
            if (!"1.4.0".equals(registryDocument.path("registryVersion").asString())
                    || !"Clinical Input Model".equals(registryDocument.path("authority").asString())) {
                throw new IllegalArgumentException("unsupported or incorrectly owned vocabulary registry");
            }

            Set<String> pairs = new HashSet<>();
            List<VocabularyRegistry.FieldDefinition> definitions = new ArrayList<>();
            for (JsonNode entry : registryDocument.path("fieldDefinitions")) {
                String inputKey = entry.path("inputKey").asString();
                String valuePath = entry.path("valuePath").asString();
                if (!pairs.add(inputKey + "\u0000" + valuePath)) {
                    throw new IllegalArgumentException("duplicate vocabulary field-definition pair "
                            + inputKey + valuePath);
                }
                Set<String> values = new LinkedHashSet<>();
                for (JsonNode value : entry.path("recognizedValues")) values.add(value.asString());
                Set<String> inconclusive = new HashSet<>();
                for (JsonNode value : entry.path("inconclusiveValues")) inconclusive.add(value.asString());
                if (!values.containsAll(inconclusive)) {
                    throw new IllegalArgumentException("inconclusive value is not a recognized value of "
                            + inputKey + valuePath);
                }
                definitions.add(new VocabularyRegistry.FieldDefinition(inputKey, valuePath,
                        entry.path("expectedValueType").asString(),
                        entry.path("vocabularyId").asString(), values, inconclusive));
            }
            return new VocabularyRegistry(registryDocument.path("registryVersion").asString(), definitions);
        } catch (IllegalArgumentException | tools.jackson.core.JacksonException exception) {
            throw new IllegalStateException("Invalid vocabulary registry configuration", exception);
        }
    }
}
