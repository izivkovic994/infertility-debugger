package com.infertilitydebugger.backend.graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;

/** Validates graph JSON against the local approved schema and graph-reference contract. */
public final class GraphValidator {

    private static final String EXPECTED_VERSION = "3.0.0";
    private static final String EXPECTED_SCHEMA_VERSION = "2.0.0";
    private static final String EXPECTED_DIALECT = "https://json-schema.org/draft/2020-12/schema";
    private static final int EXPECTED_NODES = 54;
    private static final int EXPECTED_EDGES = 59;
    private static final int EXPECTED_GROUPS = 2;
    private static final int EXPECTED_EVIDENCE = 88;

    private final ObjectMapper mapper;
    private final Path schemaPath;
    private final Path registryPath;

    public GraphValidator(ObjectMapper mapper, Path schemaPath, Path registryPath) {
        this.mapper = mapper;
        this.schemaPath = schemaPath;
        this.registryPath = registryPath;
    }

    public void validate(String graphJson, Path graphPath) {
        JsonNode graph;
        try {
            graph = mapper.readTree(graphJson);
            if (graph == null) {
                throw failure(GraphValidationException.Category.INVALID_JSON, graphPath,
                        List.of("graph JSON is empty"));
            }
        } catch (JacksonException exception) {
            throw failure(GraphValidationException.Category.INVALID_JSON, graphPath,
                    List.of("malformed JSON at configured graph location '" + graphPath + "': "
                            + exception.getMessage()));
        }

        Schema schema;
        try {
            JsonNode schemaDocument = mapper.readTree(Files.readString(schemaPath));
            if (!EXPECTED_DIALECT.equals(schemaDocument.path("$schema").asString())) {
                throw new IllegalArgumentException("schema must declare Draft 2020-12 dialect "
                        + EXPECTED_DIALECT);
            }
            SchemaRegistry schemaRegistry = SchemaRegistry.withDefaultDialect(
                    SpecificationVersion.DRAFT_2020_12);
            schema = schemaRegistry.getSchema(schemaDocument);
            schema.initializeValidators();
        } catch (IOException | RuntimeException exception) {
            throw failure(GraphValidationException.Category.SCHEMA, graphPath,
                    List.of("could not parse graph or local schema at '" + schemaPath + "': "
                            + exception.getMessage()));
        }

        List<com.networknt.schema.Error> schemaErrors;
        try {
            schemaErrors = schema.validate(graphJson, InputFormat.JSON, context -> context
                    .executionConfig(config -> config.formatAssertionsEnabled(true)));
        } catch (RuntimeException exception) {
            throw failure(GraphValidationException.Category.SCHEMA, graphPath,
                    List.of("schema evaluation failed using '" + schemaPath + "': " + exception.getMessage()));
        }
        if (!schemaErrors.isEmpty()) {
            throw failure(GraphValidationException.Category.SCHEMA, graphPath,
                    schemaErrors.stream().map(Object::toString).toList());
        }

        validateStructure(graph, graphPath);
        validateRegistry(graph, graphPath);
    }

