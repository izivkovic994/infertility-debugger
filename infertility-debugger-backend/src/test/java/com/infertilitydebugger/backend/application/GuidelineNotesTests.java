package com.infertilitydebugger.backend.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest
class GuidelineNotesTests {
    @Autowired
    private GuidelineNotes started;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private VocabularyRegistry vocabulary;
    @Autowired
    private SourceRegistry sources;

    @Test
    void theFourApprovedNotesNameTheirSources() {
        assertEquals(List.of("G1 [SRC-002, SRC-001, SRC-006, SRC-003]", "G2 [SRC-003, SRC-010]",
                "G3 [SRC-003, SRC-002]", "G4 [SRC-002, SRC-003]"),
                started.notes().stream().map(note -> note.id() + " " + note.sourceReferences()).toList());
    }

    @Test
    void aReferenceThatDoesNotFitStopsTheStart() throws IOException {
        assertRejected("\"id\": \"G2\"", "\"id\": \"G1\"", "G1 has more than one entry");
        assertRejected("\"edgeId\": \"E032\"", "\"edgeId\": \"E001\"", "G4 names no investigation relationship");
        assertRejected("\"relevantThrough\": \"E063\"", "\"relevantThrough\": \"E999\"",
                "G4 names an unknown relationship");
        assertRejected("symptom.hirsutism", "symptom.none", "G2 names an unknown input");
        assertRejected("[\"IRREGULAR\"]", "[\"ODD\"]", "G3 names an unknown classification");
        assertRejected("\"SRC-010\"", "\"SRC-999\"", "G2 names an unregistered source");
        assertRejected("\"whileSuggested\": true", "\"always\": true", "do not match their schema");
    }

    private void assertRejected(String from, String to, String message) throws IOException {
        String notes = text("guideline-notes-v1.json");
        assertTrue(notes.contains(from), from);
        var error = assertThrows(IllegalStateException.class, () -> GuidelineNotes.load(mapper,
                notes.replace(from, to), text("guideline-notes-v1.schema.json"), graph, mapping, vocabulary, sources));
        assertTrue(error.getMessage().contains(message), error.getMessage());
    }

    private static String text(String name) throws IOException {
        return new ClassPathResource("explanations/" + name).getContentAsString(StandardCharsets.UTF_8);
    }
}
