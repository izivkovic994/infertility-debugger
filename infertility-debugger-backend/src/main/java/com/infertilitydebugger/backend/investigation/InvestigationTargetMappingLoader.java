package com.infertilitydebugger.backend.investigation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.core.io.Resource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.RelationshipType;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.reasoning.EdgeEligibilityDisposition;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.networknt.schema.InputFormat;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Loads the static TASK-015 catalog and validates graph, V2 identity and source references. */
public final class InvestigationTargetMappingLoader {
    private static final String VERSION = "1.2.0";

    private final ObjectMapper mapper;
    public InvestigationTargetMappingLoader(ObjectMapper mapper) { this.mapper = mapper; }

    public InvestigationTargetMappingCatalog load(Resource catalogResource, Resource schemaResource,
            KnowledgeGraph graph, MappingCatalog v2, RelationshipEligibilityPolicy eligibility,
            SourceRegistry sources) {
        try {
            String catalogJson = read(catalogResource);
            JsonNode schema = mapper.readTree(read(schemaResource));
            var validator = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12).getSchema(schema);
            validator.initializeValidators();
            var errors = validator.validate(catalogJson, InputFormat.JSON);
            if (!errors.isEmpty()) throw new IllegalStateException("Investigation mapping schema errors: " + errors);
            JsonNode root = mapper.readTree(catalogJson);
            if (!VERSION.equals(root.path("version").asString())) {
                throw new IllegalStateException("Investigation mapping version must be " + VERSION);
            }
            if (!"2.2.0".equals(root.path("graphVersion").asString())
                    || !graph.metadata().version().equals(root.path("graphVersion").asString())) {
                throw new IllegalStateException("Investigation mapping graph version mismatch");
            }
            Set<String> edges = new HashSet<>();
            List<InvestigationTargetMappingCatalog.Entry> entries = new ArrayList<>();
            for (JsonNode row : root.path("entries")) {
                String edgeId = row.path("edgeId").asString();
                if (!edges.add(edgeId)) throw new IllegalStateException("Duplicate investigation edge " + edgeId);
                var edge = graph.edges().stream().filter(e -> e.id().equals(edgeId)).findFirst()
                        .orElseThrow(() -> new IllegalStateException("Unknown graph edge " + edgeId));
                String investigation = row.path("investigationId").asString();
                String target = row.path("targetId").asString();
                if (edge.type() != RelationshipType.ASSESSES || !edge.source().equals(investigation)
                        || !edge.target().equals(target)) throw new IllegalStateException("Graph endpoint mismatch " + edgeId);
                var policy = eligibility.forEdge(edgeId);
                if (policy == null || !policy.sourceNodeId().equals(investigation)
                        || !policy.targetNodeId().equals(target)) {
                    throw new IllegalStateException("TASK-011 eligibility mapping mismatch " + edgeId);
                }
                if ("APPROVED".equals(row.path("discoveryAuthorization").asString())
                        && policy.disposition() != EdgeEligibilityDisposition.ELIGIBLE_PERSON) {
                    throw new IllegalStateException("TASK-011 blocks discovery for " + edgeId);
                }
                if ("BLOCKED".equals(row.path("discoveryAuthorization").asString())
                        && !Set.of("E021", "E032", "E033").contains(edgeId)) {
                    throw new IllegalStateException("Unexpected discovery block " + edgeId);
                }
                if (!"BLOCKED".equals(row.path("resultInterpretationAuthorization").asString())) {
                    throw new IllegalStateException("V1 investigation interpretation must remain blocked: " + edgeId);
                }
                List<String> refs = new ArrayList<>();
                row.path("sourceReferences").forEach(n -> refs.add(n.asString()));
                Set<String> actual = new HashSet<>();
                edge.evidence().forEach(e -> actual.add(e.sourceId()));
                if (!actual.equals(new HashSet<>(refs))) throw new IllegalStateException("Evidence reference mismatch " + edgeId);
                String expectedInputKey = "investigation." + investigation.toLowerCase(java.util.Locale.ROOT);
                if (v2.graphNodeMappings().stream().noneMatch(m -> m.status().name().equals("MAPPED")
                        && m.inputKey().equals(expectedInputKey)
                        && m.graphNodeTargets().equals(List.of(investigation)))) {
                    throw new IllegalStateException("No V2 investigation identity mapping for " + investigation);
                }
                entries.add(new InvestigationTargetMappingCatalog.Entry(edgeId, investigation, target, refs,
                        auth(row, "catalogueInclusion"), auth(row, "discoveryAuthorization"),
                        auth(row, "subjectApplicabilityAuthorization"), auth(row, "resultInterpretationAuthorization"),
                        partnerEvaluationRule(row, v2)));
            }
            if (entries.size() != 14) throw new IllegalStateException("Expected 14 investigation mappings");
            return new InvestigationTargetMappingCatalog(root.path("artifactId").asString(),
                    root.path("version").asString(), root.path("graphId").asString(),
                    root.path("graphVersion").asString(), entries,
                    resultAssociations(root.path("resultAssociations"), graph, v2, entries, sources));
        } catch (IOException e) {
            throw new IllegalStateException("Could not load investigation mapping catalog", e);
        }
    }
    private static List<InvestigationTargetMappingCatalog.ResultAssociation> resultAssociations(JsonNode rows,
            KnowledgeGraph graph, MappingCatalog v2, List<InvestigationTargetMappingCatalog.Entry> entries,
            SourceRegistry sources) {
        Set<List<String>> pairs = new HashSet<>();
        List<InvestigationTargetMappingCatalog.ResultAssociation> associations = new ArrayList<>();
        for (JsonNode row : rows) {
            String inputKey = row.path("inputKey").asString();
            String investigation = row.path("investigationId").asString();
            String edgeId = row.path("edgeId").asString();
            String name = inputKey + " -> " + investigation;
            if (!pairs.add(List.of(inputKey, investigation))) {
                throw new IllegalStateException("Duplicate result association " + name);
            }
            if (v2.graphNodeMappings().stream().noneMatch(m -> m.inputKey().equals(inputKey))) {
                throw new IllegalStateException("Result association with unknown input " + name);
            }
            var edge = graph.edges().stream().filter(e -> e.id().equals(edgeId)).findFirst().orElseThrow(
                    () -> new IllegalStateException("Result association with unknown graph edge " + edgeId));
            if (!edge.source().equals(investigation)) {
                throw new IllegalStateException("Result association " + name
                        + " names an edge of another investigation: " + edgeId);
            }
            if (entries.stream().noneMatch(e -> e.edgeId().equals(edgeId) && e.discoveryApproved())) {
                throw new IllegalStateException("Result association " + name
                        + " names an edge without approved discovery: " + edgeId);
            }
            List<String> refs = new ArrayList<>();
            row.path("sourceReferences").forEach(n -> refs.add(n.asString()));
            for (String ref : refs) {
                if (sources.find(ref).isEmpty()) {
                    throw new IllegalStateException("Result association " + name + " names unregistered source " + ref);
                }
            }
            associations.add(new InvestigationTargetMappingCatalog.ResultAssociation(
                    inputKey, investigation, edgeId, refs, row.path("limitation").asString()));
        }
        return associations;
    }
    private String read(Resource r) throws IOException {
        try (var in = r.getInputStream()) { return new String(in.readAllBytes(), StandardCharsets.UTF_8); }
    }
    private static InvestigationTargetMappingCatalog.PartnerEvaluationRule partnerEvaluationRule(
            JsonNode row, MappingCatalog v2) {
        if (!row.has("partnerEvaluationRule")) return null;
        String key = row.path("partnerEvaluationRule").path("requiredCoupleInput").asString();
        if (v2.graphNodeMappings().stream().noneMatch(m -> m.inputKey().equals(key)
                && m.subjectScope().equals("COUPLE"))) {
            throw new IllegalStateException("Partner evaluation rule needs an approved couple input: " + key);
        }
        return new InvestigationTargetMappingCatalog.PartnerEvaluationRule(key);
    }
    private static InvestigationTargetMappingCatalog.Authorization auth(JsonNode row, String key) {
        return InvestigationTargetMappingCatalog.Authorization.valueOf(row.path(key).asString());
    }
}
