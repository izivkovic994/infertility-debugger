package com.infertilitydebugger.backend.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

class GraphLoaderTests {

    @TempDir
    Path temporaryDirectory;

    private final GraphLoader loader = new GraphLoader(JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build());

    @Test
    void defaultPathLoadsTheConfiguredAuthoritativeGraphFromBackendWorkingDirectory() {
        Path path = GraphPathConfiguration.resolve(null, Map.of());

        assertEquals(Path.of("../fertility-knowledge-graph/fertility-knowledge-graph.json"), path);
        KnowledgeGraph graph = loader.load(path);
        assertEquals(50, graph.nodes().size());
        assertEquals(54, graph.edges().size());
    }

    @Test
    void propertyOverrideLoadsTheSpecifiedFile() throws IOException {
        Path graphPath = temporaryDirectory.resolve("graph.json");
        Files.writeString(graphPath, minimalGraph("property-graph"));
        Path configuredPath = GraphPathConfiguration.resolve(graphPath.toString(), Map.of());

        assertEquals("property-graph", loader.load(configuredPath).metadata().id());
    }

    @Test
    void injectedEnvironmentOverrideTakesPrecedenceWithoutChangingProcessEnvironment() throws IOException {
        Path propertyPath = temporaryDirectory.resolve("property.json");
        Path environmentPath = temporaryDirectory.resolve("environment.json");
        Files.writeString(propertyPath, minimalGraph("property-graph"));
        Files.writeString(environmentPath, minimalGraph("environment-graph"));
        Path configuredPath = GraphPathConfiguration.resolve(propertyPath.toString(),
                Map.of(GraphPathConfiguration.ENVIRONMENT_VARIABLE, environmentPath.toString()));

        assertEquals(environmentPath, configuredPath);
        assertEquals("environment-graph", loader.load(configuredPath).metadata().id());
    }

    @Test
    void missingFileReportsConfiguredLocationAndCategory() {
        Path missingPath = temporaryDirectory.resolve("missing.json");

        GraphLoadException failure = assertThrows(GraphLoadException.class, () -> loader.load(missingPath));

        assertEquals(GraphLoadException.Category.MISSING_FILE, failure.category());
        assertEquals(missingPath, failure.configuredPath());
        assertTrue(failure.getMessage().contains(missingPath.toString()));
    }

    @Test
    void unreadableLocationReportsConfiguredLocationAndCategory() {
        Path directoryPath = temporaryDirectory;

        GraphLoadException failure = assertThrows(GraphLoadException.class, () -> loader.load(directoryPath));

        assertEquals(GraphLoadException.Category.UNREADABLE_FILE, failure.category());
        assertEquals(directoryPath, failure.configuredPath());
    }

    @Test
    void malformedJsonReportsInvalidJsonAndDoesNotFallBack() throws IOException {
        Path malformedPath = temporaryDirectory.resolve("malformed.json");
        Files.writeString(malformedPath, "{ definitely not valid json");

        GraphLoadException failure = assertThrows(GraphLoadException.class, () -> loader.load(malformedPath));

        assertEquals(GraphLoadException.Category.INVALID_JSON, failure.category());
        assertEquals(malformedPath, failure.configuredPath());
    }

    private String minimalGraph(String id) {
        return """
                {
                  "metadata":{"id":"%s","version":"1.0.0","title":"Fixture",
                    "description":"Fixture graph","created":"2026-01-01","schema_version":"1.0.0"},
                  "nodes":[],"edges":[],"logical_groups":[]
                }
                """.formatted(id);
    }
}
