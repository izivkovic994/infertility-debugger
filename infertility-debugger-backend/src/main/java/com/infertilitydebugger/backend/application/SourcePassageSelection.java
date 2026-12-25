package com.infertilitydebugger.backend.application;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import org.springframework.core.io.Resource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph.EvidenceReference;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphEdge;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * The approved graph evidence shown on candidate cards (Explainability Section 3.6). The resource only refers to
 * graph evidence. It must fit the derived supporting relationships exactly, or the application does not start.
 */
public final class SourcePassageSelection {
    private final Map<String, List<Integer>> evidenceIndexes;

    private SourcePassageSelection(Map<String, List<Integer>> evidenceIndexes) {
        this.evidenceIndexes = Map.copyOf(evidenceIndexes);
    }

    /** Zero-based positions in the evidence of the relationship, ascending; empty for any other relationship. */
    public List<Integer> evidenceIndexes(String edgeId) {
        return evidenceIndexes.getOrDefault(edgeId, List.of());
    }

    static SourcePassageSelection load(ObjectMapper mapper, Resource selection, Resource schema,
            List<GraphEdge> supportingRelationships) {
        try {
            return load(mapper, selection.getContentAsString(StandardCharsets.UTF_8),
                    schema.getContentAsString(StandardCharsets.UTF_8), supportingRelationships);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read the source passage selection", exception);
        }
    }

    /** @throws IllegalStateException naming every relationship that does not fit */
    static SourcePassageSelection load(ObjectMapper mapper, String selectionJson, String schemaJson,
            List<GraphEdge> supportingRelationships) {
        var schemaErrors = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                .getSchema(mapper.readTree(schemaJson)).validate(selectionJson, InputFormat.JSON);
        if (!schemaErrors.isEmpty()) {
            throw new IllegalStateException("Source passage selection does not match its schema: " + schemaErrors);
        }
        List<String> errors = new ArrayList<>();
        Map<String, JsonNode> entries = new LinkedHashMap<>();
        for (JsonNode entry : mapper.readTree(selectionJson).get("relationships")) {
            String edgeId = entry.get("edgeId").asString();
            if (entries.put(edgeId, entry.get("evidence")) != null) errors.add(edgeId + " has more than one entry");
            if (supportingRelationships.stream().noneMatch(edge -> edge.id().equals(edgeId))) {
                errors.add(edgeId + " is not a supporting relationship");
            }
        }
        Map<String, List<Integer>> indexes = new LinkedHashMap<>();
        for (GraphEdge edge : supportingRelationships) {
            if (ShortDescription.of(edge).isEmpty()) errors.add(edge.id() + " has a malformed description");
            JsonNode references = entries.get(edge.id());
            if (references == null) {
                errors.add(edge.id() + " has no entry");
                continue;
            }
            List<Integer> selected = new ArrayList<>();
            for (JsonNode reference : references) {
                List<Integer> matches = IntStream.range(0, edge.evidence().size())
                        .filter(index -> matches(edge.evidence().get(index), reference)).boxed().toList();
                if (matches.size() != 1) {
                    errors.add(edge.id() + " has an entry that matches " + matches.size() + " evidence records");
                } else if (isIncomplete(edge.evidence().get(matches.getFirst()))) {
                    errors.add(edge.id() + " has a selected record with an empty passage or citation");
                } else {
                    selected.add(matches.getFirst());
                }
            }
            indexes.put(edge.id(), selected.stream().sorted().toList());
        }
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Invalid source passage selection: " + String.join("; ", errors));
        }
        return new SourcePassageSelection(indexes);
    }

    private static boolean matches(EvidenceReference evidence, JsonNode reference) {
        return reference.get("sourceId").asString().equals(evidence.sourceId())
                && reference.get("locator").asString().equals(evidence.locator());
    }

    private static boolean isIncomplete(EvidenceReference evidence) {
        return isBlank(evidence.passageSummary()) || isBlank(evidence.document()) || isBlank(evidence.locator());
    }

    private static boolean isBlank(String text) {
        return text == null || text.isBlank();
    }
}
