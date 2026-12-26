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

import com.infertilitydebugger.backend.application.SourcePassageSelection;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.traversal.TraversalPropagationPolicy;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.json.JsonMapper;

class GraphStartupIntegrationTests {

    private static final Path AUTHORITATIVE_GRAPH = Path.of("..", "fertility-knowledge-graph",
            "fertility-knowledge-graph.json");
    private static final Path AUTHORITATIVE_REGISTRY = Path.of("..", "fertility-knowledge-graph", "data",
            "sources.json");

    @TempDir
    Path temporaryDirectory;

    private final ObjectMapper mapper = JsonMapper.builder().build();

    @Test
    void startsWithValidatedAuthoritativeGraphAndPublishesGraphBean() {
        try (ConfigurableApplicationContext context = start()) {
            KnowledgeGraph graph = context.getBean(KnowledgeGraph.class);
            assertEquals(54, graph.nodes().size());
            assertEquals(59, graph.edges().size());
            assertEquals(2, graph.logicalGroups().size());
            assertEquals("3.0.0", graph.metadata().version());
            assertEquals("3.0.0", context.getBean(MappingCatalog.class).catalogVersion());
            assertEquals("1.3.0", context.getBean(VocabularyRegistry.class).registryVersion());
            assertEquals("2.0.0", context.getBean(InvestigationTargetMappingCatalog.class).version());
            assertEquals("1.1.0", context.getBean(TraversalPropagationPolicy.class).policyVersion());
            // The policy and the passage selection have no version in the application. Their loaders accept only
            // 1.2.0 and 1.1.0.
            assertTrue(context.getBean(RelationshipEligibilityPolicy.class).ageRule("LG006").isPresent());
            assertEquals(List.of(0, 1), context.getBean(SourcePassageSelection.class).evidenceIndexes("E065"));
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
    void aMissingMemberACircularGroupOrAnUnreachableCountPreventsStartup() throws IOException {
        List<java.util.function.Consumer<ObjectNode>> changes = List.of(
                graph -> object(group(graph, 1).withArray("members").get(1)).put("ref_id", "E999"),
                graph -> group(graph, 0).withArray("members").addObject().put("ref_type", "logical_group")
                        .put("ref_id", "LG006"),
                graph -> group(graph, 1).put("required_count", 4),
                graph -> object(graph.get("metadata")).put("version", "2.2.0"));
        for (var change : changes) {
            Path graphPath = writeGraph(change);
            assertStartupFailure(graphPath, "STRUCTURAL", "--app.graph.path=" + graphPath);
        }
    }

    @Test
    void aPolicyThatDiffersFromTheGraphPreventsStartup() throws IOException {
        ObjectNode policy = (ObjectNode) mapper.readTree(Files.readString(Path.of("..", "app-specification",
                "task-011-v1-relationship-eligibility-policy.json")));
        object(policy.withArray("edges").get(0)).put("graphDescription", "Another description.");
        Path file = Files.writeString(temporaryDirectory.resolve("policy.json"), mapper.writeValueAsString(policy));
        RuntimeException failure = assertThrows(RuntimeException.class,
                () -> start("--app.reasoning.policy-path=" + file));
        assertTrue(causeMessages(failure).contains("policy copy differs from graph edge E001"));
    }

    private ObjectNode group(ObjectNode graph, int index) {
        return object(graph.withArray("logical_groups").get(index));
    }

    @Test
    void unresolvedSourceRegistryReferencePreventsStartup() throws IOException {
        Path graphPath = writeGraph(graph -> { });
        Path registryPath = temporaryDirectory.resolve("sources.json");
        ObjectNode registry = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_REGISTRY));
        ArrayNode sources = registry.withArray("sources");
        JsonNode firstEvidence = mapper.readTree(Files.readString(graphPath)).path("edges").get(0)
                .path("evidence").get(0);
        String requiredSourceId = firstEvidence.path("source_id").asString();
        for (int index = sources.size() - 1; index >= 0; index--) {
            if (requiredSourceId.equals(sources.get(index).path("source_id").asString())) {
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