    private void validateStructure(JsonNode graph, Path graphPath) {
        List<String> errors = new ArrayList<>();
        JsonNode nodes = graph.path("nodes");
        JsonNode edges = graph.path("edges");
        JsonNode groups = graph.path("logical_groups");
        Set<String> nodeIds = uniqueIds(nodes, "nodes", errors);
        Set<String> edgeIds = uniqueIds(edges, "edges", errors);
        Set<String> groupIds = uniqueIds(groups, "logical_groups", errors);

        for (int index = 0; index < edges.size(); index++) {
            JsonNode edge = edges.get(index);
            checkReference(edge.path("source").asString(), nodeIds,
                    "edges[" + index + "].source", errors);
            checkReference(edge.path("target").asString(), nodeIds,
                    "edges[" + index + "].target", errors);
        }
        int evidenceCount = countEvidence(edges) + countEvidence(groups);
        for (int index = 0; index < groups.size(); index++) {
            JsonNode group = groups.get(index);
            checkReference(group.path("target_node").asString(), nodeIds,
                    "logical_groups[" + index + "].target_node", errors);
            ArrayNode members = (ArrayNode) group.path("members");
            for (int memberIndex = 0; memberIndex < members.size(); memberIndex++) {
                JsonNode member = members.get(memberIndex);
                String type = member.path("ref_type").asString();
                Set<String> targetIds = switch (type) {
                    case "edge" -> edgeIds;
                    case "logical_group" -> groupIds;
                    default -> Set.of();
                };
                checkReference(member.path("ref_id").asString(), targetIds,
                        "logical_groups[" + index + "].members[" + memberIndex + "] (ref_type="
                                + type + ")", errors);
            }
            if (group.path("required_count").asInt(0) > members.size()) {
                errors.add("logical_groups[" + index + "].required_count is higher than its number of members");
            }
        }
        checkGroupCycles(groups, errors);

        JsonNode metadata = graph.path("metadata");
        if (!EXPECTED_VERSION.equals(metadata.path("version").asString())
                || !EXPECTED_SCHEMA_VERSION.equals(metadata.path("schema_version").asString())
                || nodes.size() != EXPECTED_NODES || edges.size() != EXPECTED_EDGES
                || groups.size() != EXPECTED_GROUPS || evidenceCount != EXPECTED_EVIDENCE) {
            errors.add("approved snapshot mismatch: expected versions " + EXPECTED_VERSION + "/"
                    + EXPECTED_SCHEMA_VERSION + " and counts " + EXPECTED_NODES + " nodes, " + EXPECTED_EDGES
                    + " edges, " + EXPECTED_GROUPS + " logical groups, " + EXPECTED_EVIDENCE
                    + " evidence records; got versions "
                    + metadata.path("version").asString() + "/" + metadata.path("schema_version").asString()
                    + " and counts " + nodes.size() + "/" + edges.size() + "/" + groups.size()
                    + "/" + evidenceCount);
        }
        JsonNode expectedE052 = findById(edges, "E052");
        JsonNode expectedE053 = findById(edges, "E053");
        if (!hasPresentCondition(expectedE052, "dysmenorrhea")
                || !hasPresentCondition(expectedE053, "deep_dyspareunia")) {
            errors.add("approved conditions for E052 and E053 do not match the snapshot");
        }
        JsonNode approvedGroup = findById(groups, "LG001");
        if (!"OR".equals(approvedGroup.path("operator").asString())
                || approvedGroup.path("members").size() != 2
                || !"E014".equals(approvedGroup.path("members").get(0).path("ref_id").asString())
                || !"E015".equals(approvedGroup.path("members").get(1).path("ref_id").asString())) {
            errors.add("approved logical group LG001 does not retain OR membership E014/E015");
        }
        JsonNode countedGroup = findById(groups, "LG006");
        if (!"AT_LEAST".equals(countedGroup.path("operator").asString())
                || countedGroup.path("required_count").asInt(0) != 2
                || !List.of("LG001", "E016", "E017").equals(memberIds(countedGroup))) {
            errors.add("approved logical group LG006 does not retain two of LG001/E016/E017");
        }
        JsonNode approvedE001 = findById(edges, "E001");
        JsonNode conditions = approvedE001.path("conditions");
        if (conditions.size() != 1
                || !"menstrual_classification".equals(conditions.get(0).path("field").asString())
                || !"one_of".equals(conditions.get(0).path("operator").asString())) {
            errors.add("approved E001 categorical condition is missing");
        }
        if (!errors.isEmpty()) {
            throw failure(GraphValidationException.Category.STRUCTURAL, graphPath, errors);
        }
    }

