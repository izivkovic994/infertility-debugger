package com.infertilitydebugger.backend.mapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import org.springframework.core.io.Resource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.Condition;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphEdge;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Loads and validates the local, owner-approved mapping catalog. */
public final class MappingCatalogLoader {

    private static final Set<String> SUPPORTED_VERSIONS = Set.of("1.0.0", "4.0.0");
    private static final int EXPECTED_V1_NODE_ENTRIES = 32;
    private static final int EXPECTED_V2_NODE_ENTRIES = 36;
    private static final int EXPECTED_V1_MAPPED_NODE_ENTRIES = 22;
    private static final int EXPECTED_V2_MAPPED_NODE_ENTRIES = 29;
    private static final int EXPECTED_V1_CONDITION_FIELD_ENTRIES = 2;
    private static final int EXPECTED_V2_CONDITION_FIELD_ENTRIES = 25;

    private final ObjectMapper mapper;

    public MappingCatalogLoader(ObjectMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    public MappingCatalog load(Resource catalogResource, Resource schemaResource, KnowledgeGraph graph) {
        String catalogJson = readResource(catalogResource, "mapping catalog");
        String schemaJson = readResource(schemaResource, "mapping catalog schema");
        return load(catalogJson, schemaJson, graph);
    }

    /** Visible for fixture-based validation tests. */
    MappingCatalog load(String catalogJson, String schemaJson, KnowledgeGraph graph) {
        Objects.requireNonNull(graph, "graph");
        JsonNode catalogDocument = parse(catalogJson, "mapping catalog");
        JsonNode schemaDocument = parse(schemaJson, "mapping catalog schema");
        validateSchema(catalogJson, schemaDocument);
        MappingCatalog catalog = toCatalog(catalogDocument);
        validateCatalog(catalog, graph);
        return catalog;
    }

    private String readResource(Resource resource, String label) {
        try (var input = resource.getInputStream()) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException exception) {
            throw new MappingCatalogException(MappingCatalogException.Category.RESOURCE,
                    "Could not read local " + label + " resource '" + resource.getDescription() + "'",
                    exception);
        }
    }

    private JsonNode parse(String json, String label) {
        try {
            JsonNode document = mapper.readTree(json);
            if (document == null) {
                throw new MappingCatalogException(MappingCatalogException.Category.INVALID_JSON,
                        label + " is empty");
            }
            return document;
        } catch (JacksonException exception) {
            throw new MappingCatalogException(MappingCatalogException.Category.INVALID_JSON,
                    "Malformed " + label + " JSON: " + exception.getMessage(), exception);
        }
    }

    private void validateSchema(String catalogJson, JsonNode schemaDocument) {
        try {
            Schema schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema(schemaDocument);
            schema.initializeValidators();
            List<com.networknt.schema.Error> errors = schema.validate(catalogJson, InputFormat.JSON);
            if (!errors.isEmpty()) {
                throw new MappingCatalogException(MappingCatalogException.Category.SCHEMA,
                        "Mapping catalog schema validation failed: " + errors);
            }
        } catch (MappingCatalogException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw new MappingCatalogException(MappingCatalogException.Category.SCHEMA,
                    "Could not validate mapping catalog against its local Draft 2020-12 schema",
                    exception);
        }
    }

