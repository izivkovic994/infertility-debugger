package com.infertilitydebugger.backend.graph;

import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonValue;
import tools.jackson.databind.JsonNode;

/** Immutable representation of every property defined by graph.schema.json. */
public record KnowledgeGraph(
        GraphMetadata metadata,
        List<GraphNode> nodes,
        List<GraphEdge> edges,
        @JsonProperty("logical_groups") List<LogicalGroup> logicalGroups) {

    public KnowledgeGraph {
        Objects.requireNonNull(metadata, "metadata");
        nodes = immutableRequired(nodes, "nodes");
        edges = immutableRequired(edges, "edges");
        logicalGroups = immutableRequired(logicalGroups, "logical_groups");
    }

    public record GraphMetadata(
            String id,
            String version,
            String title,
            String description,
            String created,
            @JsonProperty("schema_version") String schemaVersion) {
    }

    public record GraphNode(
            String id,
            String name,
            NodeType type,
            String description,
            List<String> aliases,
            @JsonProperty("external_references") List<ExternalReference> externalReferences,
            List<String> tags) {
        public GraphNode {
            aliases = immutableOptional(aliases);
            externalReferences = immutableOptional(externalReferences);
            tags = immutableOptional(tags);
        }
    }

    public enum NodeType {
        ANATOMY("anatomy"), PHYSIOLOGY("physiology"), HORMONE("hormone"),
        FINDING("finding"), INVESTIGATION("investigation"), CONDITION("condition"),
        DIAGNOSIS("diagnosis");

        private final String jsonValue;

        NodeType(String jsonValue) {
            this.jsonValue = jsonValue;
        }

        @JsonValue
        public String jsonValue() {
            return jsonValue;
        }

        @JsonCreator
        public static NodeType fromJson(String value) {
            for (NodeType type : values()) {
                if (type.jsonValue.equals(value)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown node type: " + value);
        }
    }

    public record ExternalReference(String system, String code, String label) {
    }

    public record GraphEdge(
            String id,
            String source,
            String target,
            RelationshipType type,
            String description,
            List<Condition> conditions,
            @JsonProperty("conditionOutcomePolicy") JsonNode conditionOutcomePolicy,
            @JsonProperty("targetDerivation") JsonNode targetDerivation,
            List<EvidenceReference> evidence) {
        public GraphEdge {
            conditions = immutableOptional(conditions);
            conditionOutcomePolicy = conditionOutcomePolicy == null || conditionOutcomePolicy.isNull()
                    ? null : conditionOutcomePolicy.deepCopy();
            targetDerivation = targetDerivation == null || targetDerivation.isNull()
                    ? null : targetDerivation.deepCopy();
            evidence = immutableRequired(evidence, "evidence");
        }
    }

    public enum RelationshipType {
        REGULATES("regulates"), STIMULATES("stimulates"), INHIBITS("inhibits"),
        PRODUCES("produces"), INVOLVES("involves"), ASSOCIATED_WITH("associated_with"),
        MAY_CONTRIBUTE_TO("may_contribute_to"), INDICATES("indicates"),
        ASSESSES("assesses"), SUPPORTS("supports"), EXCLUDES("excludes");

        private final String jsonValue;

        RelationshipType(String jsonValue) {
            this.jsonValue = jsonValue;
        }

        @JsonValue
        public String jsonValue() {
            return jsonValue;
        }

        @JsonCreator
        public static RelationshipType fromJson(String value) {
            for (RelationshipType type : values()) {
                if (type.jsonValue.equals(value)) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Unknown relationship type: " + value);
        }
    }

    /**
     * A condition retains its schema-defined operator and JSON operand without
     * assigning evaluation semantics to operators that are not approved for V1.
     */
    public record Condition(
            String field,
            ConditionOperator operator,
            @JsonInclude(JsonInclude.Include.NON_NULL)
            JsonNode value,
            String unit) {
    }

    public enum ConditionOperator {
        EQUALS("equals"), NOT_EQUALS("not_equals"), GREATER_THAN("greater_than"),
        GREATER_THAN_OR_EQUAL("greater_than_or_equal"), LESS_THAN("less_than"),
        LESS_THAN_OR_EQUAL("less_than_or_equal"), PRESENT("present"), ABSENT("absent"),
        WITHIN_RANGE("within_range"), OUTSIDE_RANGE("outside_range"), ONE_OF("one_of");

        private final String jsonValue;

        ConditionOperator(String jsonValue) {
            this.jsonValue = jsonValue;
        }

        @JsonValue
        public String jsonValue() {
            return jsonValue;
        }

        @JsonCreator
        public static ConditionOperator fromJson(String value) {
            for (ConditionOperator operator : values()) {
                if (operator.jsonValue.equals(value)) {
                    return operator;
                }
            }
            throw new IllegalArgumentException("Unknown condition operator: " + value);
        }
    }

    public record LogicalGroup(
            String id,
            @JsonProperty("target_node") String targetNode,
            GroupOperator operator,
            @JsonProperty("required_count") Integer requiredCount,
            List<MemberReference> members,
            String description,
            List<EvidenceReference> evidence) {
        public LogicalGroup {
            members = immutableRequired(members, "members");
            evidence = immutableRequired(evidence, "evidence");
        }
    }

    public enum GroupOperator {
        AND, OR, AT_LEAST
    }

    @JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "ref_type")
    @JsonSubTypes({
            @JsonSubTypes.Type(value = EdgeMemberReference.class, name = "edge"),
            @JsonSubTypes.Type(value = LogicalGroupMemberReference.class, name = "logical_group")
    })
    public sealed interface MemberReference permits EdgeMemberReference, LogicalGroupMemberReference {
        String refId();
    }

    public record EdgeMemberReference(@JsonProperty("ref_id") String refId) implements MemberReference {
    }

    public record LogicalGroupMemberReference(@JsonProperty("ref_id") String refId)
            implements MemberReference {
    }

    public record EvidenceReference(
            @JsonProperty("source_id") String sourceId,
            String document,
            Integer year,
            @JsonProperty("source_version") String sourceVersion,
            String locator,
            @JsonProperty("passage_summary") String passageSummary,
            String status,
            String doi,
            String pmid,
            String url) {
    }

    private static <T> List<T> immutableRequired(List<T> values, String property) {
        return List.copyOf(Objects.requireNonNull(values, property));
    }

    private static <T> List<T> immutableOptional(List<T> values) {
        return values == null ? null : List.copyOf(values);
    }
}