    private void validateRegistry(JsonNode graph, Path graphPath) {
        JsonNode registry;
        try {
            registry = mapper.readTree(Files.readString(registryPath));
        } catch (IOException | RuntimeException exception) {
            throw failure(GraphValidationException.Category.REGISTRY, graphPath,
                    List.of("could not parse source registry '" + registryPath + "': "
                            + exception.getMessage()));
        }
        JsonNode sources = registry.path("sources");
        if (!registry.isObject() || !sources.isArray()) {
            throw failure(GraphValidationException.Category.REGISTRY, graphPath,
                    List.of("source registry '" + registryPath + "' must contain a sources array"));
        }

        Set<String> sourceIds = new HashSet<>();
        List<String> errors = new ArrayList<>();
        for (int index = 0; index < sources.size(); index++) {
            if (!sources.get(index).isObject()) {
                errors.add("sources[" + index + "] must be an object");
                continue;
            }
            String sourceId = sources.get(index).path("source_id").asString("");
            if (sourceId.isBlank()) {
                errors.add("sources[" + index + "].source_id is missing or blank");
            } else if (!sourceIds.add(sourceId)) {
                errors.add("duplicate source registry identifier '" + sourceId + "'");
            }
        }
        for (JsonNode edge : graph.path("edges")) {
            checkEvidenceSources(edge.path("evidence"), "edge " + edge.path("id").asString(),
                    sourceIds, errors);
            checkEvidenceIdentityDuplicates(edge.path("evidence"), "edge "
                    + edge.path("id").asString(), errors);
        }
        for (JsonNode group : graph.path("logical_groups")) {
            checkEvidenceSources(group.path("evidence"), "logical group " + group.path("id").asString(),
                    sourceIds, errors);
        }
        if (!errors.isEmpty()) {
            throw failure(GraphValidationException.Category.REGISTRY, graphPath,
                    errors.stream().map(error -> "registry '" + registryPath + "': " + error).toList());
        }
    }

    /** A group that contains itself, directly or through other groups, could never be evaluated. */
    private void checkGroupCycles(JsonNode groups, List<String> errors) {
        for (JsonNode group : groups) {
            String id = group.path("id").asString();
            Set<String> reached = new HashSet<>();
            List<String> open = new ArrayList<>(memberGroups(group));
            while (!open.isEmpty()) {
                String next = open.removeLast();
                if (reached.add(next)) open.addAll(memberGroups(findById(groups, next)));
            }
            if (reached.contains(id)) errors.add("logical group '" + id + "' contains itself");
        }
    }

    private static List<String> memberGroups(JsonNode group) {
        return group.path("members").valueStream()
                .filter(member -> "logical_group".equals(member.path("ref_type").asString()))
                .map(member -> member.path("ref_id").asString()).toList();
    }

    private static List<String> memberIds(JsonNode group) {
        return group.path("members").valueStream().map(member -> member.path("ref_id").asString()).toList();
    }

    private Set<String> uniqueIds(JsonNode collection, String label, List<String> errors) {
        Set<String> ids = new HashSet<>();
        for (int index = 0; index < collection.size(); index++) {
            String id = collection.get(index).path("id").asString();
            if (!ids.add(id)) {
                errors.add("duplicate " + label + " identifier '" + id + "' at index " + index);
            }
        }
        return ids;
    }

    private void checkReference(String id, Set<String> targetIds, String location, List<String> errors) {
        if (!targetIds.contains(id)) {
            errors.add(location + " references unknown identifier '" + id + "'");
        }
    }

    private int countEvidence(JsonNode collection) {
        int count = 0;
        for (JsonNode item : collection) {
            count += item.path("evidence").size();
        }
        return count;
    }

    private JsonNode findById(JsonNode collection, String id) {
        for (JsonNode item : collection) {
            if (id.equals(item.path("id").asString())) {
                return item;
            }
        }
        return mapper.createObjectNode();
    }

    private boolean hasPresentCondition(JsonNode edge, String field) {
        JsonNode conditions = edge.path("conditions");
        return conditions.size() == 1 && field.equals(conditions.get(0).path("field").asString())
                && "present".equals(conditions.get(0).path("operator").asString());
    }

    private void checkEvidenceSources(JsonNode evidence, String owner, Set<String> sourceIds,
            List<String> errors) {
        for (JsonNode item : evidence) {
            String sourceId = item.path("source_id").asString();
            if (!sourceIds.contains(sourceId)) {
                errors.add(owner + " has unresolved evidence source_id '" + sourceId + "'");
            }
        }
    }

    private void checkEvidenceIdentityDuplicates(JsonNode evidence, String owner, List<String> errors) {
        Set<String> identities = new HashSet<>();
        for (JsonNode item : evidence) {
            String tuple = item.path("source_id").asString() + "\u0000"
                    + item.path("document").asString() + "\u0000"
                    + item.path("year").asString() + "\u0000"
                    + item.path("source_version").asString() + "\u0000"
                    + item.path("locator").asString();
            if (!identities.add(tuple)) {
                errors.add(owner + " has duplicate evidence identity tuple");
            }
        }
    }

    private GraphValidationException failure(GraphValidationException.Category category,
            Path graphPath, List<String> errors) {
        return new GraphValidationException(category, graphPath, errors);
    }
}