    private MappingCatalog toCatalog(JsonNode document) {
        List<GraphNodeMapping> graphMappings = new ArrayList<>();
        for (JsonNode entry : document.path("graphNodeMappings")) {
            List<String> targets = strings(entry.path("graphNodeTargets"));
            graphMappings.add(new GraphNodeMapping(
                    entry.path("inputKey").asString(),
                    entry.path("meaning").asString(),
                    MappingStatus.valueOf(entry.path("status").asString()),
                    targets,
                    targetConditions(entry.path("targetConditions")),
                    entry.path("subjectScope").asString(),
                    strings(entry.path("restrictions"))));
        }

        List<ConditionFieldMapping> conditionMappings = new ArrayList<>();
        for (JsonNode entry : document.path("conditionFieldMappings")) {
            conditionMappings.add(new ConditionFieldMapping(
                    entry.path("inputKey").asString(),
                    entry.path("meaning").asString(),
                    entry.path("edgeId").asString(),
                    entry.path("conditionField").asString(),
                    entry.has("operator") ? entry.path("operator").asString() : null,
                    entry.has("valuePath") ? entry.path("valuePath").asString() : null,
                    entry.has("restrictions") ? strings(entry.path("restrictions")) : List.of()));
        }
        return new MappingCatalog(document.path("catalogVersion").asString(),
                document.path("description").asString(), graphMappings, conditionMappings);
    }

    private List<GraphNodeMapping.TargetCondition> targetConditions(JsonNode array) {
        List<GraphNodeMapping.TargetCondition> conditions = new ArrayList<>();
        for (JsonNode item : array) {
            conditions.add(new GraphNodeMapping.TargetCondition(item.path("graphNodeTarget").asString(),
                    item.path("valuePath").asString(), strings(item.path("oneOf"))));
        }
        return conditions;
    }

    private List<String> strings(JsonNode array) {
        List<String> values = new ArrayList<>();
        for (JsonNode item : array) {
            values.add(item.asString());
        }
        return values;
    }

