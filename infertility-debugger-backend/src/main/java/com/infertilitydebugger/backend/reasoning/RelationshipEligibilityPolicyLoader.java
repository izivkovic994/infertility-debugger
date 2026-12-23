package com.infertilitydebugger.backend.reasoning;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Loads and checks the approved policy against its schema and graph snapshot. */
public final class RelationshipEligibilityPolicyLoader {
    private final ObjectMapper mapper;

    public RelationshipEligibilityPolicyLoader(ObjectMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper);
    }

    public RelationshipEligibilityPolicy load(Path policyPath, Path schemaPath, KnowledgeGraph graph) {
        try {
            String policyJson = Files.readString(policyPath);
            String schemaJson = Files.readString(schemaPath);
            JsonNode schemaNode = mapper.readTree(schemaJson);
            if (!"https://json-schema.org/draft/2020-12/schema".equals(schemaNode.path("$schema").asString())) {
                throw new IllegalArgumentException("policy schema must declare Draft 2020-12");
            }
            var schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema(schemaNode);
            schema.initializeValidators();
            var errors = schema.validate(policyJson, InputFormat.JSON,
                    context -> context.executionConfig(config -> config.formatAssertionsEnabled(true)));
            if (!errors.isEmpty()) throw new IllegalArgumentException("policy schema errors: " + errors);
            JsonNode document = mapper.readTree(policyJson);
            if (!"Approved".equals(document.path("status").asString())
                    || !"1.0.0".equals(document.path("policyVersion").asString())) {
                throw new IllegalArgumentException("only approved policy version 1.0.0 is supported");
            }
            if (!"2.0.0".equals(document.path("graphVersion").asString())
                    || !"2.0.0".equals(document.path("graphSchemaVersion").asString())
                    || !"2.0.0".equals(graph.metadata().version())
                    || !"2.0.0".equals(graph.metadata().schemaVersion())) {
                throw new IllegalArgumentException("policy and graph versions must be 2.0.0");
            }
            return parseEdges(document.path("edges"), graph);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read relationship eligibility policy", exception);
        }
    }

    private RelationshipEligibilityPolicy parseEdges(JsonNode entries, KnowledgeGraph graph) {
        var graphEdges = graph.edges().stream().collect(java.util.stream.Collectors.toMap(
                KnowledgeGraph.GraphEdge::id, edge -> edge));
        Set<String> seen = new HashSet<>();
        List<RelationshipEligibilityPolicy.EdgePolicy> result = new ArrayList<>();
        for (JsonNode entry : entries) {
            String id = entry.path("edgeId").asString();
            var graphEdge = graphEdges.get(id);
            if (!seen.add(id) || graphEdge == null
                    || !graphEdge.source().equals(entry.path("sourceNodeId").asString())
                    || !graphEdge.target().equals(entry.path("targetNodeId").asString())
                    || !graphEdge.type().jsonValue().equals(entry.path("relationshipType").asString())) {
                throw new IllegalArgumentException("policy edge does not uniquely match graph edge " + id);
            }
            List<String> combinations = new ArrayList<>();
            entry.path("eligibleAttributionCombinations").forEach(value -> combinations.add(value.asString()));
            String status = entry.has("coupleTargetStatus") ? entry.path("coupleTargetStatus").asString() : null;
            result.add(new RelationshipEligibilityPolicy.EdgePolicy(id, graphEdge.source(), graphEdge.target(),
                    entry.path("scope").path("evaluation").asString(),
                    EdgeEligibilityDisposition.valueOf(entry.path("eligibilityDisposition").asString()),
                    combinations, status));
        }
        if (seen.size() != graph.edges().size()) throw new IllegalArgumentException("policy must cover every graph edge");
        return new RelationshipEligibilityPolicy(result);
    }
}
