package com.infertilitydebugger.backend.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.json.JsonMapper;

class InvestigationTargetMappingSchemaTests {

    private static final Path CATALOG = Path.of("..", "app-specification",
            "investigation-target-mappings-v1.json");
    private static final Path SCHEMA = Path.of("..", "app-specification",
            "investigation-target-mappings-v1.schema.json");

    private final JsonMapper mapper = JsonMapper.builder().build();
    private String catalogJson;
    private JsonNode catalog;
    private Schema validator;

    @BeforeEach
    void setUp() throws IOException {
        catalogJson = Files.readString(CATALOG, StandardCharsets.UTF_8);
        String schemaJson = Files.readString(SCHEMA, StandardCharsets.UTF_8);
        catalog = mapper.readTree(catalogJson);
        JsonNode schemaNode = mapper.readTree(schemaJson);
        assertEquals("https://json-schema.org/draft/2020-12/schema",
                schemaNode.path("$schema").asString());
        validator = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema(schemaNode);
        validator.initializeValidators();
    }

    @Test
    void actualRepositoryCatalogPassesDraft202012Schema() {
        assertTrue(validator.validate(catalogJson, InputFormat.JSON).isEmpty());
    }

    @Test
    void rejectsMissingRequiredAuthorization() {
        ObjectNode changed = copyCatalog();
        ((ObjectNode) changed.path("entries").get(0)).remove("discoveryAuthorization");
        assertSchemaRejects(changed);
    }

    @Test
    void rejectsInvalidAuthorizationEnum() {
        ObjectNode changed = copyCatalog();
        ((ObjectNode) changed.path("entries").get(0)).put("discoveryAuthorization", "YES");
        assertSchemaRejects(changed);
    }

    @Test
    void rejectsUnexpectedProperty() {
        ObjectNode changed = copyCatalog();
        ((ObjectNode) changed.path("entries").get(0)).put("unexpected", true);
        assertSchemaRejects(changed);
    }

    @Test
    void rejectsMissingMappingEntry() {
        ObjectNode changed = copyCatalog();
        ((ArrayNode) changed.path("entries")).remove(0);
        assertSchemaRejects(changed);
    }

    @Test
    void rejectsAdditionalUnauthorizedMappingEntry() {
        ObjectNode changed = copyCatalog();
        ObjectNode extra = (ObjectNode) changed.path("entries").get(0).deepCopy();
        extra.put("edgeId", "E999");
        ((ArrayNode) changed.path("entries")).add(extra);
        assertSchemaRejects(changed);
    }

    @Test
    void duplicateEdgeIdsAreRejectedByCrossArtifactUniquenessCheck() {
        ObjectNode changed = copyCatalog();
        ArrayNode entries = (ArrayNode) changed.path("entries");
        ((ObjectNode) entries.get(1)).put("edgeId", entries.get(0).path("edgeId").asString());
        assertTrue(validator.validate(mapper.writeValueAsString(changed), InputFormat.JSON).isEmpty(),
                "property-level uniqueness is outside JSON Schema uniqueItems");
        assertFalse(hasUniqueEdgeIds(entries));
    }

    @Test
    void rejectsInvalidSourceReferenceStructure() {
        ObjectNode changed = copyCatalog();
        ((ObjectNode) changed.path("entries").get(0)).put("sourceReferences", "SRC-003");
        assertSchemaRejects(changed);
    }

    @Test
    void rejectsEarlierVersions() {
        for (String version : List.of("1.1.0", "1.2.0")) {
            ObjectNode changed = copyCatalog();
            changed.put("version", version);
            assertSchemaRejects(changed);
        }
    }

    @Test
    void rejectsAMissingOrUnknownRelevanceRule() {
        ObjectNode missing = copyCatalog();
        ((ObjectNode) missing.path("entries").get(0)).remove("relevanceRule");
        assertSchemaRejects(missing);

        ObjectNode unknown = copyCatalog();
        ((ObjectNode) unknown.path("entries").get(0)).put("relevanceRule", "ALWAYS");
        assertSchemaRejects(unknown);
    }

    @Test
    void requiresExactlyNineResultAssociations() {
        ObjectNode missing = copyCatalog();
        missing.remove("resultAssociations");
        assertSchemaRejects(missing);

        ObjectNode eight = copyCatalog();
        ((ArrayNode) eight.path("resultAssociations")).remove(0);
        assertSchemaRejects(eight);

        ObjectNode ten = copyCatalog();
        ArrayNode associations = (ArrayNode) ten.path("resultAssociations");
        associations.add(associations.get(0).deepCopy());
        assertSchemaRejects(ten);
    }

    @ParameterizedTest
    @ValueSource(strings = {"inputKey", "investigationId", "edgeId", "sourceReferences", "answers", "limitation"})
    void everyResultAssociationPropertyIsRequiredAndNotEmpty(String property) {
        ObjectNode missing = copyCatalog();
        association(missing).remove(property);
        assertSchemaRejects(missing);

        ObjectNode empty = copyCatalog();
        if (property.equals("sourceReferences")) association(empty).putArray(property);
        else association(empty).put(property, "");
        assertSchemaRejects(empty);
    }

    @Test
    void rejectsMalformedResultAssociationValues() {
        for (var value : Map.of("inputKey", "AMH", "edgeId", "39", "sourceReferences", "SRC-003",
                "limitation", "  ", "unexpected", "x").entrySet()) {
            ObjectNode changed = copyCatalog();
            association(changed).put(value.getKey(), value.getValue());
            assertSchemaRejects(changed);
        }
        ObjectNode repeatedSource = copyCatalog();
        association(repeatedSource).putArray("sourceReferences").add("SRC-011").add("SRC-011");
        assertSchemaRejects(repeatedSource);
    }

    private static ObjectNode association(ObjectNode catalog) {
        return (ObjectNode) catalog.path("resultAssociations").get(0);
    }

    private ObjectNode copyCatalog() {
        return (ObjectNode) catalog.deepCopy();
    }

    private void assertSchemaRejects(JsonNode changed) {
        assertFalse(validator.validate(mapper.writeValueAsString(changed), InputFormat.JSON).isEmpty());
    }

    private static boolean hasUniqueEdgeIds(ArrayNode entries) {
        Set<String> ids = new HashSet<>();
        for (JsonNode entry : entries) {
            if (!ids.add(entry.path("edgeId").asString())) return false;
        }
        return true;
    }
}
