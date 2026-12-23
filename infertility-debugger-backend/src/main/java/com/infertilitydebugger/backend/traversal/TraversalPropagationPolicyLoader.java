package com.infertilitydebugger.backend.traversal;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.core.io.Resource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Loads and cross-validates the separate TASK-012 propagation policy. */
public final class TraversalPropagationPolicyLoader {
    private final ObjectMapper mapper;

    public TraversalPropagationPolicyLoader(ObjectMapper mapper) {
        this.mapper = mapper;
    }

    public TraversalPropagationPolicy load(Resource policyResource, Resource schemaResource,
            KnowledgeGraph graph, RelationshipEligibilityPolicy eligibility) {
        try (var policyInput = policyResource.getInputStream();
                var schemaInput = schemaResource.getInputStream()) {
            String policyJson = new String(policyInput.readAllBytes(), StandardCharsets.UTF_8);
            String schemaJson = new String(schemaInput.readAllBytes(), StandardCharsets.UTF_8);
            return load(policyJson, schemaJson, graph, eligibility);
        } catch (TraversalPolicyException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new TraversalPolicyException("Could not load traversal propagation policy resources",
                    exception);
        }
    }

    public TraversalPropagationPolicy load(String policyJson, String schemaJson,
            KnowledgeGraph graph, RelationshipEligibilityPolicy eligibility) {
        JsonNode document;
        try {
            document = mapper.readTree(policyJson);
            JsonNode schemaDocument = mapper.readTree(schemaJson);
            if (!"https://json-schema.org/draft/2020-12/schema".equals(
                    schemaDocument.path("$schema").asString())) {
                throw new TraversalPolicyException(
                        "Traversal policy schema must declare Draft 2020-12");
            }
            var schema = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12)
                    .getSchema(schemaDocument);
            schema.initializeValidators();
            var errors = schema.validate(policyJson, InputFormat.JSON,
                    context -> context.executionConfig(config -> config.formatAssertionsEnabled(true)));
            if (!errors.isEmpty()) {
                throw new TraversalPolicyException(
                        "Traversal policy schema validation failed: " + errors);
            }
        } catch (TraversalPolicyException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new TraversalPolicyException("Could not parse traversal propagation policy",
                    exception);
        }

        try {
            if (!"1.0.0".equals(document.path("policyVersion").asString())
                    || !"TASK-012".equals(document.path("authority").asString())
                    || !"UNRESOLVED".equals(document.path("defaultDisposition").asString())) {
                throw new TraversalPolicyException(
                        "Unsupported traversal propagation policy version or authority");
            }

            Set<String> ruleKeys = new HashSet<>();
            List<TraversalPropagationPolicy.Rule> rules = new ArrayList<>();
            for (JsonNode entry : document.path("rules")) {
                String upstreamId = entry.path("upstreamEdgeId").asString();
                String downstreamId = entry.path("downstreamEdgeId").asString();
                String key = upstreamId + "\u0000" + downstreamId;
                if (!ruleKeys.add(key)) {
                    throw new TraversalPolicyException(
                            "Duplicate traversal rule key " + upstreamId + "/" + downstreamId);
                }
                String derivedNode = entry.path("derivedNodeId").asString();
                KnowledgeGraph.GraphEdge upstream = findEdge(graph, upstreamId);
                KnowledgeGraph.GraphEdge downstream = findEdge(graph, downstreamId);
                if (upstream == null || downstream == null) {
                    throw new TraversalPolicyException(
                            "Traversal rule references nonexistent upstream/downstream edge");
                }
                if (!upstream.target().equals(derivedNode)) {
                    throw new TraversalPolicyException(
                            "Derived node does not equal upstream edge target");
                }
                if (!downstream.source().equals(derivedNode)) {
                    throw new TraversalPolicyException(
                            "Derived node does not equal downstream edge source");
                }
                if (upstream.targetDerivation() == null
                        || !upstream.targetDerivation().isObject()) {
                    throw new TraversalPolicyException(
                            "Upstream traversal rule edge lacks targetDerivation");
                }
                String declaredOutcome = upstream.targetDerivation()
                        .path("onEdgeOutcome").asString();
                String requiredOutcome = entry.path("requiredUpstreamOutcome").asString();
                if (!"SATISFIED".equals(requiredOutcome)
                        || !"SATISFIED".equals(declaredOutcome)) {
                    throw new TraversalPolicyException(
                            "Traversal rule outcome derivation is incompatible");
                }
                if (eligibility.forEdge(upstreamId) == null
                        || eligibility.forEdge(downstreamId) == null) {
                    throw new TraversalPolicyException(
                            "Traversal rule references edge without TASK-011 eligibility policy");
                }
                rules.add(new TraversalPropagationPolicy.Rule(
                        upstreamId, derivedNode, downstreamId,
                        TraversalPropagationPolicy.Disposition.ESTABLISHES_INTERMEDIATE,
                        requiredOutcome));
            }
            return new TraversalPropagationPolicy(
                    document.path("policyVersion").asString(),
                    document.path("defaultDisposition").asString(),
                    rules);
        } catch (TraversalPolicyException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new TraversalPolicyException(
                    "Invalid traversal propagation policy configuration", exception);
        }
    }

    private KnowledgeGraph.GraphEdge findEdge(KnowledgeGraph graph, String edgeId) {
        return graph.edges().stream()
                .filter(edge -> edge.id().equals(edgeId))
                .findFirst()
                .orElse(null);
    }
}
