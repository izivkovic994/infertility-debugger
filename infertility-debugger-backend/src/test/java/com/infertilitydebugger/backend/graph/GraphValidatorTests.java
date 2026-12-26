package com.infertilitydebugger.backend.graph;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.json.JsonMapper;

class GraphValidatorTests {

    private static final Path AUTHORITATIVE_GRAPH = Path.of("..", "fertility-knowledge-graph",
            "fertility-knowledge-graph.json");
    private static final Path AUTHORITATIVE_SCHEMA = Path.of("..", "fertility-knowledge-graph", "data",
            "graph.schema.json");
    private static final Path AUTHORITATIVE_REGISTRY = Path.of("..", "fertility-knowledge-graph", "data",
            "sources.json");

    @TempDir
    Path temporaryDirectory;

    private final JsonMapper mapper = JsonMapper.builder().build();
    private ObjectNode graph;
    private Path graphPath;
    private Path registryPath;
    private GraphValidator validator;

    @BeforeEach
    void setUp() throws IOException {
        graph = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_GRAPH));
        graphPath = temporaryDirectory.resolve("graph.json");
        registryPath = temporaryDirectory.resolve("sources.json");
        Files.copy(AUTHORITATIVE_SCHEMA, temporaryDirectory.resolve("graph.schema.json"));
        Files.copy(AUTHORITATIVE_REGISTRY, registryPath);
        validator = new GraphValidator(mapper, temporaryDirectory.resolve("graph.schema.json"), registryPath);
    }

    @Test
    void validatesCompleteAuthoritativeGraphAndUsesDraft202012() throws IOException {
        writeGraph();

        assertDoesNotThrow(() -> validator.validate(Files.readString(graphPath), graphPath));
    }

    @Test
    void reportsMalformedGraphJsonSeparatelyFromSchemaValidation() {
        GraphValidationException exception = assertThrows(GraphValidationException.class,
                () -> validator.validate("{ invalid JSON", graphPath));

        assertEquals(GraphValidationException.Category.INVALID_JSON, exception.category());
        org.junit.jupiter.api.Assertions.assertTrue(exception.getMessage().contains(graphPath.toString()));
    }

    @Test
    void rejectsInvalidPropertyTypesAndMissingRequiredPropertiesAsSchemaErrors() throws IOException {
        object(graph.withArray("nodes").get(0)).put("name", 42);
        writeGraph();
        assertCategory(GraphValidationException.Category.SCHEMA);

        graph = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_GRAPH));
        object(graph.withArray("nodes").get(0)).remove("description");
        writeGraph();
        assertCategory(GraphValidationException.Category.SCHEMA);
    }

    @Test
    void rejectsSchemaViolationInConditionStructure() throws IOException {
        ObjectNode condition = object(object(edge("E053")).withArray("conditions").get(0));
        condition.put("operator", "invented_operator");
        writeGraph();

        assertCategory(GraphValidationException.Category.SCHEMA);
    }

    @Test
    void rejectsMissingRequiredEvidenceFieldsAsSchemaError() throws IOException {
        object(object(graph.withArray("edges").get(0)).withArray("evidence").get(0)).remove("document");
        writeGraph();

        assertCategory(GraphValidationException.Category.SCHEMA);
    }

    @Test
    void rejectsInvalidDateAndUriFormatsWithFormatAssertionsEnabled() throws IOException {
        object(graph.get("metadata")).put("created", "2026-13-44");
        writeGraph();
        assertCategory(GraphValidationException.Category.SCHEMA);

        graph = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_GRAPH));
        object(object(graph.withArray("edges").get(0)).withArray("evidence").get(0))
                .put("url", "not a uri");
        writeGraph();
        assertCategory(GraphValidationException.Category.SCHEMA);
    }

    @Test
    void rejectsDuplicateNodeIdentifiersAsStructuralError() throws IOException {
        object(graph.withArray("nodes").get(1)).put("id", graph.withArray("nodes").get(0).get("id").asString());
        writeGraph();

        assertCategory(GraphValidationException.Category.STRUCTURAL);
    }

    @Test
    void rejectsDanglingEdgeEndpointsAsStructuralError() throws IOException {
        object(graph.withArray("edges").get(0)).put("target", "NODE_DOES_NOT_EXIST");
        writeGraph();

        assertCategory(GraphValidationException.Category.STRUCTURAL);
    }

    @Test
    void rejectsInvalidLogicalGroupTargetAndMemberReferencesAsStructuralErrors() throws IOException {
        object(graph.withArray("logical_groups").get(0)).put("target_node", "MISSING_NODE");
        writeGraph();
        assertCategory(GraphValidationException.Category.STRUCTURAL);

        graph = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_GRAPH));
        object(object(graph.withArray("logical_groups").get(0)).withArray("members").get(0)).put("ref_id", "E999");
        writeGraph();
        assertCategory(GraphValidationException.Category.STRUCTURAL);
    }

    @Test
    void rejectsMissingAndCircularMemberGroupsAndCountsThatCannotBeReached() throws IOException {
        object(group("LG006").withArray("members").get(0)).put("ref_id", "LG999");
        writeGraph();
        assertStructural("references unknown identifier 'LG999'");

        reload();
        group("LG001").withArray("members").addObject().put("ref_type", "logical_group").put("ref_id", "LG006");
        writeGraph();
        assertStructural("logical group 'LG001' contains itself");
        assertStructural("logical group 'LG006' contains itself");

        reload();
        group("LG006").put("required_count", 4);
        writeGraph();
        assertStructural("required_count is higher than its number of members");
    }

    @Test
    void rejectsAnotherContentVersionAndAChangedCountedGroup() throws IOException {
        object(graph.get("metadata")).put("version", "2.2.0");
        writeGraph();
        assertStructural("approved snapshot mismatch");

        reload();
        group("LG006").put("required_count", 1);
        writeGraph();
        assertStructural("LG006 does not retain");
    }

    private void reload() throws IOException {
        graph = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_GRAPH));
    }

    private ObjectNode group(String id) {
        return byId("logical_groups", id);
    }

    private ObjectNode edge(String id) {
        return byId("edges", id);
    }

    private ObjectNode byId(String collection, String id) {
        return object(graph.withArray(collection).valueStream()
                .filter(item -> id.equals(item.path("id").asString())).findFirst().orElseThrow());
    }

    private void assertStructural(String message) {
        GraphValidationException exception = assertThrows(GraphValidationException.class,
                () -> validator.validate(Files.readString(graphPath), graphPath));
        assertEquals(GraphValidationException.Category.STRUCTURAL, exception.category());
        org.junit.jupiter.api.Assertions.assertTrue(exception.getMessage().contains(message), exception.getMessage());
    }

    @Test
    void rejectsUnresolvedRegistryReferenceAsRegistryError() throws IOException {
        ObjectNode registry = (ObjectNode) mapper.readTree(Files.readString(registryPath));
        ArrayNode sources = registry.withArray("sources");
        String usedSourceId = object(graph.withArray("edges").get(0)).withArray("evidence")
                .get(0).get("source_id").asString();
        for (int index = sources.size() - 1; index >= 0; index--) {
            if (usedSourceId.equals(sources.get(index).path("source_id").asString())) {
                sources.remove(index);
            }
        }
        Files.writeString(registryPath, mapper.writeValueAsString(registry));
        writeGraph();

        assertCategory(GraphValidationException.Category.REGISTRY);
    }

    @Test
    void rejectsMalformedAndDuplicateSourceRegistryEntries() throws IOException {
        ObjectNode registry = (ObjectNode) mapper.readTree(Files.readString(registryPath));
        registry.remove("sources");
        Files.writeString(registryPath, mapper.writeValueAsString(registry));
        writeGraph();
        assertCategory(GraphValidationException.Category.REGISTRY);

        registry = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_REGISTRY));
        ArrayNode sources = registry.withArray("sources");
        sources.add(sources.get(0).deepCopy());
        Files.writeString(registryPath, mapper.writeValueAsString(registry));
        assertCategory(GraphValidationException.Category.REGISTRY);
    }

    @Test
    void rejectsSchemaWithDifferentDialectInsteadOfSilentlyDowngrading() throws IOException {
        Path changedSchemaPath = temporaryDirectory.resolve("wrong-dialect.schema.json");
        ObjectNode schema = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_SCHEMA));
        schema.put("$schema", "http://json-schema.org/draft-07/schema#");
        Files.writeString(changedSchemaPath, mapper.writeValueAsString(schema));
        GraphValidator wrongDialectValidator = new GraphValidator(mapper, changedSchemaPath, registryPath);
        writeGraph();

        GraphValidationException exception = assertThrows(GraphValidationException.class,
                () -> wrongDialectValidator.validate(Files.readString(graphPath), graphPath));
        assertEquals(GraphValidationException.Category.SCHEMA, exception.category());
    }

    @Test
    void missingPdfsUnavailableUrlsAndIncompleteLocatorsDoNotBlockValidationOrAccessSources() throws IOException {
        ObjectNode registry = (ObjectNode) mapper.readTree(Files.readString(registryPath));
        for (var source : registry.withArray("sources")) {
            ObjectNode availability = object(source.get("source_material_availability"));
            availability.put("status", "UNAVAILABLE");
            ArrayNode locations = availability.withArray("local_locations");
            locations.removeAll();
            object(source).put("url", "https://unreachable.invalid/source");
        }
        Files.writeString(registryPath, mapper.writeValueAsString(registry));
        object(object(graph.withArray("edges").get(0)).withArray("evidence").get(0)).put("locator", "Chapter 2");
        writeGraph();

        assertDoesNotThrow(() -> validator.validate(Files.readString(graphPath), graphPath));
    }

    @Test
    void validatedLoaderReturnsGraphOnlyAfterSchemaStructureAndRegistryChecks() throws IOException {
        writeGraph();
        GraphLoader loader = new GraphLoader(mapper);

        KnowledgeGraph loaded = loader.loadValidated(graphPath, validator);

        assertEquals(54, loaded.nodes().size());
        assertEquals(59, loaded.edges().size());
    }

    private void assertCategory(GraphValidationException.Category category) throws IOException {
        GraphValidationException exception = assertThrows(GraphValidationException.class,
                () -> validator.validate(Files.readString(graphPath), graphPath));
        assertEquals(category, exception.category());
    }

    private void writeGraph() throws IOException {
        Files.writeString(graphPath, mapper.writeValueAsString(graph));
    }

    private ObjectNode object(tools.jackson.databind.JsonNode node) {
        return (ObjectNode) node;
    }
}
