package com.infertilitydebugger.backend.application;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.core.io.Resource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * When each approved note about differing guidelines is shown (amendment of 2026-12-26, Section 6.3). The
 * resource holds conditions and source references only. A note changes no result.
 */
public record GuidelineNotes(List<Note> notes) {
    public GuidelineNotes {
        notes = List.copyOf(notes);
    }

    /**
     * All given conditions must hold for the same partner.
     *
     * @param edgeId the investigation relationship the note is about. It must apply to the partner.
     * @param recorded a recorded classification, or {@code null}
     * @param withoutRecordOf inputs that must have no record
     * @param whileSuggested whether the investigation must be suggested for this relationship
     * @param relevantThrough the relationship that must have made it relevant, or {@code null}
     */
    public record Note(String id, String edgeId, Recorded recorded, List<String> withoutRecordOf,
            boolean whileSuggested, String relevantThrough, List<String> sourceReferences) {
        public Note {
            withoutRecordOf = List.copyOf(withoutRecordOf);
            sourceReferences = List.copyOf(sourceReferences);
        }
    }

    public record Recorded(String inputKey, String valuePath, Set<String> anyOf) {
        public Recorded {
            anyOf = Set.copyOf(anyOf);
        }
    }

    static GuidelineNotes load(ObjectMapper mapper, Resource notes, Resource schema, KnowledgeGraph graph,
            MappingRegistry mapping, VocabularyRegistry vocabulary, SourceRegistry sources) {
        try {
            return load(mapper, notes.getContentAsString(StandardCharsets.UTF_8),
                    schema.getContentAsString(StandardCharsets.UTF_8), graph, mapping, vocabulary, sources);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the guideline notes", exception);
        }
    }

    /** @throws IllegalStateException naming every reference that does not fit the other artifacts */
    static GuidelineNotes load(ObjectMapper mapper, String notesJson, String schemaJson, KnowledgeGraph graph,
            MappingRegistry mapping, VocabularyRegistry vocabulary, SourceRegistry sources) {
        var schemaErrors = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema(mapper.readTree(schemaJson)).validate(notesJson, InputFormat.JSON);
        if (!schemaErrors.isEmpty()) {
            throw new IllegalStateException("Guideline notes do not match their schema: " + schemaErrors);
        }
        List<String> errors = new ArrayList<>();
        List<Note> notes = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (JsonNode entry : mapper.readTree(notesJson).get("notes")) {
            Note note = note(entry);
            notes.add(note);
            if (!ids.add(note.id())) errors.add(note.id() + " has more than one entry");
            if (graph.edges().stream().noneMatch(edge -> edge.id().equals(note.edgeId())
                    && edge.type() == KnowledgeGraph.RelationshipType.ASSESSES)) {
                errors.add(note.id() + " names no investigation relationship");
            }
            if (note.relevantThrough() != null
                    && graph.edges().stream().noneMatch(edge -> edge.id().equals(note.relevantThrough()))) {
                errors.add(note.id() + " names an unknown relationship");
            }
            if (note.withoutRecordOf().stream().anyMatch(key ->
                    mapping.lookupGraphNodes(key).status() == MappingStatus.OUT_OF_CONTRACT)) {
                errors.add(note.id() + " names an unknown input");
            }
            if (note.recorded() != null) {
                var definition = vocabulary.definition(note.recorded().inputKey(), note.recorded().valuePath());
                if (definition == null || !definition.recognizedValues().containsAll(note.recorded().anyOf())) {
                    errors.add(note.id() + " names an unknown classification");
                }
            }
            if (note.sourceReferences().stream().anyMatch(source -> sources.find(source).isEmpty())) {
                errors.add(note.id() + " names an unregistered source");
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Invalid guideline notes: " + String.join("; ", errors));
        }
        return new GuidelineNotes(notes);
    }

    private static Note note(JsonNode entry) {
        JsonNode recorded = entry.get("recorded");
        return new Note(entry.get("id").asString(), entry.get("edgeId").asString(),
                recorded == null ? null : new Recorded(recorded.get("inputKey").asString(),
                        recorded.get("valuePath").asString(), Set.copyOf(texts(recorded.get("anyOf")))),
                texts(entry.path("withoutRecordOf")), entry.has("whileSuggested"),
                entry.has("relevantThrough") ? entry.get("relevantThrough").asString() : null,
                texts(entry.get("sourceReferences")));
    }

    private static List<String> texts(JsonNode values) {
        return values.valueStream().map(JsonNode::asString).toList();
    }
}