    private void validateCatalog(MappingCatalog catalog, KnowledgeGraph graph) {
        if (!SUPPORTED_VERSIONS.contains(catalog.catalogVersion())) {
            throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                    "Unsupported mapping catalog version '" + catalog.catalogVersion()
                            + "'; supported catalog versions are 1.0.0 and 4.0.0");
        }
        boolean versionOne = "1.0.0".equals(catalog.catalogVersion());
        int expectedNodes = versionOne ? EXPECTED_V1_NODE_ENTRIES : EXPECTED_V2_NODE_ENTRIES;
        int expectedMapped = versionOne ? EXPECTED_V1_MAPPED_NODE_ENTRIES : EXPECTED_V2_MAPPED_NODE_ENTRIES;
        int expectedUnmapped = expectedNodes - expectedMapped;
        int expectedConditions = versionOne
                ? EXPECTED_V1_CONDITION_FIELD_ENTRIES : EXPECTED_V2_CONDITION_FIELD_ENTRIES;
        if (catalog.graphNodeMappings().size() != expectedNodes
                || catalog.conditionFieldMappings().size() != expectedConditions) {
            throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                    "Unexpected mapping catalog entry counts: expected " + expectedMapped + " mapped plus "
                            + expectedUnmapped + " unmapped graph-node entries and " + expectedConditions + " condition-field entries; got "
                            + catalog.graphNodeMappings().size() + " graph-node entries and "
                            + catalog.conditionFieldMappings().size() + " condition-field entries");
        }

        Set<String> graphNodeIds = new HashSet<>();
        graph.nodes().forEach(node -> graphNodeIds.add(node.id()));
        Set<String> graphEdgeIds = new HashSet<>();
        graph.edges().forEach(edge -> graphEdgeIds.add(edge.id()));
        Set<String> nodeInputKeys = new HashSet<>();
        int mappedCount = 0;
        int unmappedCount = 0;
        for (GraphNodeMapping mapping : catalog.graphNodeMappings()) {
            if (!nodeInputKeys.add(mapping.inputKey())) {
                throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                        "Duplicate graph-node input key '" + mapping.inputKey() + "'");
            }
            if (mapping.status() == MappingStatus.MAPPED) {
                mappedCount++;
                if (mapping.graphNodeTargets().isEmpty()) {
                    throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                            "MAPPED input '" + mapping.inputKey() + "' has no graph-node target");
                }
            } else if (mapping.status() == MappingStatus.UNMAPPED) {
                unmappedCount++;
                if (!mapping.graphNodeTargets().isEmpty()) {
                    throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                            "UNMAPPED input '" + mapping.inputKey() + "' has graph-node targets");
                }
            } else {
                throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                        "OUT_OF_CONTRACT is a lookup result and cannot be a catalog entry: '"
                                + mapping.inputKey() + "'");
            }
            for (GraphNodeMapping.TargetCondition condition : mapping.targetConditions()) {
                if (!mapping.graphNodeTargets().contains(condition.graphNodeTarget())) {
                    throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                            "Input '" + mapping.inputKey() + "' has a condition for '"
                                    + condition.graphNodeTarget() + "', which is not one of its targets");
                }
            }
            for (String target : mapping.graphNodeTargets()) {
                if (!graphNodeIds.contains(target)) {
                    throw new MappingCatalogException(MappingCatalogException.Category.GRAPH_REFERENCE,
                            "Input '" + mapping.inputKey() + "' references unknown graph node '" + target + "'");
                }
            }
        }
        if (mappedCount != expectedMapped || unmappedCount != expectedUnmapped) {
            throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                    "Unexpected mapping statuses: expected " + expectedMapped + " MAPPED and "
                            + expectedUnmapped + " UNMAPPED; got "
                            + mappedCount + " MAPPED and " + unmappedCount + " UNMAPPED");
        }

        Set<String> conditionMappingKeys = new HashSet<>();
        var graphMappingByInputKey = catalog.graphNodeMappings().stream()
                .collect(java.util.stream.Collectors.toMap(GraphNodeMapping::inputKey, mapping -> mapping));
        for (ConditionFieldMapping mapping : catalog.conditionFieldMappings()) {
            String mappingKey = mapping.edgeId() + "\u0000" + mapping.conditionField();
            if (!conditionMappingKeys.add(mappingKey)) {
                throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                        "Duplicate condition-field mapping pair '" + mapping.edgeId() + "/"
                                + mapping.conditionField() + "'");
            }
            if (!graphEdgeIds.contains(mapping.edgeId())) {
                throw new MappingCatalogException(MappingCatalogException.Category.GRAPH_REFERENCE,
                        "Condition mapping for input '" + mapping.inputKey() + "' references unknown edge '"
                                + mapping.edgeId() + "'");
            }
            GraphNodeMapping inputNodeMapping = graphMappingByInputKey.get(mapping.inputKey());
            if (inputNodeMapping == null || inputNodeMapping.status() != MappingStatus.MAPPED) {
                throw new MappingCatalogException(MappingCatalogException.Category.STRUCTURE,
                        "Condition mapping input '" + mapping.inputKey()
                                + "' must have a MAPPED graph-node entry");
            }
            GraphEdge edge = graph.edges().stream().filter(candidate -> candidate.id().equals(mapping.edgeId()))
                    .findFirst().orElseThrow();
            boolean matchingCondition = edge.conditions() != null && edge.conditions().stream()
                    .filter(java.util.Objects::nonNull)
                    .anyMatch(condition -> sameCondition(condition, mapping));
            if (!matchingCondition) {
                throw new MappingCatalogException(MappingCatalogException.Category.GRAPH_REFERENCE,
                        "Condition mapping for input '" + mapping.inputKey() + "' does not match edge '"
                                + mapping.edgeId() + "' field/operator '" + mapping.conditionField()
                                + "/" + mapping.operator() + "'");
            }
        }
    }

    private boolean sameCondition(Condition condition, ConditionFieldMapping mapping) {
        if (!mapping.conditionField().equals(condition.field())) return false;
        if (mapping.operator() != null) {
            return mapping.operator().equals(condition.operator().jsonValue());
        }
        // V2 mappings omit the graph-owned operator. Only categorical conditions select a value.
        return switch (condition.operator()) {
            case ONE_OF -> mapping.valuePath() != null;
            default -> mapping.valuePath() == null;
        };
    }
}
