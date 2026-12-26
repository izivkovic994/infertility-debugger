package com.infertilitydebugger.backend.reasoning;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution.ReportedPartnerLabel;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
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
                    || !"1.2.0".equals(document.path("policyVersion").asString())) {
                throw new IllegalArgumentException("only approved policy version 1.2.0 is supported");
            }
            if (!"3.0.0".equals(document.path("graphVersion").asString())
                    || !"2.0.0".equals(document.path("graphSchemaVersion").asString())
                    || !"3.0.0".equals(graph.metadata().version())
                    || !"2.0.0".equals(graph.metadata().schemaVersion())) {
                throw new IllegalArgumentException("policy and graph must share content version 3.0.0 and schema version 2.0.0");
            }
            checkRoles(document.path("partnerRoles"));
            return parseEdges(document.path("edges"),
                    partnerSpecificConcepts(document.path("partnerSpecificConcepts"), graph),
                    groupAgeRules(document.path("groupAgeRules"), graph), graph);
        } catch (IOException exception) {
            throw new IllegalStateException("Could not read relationship eligibility policy", exception);
        }
    }

    /** The policy and the case model must mean the same person by each partner. */
    private static void checkRoles(JsonNode roles) {
        for (ReportedPartnerLabel role : ReportedPartnerLabel.values()) {
            if (!role.name().equals(roles.path(role.subject().name()).asString())) {
                throw new IllegalArgumentException("policy partner roles do not match the case model");
            }
        }
    }

    private static Map<String, Subject> partnerSpecificConcepts(JsonNode entries, KnowledgeGraph graph) {
        Map<String, Subject> concepts = new HashMap<>();
        for (JsonNode entry : entries) {
            String nodeId = entry.path("nodeId").asString();
            if (graph.nodes().stream().noneMatch(node -> node.id().equals(nodeId))
                    || concepts.put(nodeId, Subject.valueOf(entry.path("eligiblePartner").asString())) != null) {
                throw new IllegalArgumentException("partner-specific concept is unknown or repeated: " + nodeId);
            }
        }
        return concepts;
    }

    private static Set<Subject> eligiblePartners(JsonNode entry, List<String> combinations,
            Map<String, Subject> partnerSpecificConcepts) {
        Set<Subject> partners = EnumSet.noneOf(Subject.class);
        entry.path("eligiblePartners").forEach(value -> partners.add(Subject.valueOf(value.asString())));
        for (String endpoint : List.of("sourceNodeId", "targetNodeId")) {
            Subject only = partnerSpecificConcepts.get(entry.path(endpoint).asString());
            if (only != null && !partners.equals(Set.of(only))) {
                throw new IllegalArgumentException("policy edge " + entry.path("edgeId").asString()
                        + " is eligible for a partner its concept does not apply to");
            }
        }
        if (!combinations.isEmpty() && (combinations.size() != partners.size() || !partners.stream().allMatch(
                partner -> combinations.stream().anyMatch(value -> value.startsWith(partner.name() + "_"))))) {
            throw new IllegalArgumentException("policy edge " + entry.path("edgeId").asString()
                    + " lists attribution combinations that differ from its eligible partners");
        }
        return partners;
    }

    /** The policy repeats parts of the graph for its reviewers. A copy that differs would mislead them. */
    private void checkCopy(JsonNode entry, KnowledgeGraph.GraphEdge edge) {
        List<KnowledgeGraph.Condition> conditions = entry.path("conditions").valueStream()
                .map(value -> mapper.treeToValue(value, KnowledgeGraph.Condition.class)).toList();
        List<KnowledgeGraph.EvidenceReference> evidence = entry.path("evidence").valueStream()
                .map(value -> mapper.treeToValue(value, KnowledgeGraph.EvidenceReference.class)).toList();
        if (!edge.description().equals(entry.path("graphDescription").asString())
                || !conditions.equals(edge.conditions() == null ? List.of() : edge.conditions())
                || !evidence.equals(edge.evidence())) {
            throw new IllegalArgumentException("policy copy differs from graph edge " + edge.id());
        }
    }

    private static List<RelationshipEligibilityPolicy.GroupAgeRule> groupAgeRules(JsonNode entries,
            KnowledgeGraph graph) {
        List<RelationshipEligibilityPolicy.GroupAgeRule> rules = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (JsonNode entry : entries) {
            String id = entry.path("groupId").asString();
            KnowledgeGraph.LogicalGroup group = graph.logicalGroups().stream()
                    .filter(candidate -> candidate.id().equals(id)).findFirst().orElse(null);
            if (!seen.add(id) || group == null || group.operator() != KnowledgeGraph.GroupOperator.AT_LEAST) {
                throw new IllegalArgumentException("age rule needs one counted logical group: " + id);
            }
            rules.add(new RelationshipEligibilityPolicy.GroupAgeRule(id, entry.path("inputKey").asString(),
                    entry.path("unit").asString(), entry.path("adultMinimumAge").decimalValue(),
                    countRule(entry.path("adult"), group), countRule(entry.path("belowMinimumAge"), group)));
        }
        return rules;
    }

    private static RelationshipEligibilityPolicy.CountRule countRule(JsonNode entry,
            KnowledgeGraph.LogicalGroup group) {
        List<String> counted = entry.path("countedMembers").valueStream().map(JsonNode::asString).toList();
        int required = entry.path("requiredCount").asInt();
        if (!group.members().stream().map(KnowledgeGraph.MemberReference::refId).toList().containsAll(counted)) {
            throw new IllegalArgumentException("age rule counts a member the group does not have: " + group.id());
        }
        if (required > counted.size()) {
            throw new IllegalArgumentException("age rule requires more members than it counts: " + group.id());
        }
        return new RelationshipEligibilityPolicy.CountRule(counted, required);
    }

    private RelationshipEligibilityPolicy parseEdges(JsonNode entries, Map<String, Subject> partnerSpecificConcepts,
            List<RelationshipEligibilityPolicy.GroupAgeRule> groupAgeRules, KnowledgeGraph graph) {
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
            checkCopy(entry, graphEdge);
            List<String> combinations = new ArrayList<>();
            entry.path("eligibleAttributionCombinations").forEach(value -> combinations.add(value.asString()));
            String status = entry.has("coupleTargetStatus") ? entry.path("coupleTargetStatus").asString() : null;
            result.add(new RelationshipEligibilityPolicy.EdgePolicy(id, graphEdge.source(), graphEdge.target(),
                    entry.path("scope").path("evaluation").asString(),
                    EdgeEligibilityDisposition.valueOf(entry.path("eligibilityDisposition").asString()),
                    eligiblePartners(entry, combinations, partnerSpecificConcepts), combinations, status,
                    entry.has("contributionLimit") ? RelationshipEligibilityPolicy.ContributionLimit.valueOf(
                            entry.path("contributionLimit").asString()) : null));
        }
        if (seen.size() != graph.edges().size()) throw new IllegalArgumentException("policy must cover every graph edge");
        return new RelationshipEligibilityPolicy(result, groupAgeRules);
    }
}
