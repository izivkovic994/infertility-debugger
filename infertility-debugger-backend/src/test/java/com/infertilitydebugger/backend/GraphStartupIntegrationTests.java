package com.infertilitydebugger.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import com.infertilitydebugger.backend.graph.GraphValidationException;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.json.JsonMapper;

class GraphStartupIntegrationTests {

    private static final Path AUTHORITATIVE_GRAPH = Path.of("..", "fertility-knowledge-graph",
            "fertility-knowledge-graph.json");
    private static final Path AUTHORITATIVE_SCHEMA = Path.of("..", "fertility-knowledge-graph", "data",
            "graph.schema.json");
    private static final Path AUTHORITATIVE_REGISTRY = Path.of("..", "fertility-knowledge-graph", "data",
            "sources.json");

    @TempDir
    Path temporaryDirectory;

    private final ObjectMapper mapper = JsonMapper.builder().build();

    @Test
    void startsWithValidatedAuthoritativeGraphAndPublishesGraphBean() {
        try (ConfigurableApplicationContext context = start()) {
            KnowledgeGraph graph = context.getBean(KnowledgeGraph.class);
            assertEquals(50, graph.nodes().size());
            assertEquals(54, graph.edges().size());
            assertEquals(1, graph.logicalGroups().size());
        }
    }

    @Test
    void missingGraphPreventsStartupWithConfiguredPathAndFailureCategory() {
        Path missing = temporaryDirectory.resolve("missing-graph.json");
        assertStartupFailure(missing, "MISSING_FILE", "--app.graph.path=" + missing);
    }

    @Test
    void unreadableGraphLocationPreventsStartupWithConfiguredPathAndFailureCategory() {
        assertStartupFailure(temporaryDirectory, "UNREADABLE_FILE",
                "--app.graph.path=" + temporaryDirectory);
    }

    @Test
    void malformedJsonPreventsStartupWithConfiguredPathAndFailureCategory() throws IOException {
        Path graphPath = temporaryDirectory.resolve("malformed-graph.json");
        Files.writeString(graphPath, "{ invalid graph JSON");
        assertStartupFailure(graphPath, "INVALID_JSON", "--app.graph.path=" + graphPath);
    }

    @Test
    void schemaInvalidGraphPreventsStartup() throws IOException {
        Path graphPath = writeGraph(graph -> object(graph.withArray("nodes").get(0)).put("name", 7));
        assertStartupFailure(graphPath, "SCHEMA", "--app.graph.path=" + graphPath);
    }

    @Test
    void structurallyInvalidGraphPreventsStartup() throws IOException {
        Path graphPath = writeGraph(graph -> object(graph.withArray("edges").get(0))
                .put("target", "UNKNOWN_NODE"));
        assertStartupFailure(graphPath, "STRUCTURAL", "--app.graph.path=" + graphPath);
    }

    @Test
    void unresolvedSourceRegistryReferencePreventsStartup() throws IOException {
        Path graphPath = writeGraph(graph -> { });
        Path registryPath = temporaryDirectory.resolve("sources.json");
        ObjectNode registry = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_REGISTRY));
        ArrayNode sources = registry.withArray("sources");
        JsonNode firstEvidence = mapper.readTree(Files.readString(graphPath)).path("edges").get(0)
                .path("evidence").get(0);
        String requiredSourceId = firstEvidence.path("source_id").asText();
        for (int index = sources.size() - 1; index >= 0; index--) {
            if (requiredSourceId.equals(sources.get(index).path("source_id").asText())) {
                sources.remove(index);
            }
        }
        Files.writeString(registryPath, mapper.writeValueAsString(registry));

        assertStartupFailure(graphPath, "REGISTRY", "--app.graph.path=" + graphPath,
                "--app.graph.registry-path=" + registryPath);
    }

    private void assertStartupFailure(Path configuredGraphPath, String category, String... arguments) {
        RuntimeException exception = assertThrows(RuntimeException.class, () -> start(arguments));
        String diagnostics = causeMessages(exception);
        assertTrue(diagnostics.contains(configuredGraphPath.toString()), diagnostics);
        assertTrue(diagnostics.contains(category), diagnostics);
    }

    private ConfigurableApplicationContext start(String... arguments) {
        return new SpringApplicationBuilder(InfertilityDebuggerBackendApplication.class)
                .web(WebApplicationType.NONE)
                .run(arguments);
    }

    private Path writeGraph(java.util.function.Consumer<ObjectNode> mutation) throws IOException {
        ObjectNode graph = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_GRAPH));
        mutation.accept(graph);
        Path graphPath = temporaryDirectory.resolve("graph-" + System.nanoTime() + ".json");
        Files.writeString(graphPath, mapper.writeValueAsString(graph));
        return graphPath;
    }

    private String causeMessages(Throwable throwable) {
        List<String> messages = new ArrayList<>();
        for (Throwable current = throwable; current != null; current = current.getCause()) {
            if (current.getMessage() != null) {
                messages.add(current.getMessage());
            }
        }
        return String.join(" | ", messages);
    }

    private ObjectNode object(JsonNode node) {
        return (ObjectNode) node;
    }
}
