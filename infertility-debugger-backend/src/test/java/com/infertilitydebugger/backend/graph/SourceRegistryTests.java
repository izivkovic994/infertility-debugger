package com.infertilitydebugger.backend.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.infertilitydebugger.backend.graph.SourceRegistry.Availability;

import tools.jackson.databind.json.JsonMapper;

class SourceRegistryTests {
    private static final String BIBLIOGRAPHY = """
            "title": "T", "source_version": "V", "publication_year": 2024, "url": "https://example.invalid", """;

    @TempDir
    Path directory;

    @Test
    void authoritativeRegistryResolvesEveryGraphCitation() {
        JsonMapper mapper = JsonMapper.builder().build();
        KnowledgeGraph graph = new GraphLoader(mapper).load(Path.of(
                "..", "fertility-knowledge-graph", "fertility-knowledge-graph.json"));
        SourceRegistry registry = SourceRegistry.load(mapper,
                Path.of("..", "fertility-knowledge-graph", "data", "sources.json"));

        assertTrue(graph.edges().stream().flatMap(edge -> edge.evidence().stream())
                .allMatch(evidence -> registry.find(evidence.sourceId()).isPresent()));
        var source = registry.find("SRC-001").orElseThrow();
        assertEquals(Availability.AVAILABLE, source.availability());
        assertEquals("AVAILABLE_LOCALLY", source.recordedStatus());
        assertEquals(List.of(), source.missingFields());
        assertTrue(registry.find("SRC-999").isEmpty());
    }

    @Test
    void onlyAvailableLocallyIsRecognizedAsAvailable() throws IOException {
        SourceRegistry registry = load("""
                {"sources": [
                  {"source_id": "A", %1$s "source_material_availability":
                      {"status": "AVAILABLE_LOCALLY", "local_locations": ["does/not/exist.pdf"]}},
                  {"source_id": "B", %1$s "source_material_availability": {"status": "UNAVAILABLE"}},
                  {"source_id": "C", %1$s "source_material_availability":
                      {"status": "AVAILABLE_LOCALLY", "local_locations": []}},
                  {"source_id": "D", %1$s "source_material_availability": {"status": "SOMETHING_ELSE"}},
                  {"source_id": "E"},
                  {"source_id": "F", %1$s "source_material_availability": {"status": "NOT_AVAILABLE"}},
                  {"source_id": "G", %1$s "source_material_availability": {"status": "  "}},
                  {"source_id": "H", %1$s "source_material_availability": {"status": 7}},
                  {"source_id": "I", %1$s "source_material_availability": "AVAILABLE_LOCALLY"},
                  {"source_id": "J", %1$s "source_material_availability": {"status": "AVAILABLE_LOCALLY"}}
                ]}""".formatted(BIBLIOGRAPHY));

        // Recorded availability is reported as recorded: the missing file is not checked or opened.
        // A missing location does not override the recorded status; it stays visible as an empty list.
        for (String available : List.of("A", "C", "J")) {
            assertEquals(Availability.AVAILABLE, registry.find(available).orElseThrow().availability(), available);
        }
        assertEquals(List.of("does/not/exist.pdf"), registry.find("A").orElseThrow().localLocations());
        assertEquals(List.of(), registry.find("C").orElseThrow().localLocations());
        for (String incomplete : List.of("B", "D", "E", "F", "G", "H", "I")) {
            assertEquals(Availability.INCOMPLETE,
                    registry.find(incomplete).orElseThrow().availability(), incomplete);
        }
        assertEquals("UNAVAILABLE", registry.find("B").orElseThrow().recordedStatus());
        assertEquals("SOMETHING_ELSE", registry.find("D").orElseThrow().recordedStatus());
        for (String withoutStatus : List.of("G", "H", "I")) {
            assertEquals(List.of("source_material_availability.status"),
                    registry.find(withoutStatus).orElseThrow().missingFields(), withoutStatus);
        }
        assertEquals(List.of("title", "source_version", "publication_year", "url or doi",
                "source_material_availability.status"), registry.find("E").orElseThrow().missingFields());
    }

    @Test
    void unusableRegistryFailsClearly() {
        assertThrows(IllegalStateException.class, () -> load("{}"));
        assertThrows(IllegalStateException.class, () -> load("{\"sources\": [{\"title\": \"no id\"}]}"));
        assertThrows(IllegalStateException.class,
                () -> load("{\"sources\": [{\"source_id\": \"A\"}, {\"source_id\": \"A\"}]}"));
        assertThrows(IllegalStateException.class, () -> SourceRegistry.load(
                JsonMapper.builder().build(), directory.resolve("missing.json")));
    }

    private SourceRegistry load(String json) throws IOException {
        Path file = directory.resolve("sources.json");
        Files.writeString(file, json);
        return SourceRegistry.load(JsonMapper.builder().build(), file);
    }
}
