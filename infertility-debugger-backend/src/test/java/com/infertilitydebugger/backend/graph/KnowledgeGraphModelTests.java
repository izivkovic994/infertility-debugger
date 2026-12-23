package com.infertilitydebugger.backend.graph;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import com.infertilitydebugger.backend.graph.KnowledgeGraph.ConditionOperator;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.EdgeMemberReference;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.LogicalGroupMemberReference;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

class KnowledgeGraphModelTests {

    private final JsonMapper mapper = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .build();

    @Test
    void deserializesCompleteAuthoritativeGraphSnapshot() throws IOException {
        Path graphPath = Path.of("..", "fertility-knowledge-graph", "fertility-knowledge-graph.json");
        KnowledgeGraph graph = mapper.readValue(Files.readString(graphPath), KnowledgeGraph.class);

        assertEquals("2.2.0", graph.metadata().version());
        assertEquals("2.0.0", graph.metadata().schemaVersion());
        assertEquals(52, graph.nodes().size());
        assertEquals(57, graph.edges().size());
        assertEquals(1, graph.logicalGroups().size());
        assertEquals(75, graph.edges().stream().mapToInt(edge -> edge.evidence().size()).sum());
        assertEquals(1, graph.logicalGroups().stream().mapToInt(group -> group.evidence().size()).sum());

        var e052 = graph.edges().stream().filter(edge -> edge.id().equals("E052")).findFirst().orElseThrow();
        var e053 = graph.edges().stream().filter(edge -> edge.id().equals("E053")).findFirst().orElseThrow();
        assertEquals("dysmenorrhea", e052.conditions().getFirst().field());
        assertEquals(ConditionOperator.PRESENT, e052.conditions().getFirst().operator());
        assertEquals("deep_dyspareunia", e053.conditions().getFirst().field());
        assertEquals(ConditionOperator.PRESENT, e053.conditions().getFirst().operator());

        var group = graph.logicalGroups().getFirst();
        assertEquals("LG001", group.id());
        assertEquals(KnowledgeGraph.GroupOperator.OR, group.operator());
        assertEquals(new EdgeMemberReference("E014"), group.members().get(0));
        assertEquals(new EdgeMemberReference("E015"), group.members().get(1));
        assertThrows(UnsupportedOperationException.class, () -> graph.nodes().add(graph.nodes().getFirst()));
    }

    @Test
    void preservesOptionalPropertiesAllConditionFormsAndMemberReferenceVariants() {
        KnowledgeGraph graph = mapper.readValue(schemaValidFixture(), KnowledgeGraph.class);

        var node = graph.nodes().getFirst();
        assertEquals("NODE_A", node.id());
        assertEquals("Alias A", node.aliases().getFirst());
        assertEquals("HPO", node.externalReferences().getFirst().system());
        assertEquals("sample", node.tags().getFirst());
        assertNull(graph.nodes().get(1).aliases());

        assertEquals(ConditionOperator.EQUALS, graph.edges().getFirst().conditions().get(0).operator());
        assertEquals(ConditionOperator.GREATER_THAN, graph.edges().getFirst().conditions().get(1).operator());
        assertEquals(ConditionOperator.PRESENT, graph.edges().getFirst().conditions().get(2).operator());
        assertEquals(ConditionOperator.WITHIN_RANGE, graph.edges().getFirst().conditions().get(3).operator());
        assertEquals(ConditionOperator.NOT_EQUALS, graph.edges().get(1).conditions().get(0).operator());
        assertEquals(ConditionOperator.GREATER_THAN_OR_EQUAL, graph.edges().get(1).conditions().get(1).operator());
        assertEquals(ConditionOperator.LESS_THAN, graph.edges().get(1).conditions().get(2).operator());
        assertEquals(ConditionOperator.LESS_THAN_OR_EQUAL, graph.edges().get(1).conditions().get(3).operator());
        assertEquals(ConditionOperator.ABSENT, graph.edges().get(1).conditions().get(4).operator());
        assertEquals(ConditionOperator.OUTSIDE_RANGE, graph.edges().get(1).conditions().get(5).operator());

        var group = graph.logicalGroups().getFirst();
        assertEquals(KnowledgeGraph.GroupOperator.AT_LEAST, group.operator());
        assertEquals(1, group.requiredCount());
        assertInstanceOf(EdgeMemberReference.class, group.members().get(0));
        assertInstanceOf(LogicalGroupMemberReference.class, group.members().get(1));

        assertEquals("SRC-001", group.evidence().getFirst().sourceId());
        assertNull(group.evidence().getFirst().doi());

        var evidence = graph.edges().get(1).evidence().getFirst();
        assertEquals("SRC-002", evidence.sourceId());
        assertEquals("10.1000/example", evidence.doi());
        assertEquals("12345678", evidence.pmid());
        assertEquals("https://example.org/source", evidence.url());

        var serialized = mapper.readTree(mapper.writeValueAsString(graph));
        var serializedConditions = serialized.get("edges").get(0).get("conditions");
        assertFalse(serializedConditions.get(2).has("value"), "PRESENT omits value");
        assertFalse(serialized.get("edges").get(1).get("conditions").get(4).has("value"),
                "ABSENT omits value");

        KnowledgeGraph roundTripped = mapper.readValue(serialized.toString(), KnowledgeGraph.class);
        assertRoundTripComponents(graph, roundTripped);
        var roundTrippedEvidence = roundTripped.edges().get(1).evidence().getFirst();
        assertEquals("10.1000/example", roundTrippedEvidence.doi());
        assertEquals("12345678", roundTrippedEvidence.pmid());
        assertEquals("https://example.org/source", roundTrippedEvidence.url());
    }

    private void assertRoundTripComponents(KnowledgeGraph expected, KnowledgeGraph actual) {
        assertEquals(expected.metadata(), actual.metadata(), "metadata");
        assertEquals(expected.nodes(), actual.nodes(), "nodes, including optional node properties");
        assertEquals(expected.logicalGroups(), actual.logicalGroups(),
                "logical groups, including member variants and evidence");
        assertEquals(expected.edges().size(), actual.edges().size(), "edge count");

        for (int edgeIndex = 0; edgeIndex < expected.edges().size(); edgeIndex++) {
            var expectedEdge = expected.edges().get(edgeIndex);
            var actualEdge = actual.edges().get(edgeIndex);
            String edgePath = "edge[" + edgeIndex + "] " + expectedEdge.id();
            assertEquals(expectedEdge.id(), actualEdge.id(), edgePath + " id");
            assertEquals(expectedEdge.source(), actualEdge.source(), edgePath + " source");
            assertEquals(expectedEdge.target(), actualEdge.target(), edgePath + " target");
            assertEquals(expectedEdge.type(), actualEdge.type(), edgePath + " type");
            assertEquals(expectedEdge.description(), actualEdge.description(), edgePath + " description");
            assertEquals(expectedEdge.conditionOutcomePolicy(), actualEdge.conditionOutcomePolicy(),
                    edgePath + " conditionOutcomePolicy");
            assertEquals(expectedEdge.targetDerivation(), actualEdge.targetDerivation(),
                    edgePath + " targetDerivation");
            assertEquals(expectedEdge.evidence(), actualEdge.evidence(), edgePath + " evidence");
            assertEquals(expectedEdge.conditions().size(), actualEdge.conditions().size(), edgePath + " condition count");

            for (int conditionIndex = 0; conditionIndex < expectedEdge.conditions().size(); conditionIndex++) {
                var expectedCondition = expectedEdge.conditions().get(conditionIndex);
                var actualCondition = actualEdge.conditions().get(conditionIndex);
                String conditionPath = edgePath + ".conditions[" + conditionIndex + "]";
                assertEquals(expectedCondition.field(), actualCondition.field(), conditionPath + " field");
                assertEquals(expectedCondition.operator(), actualCondition.operator(), conditionPath + " operator");
                assertEquals(expectedCondition.unit(), actualCondition.unit(), conditionPath + " unit");
                assertEquals(expectedCondition.value(), actualCondition.value(), conditionPath + " JSON value");
                if (expectedCondition.value() != null) {
                    assertEquals(expectedCondition.value().getClass(), actualCondition.value().getClass(),
                            conditionPath + " JSON node class");
                    assertEquals(expectedCondition.value().getNodeType(), actualCondition.value().getNodeType(),
                            conditionPath + " JSON node type");
                }
            }
        }
    }

    private String schemaValidFixture() {
        return """
                {
                  "metadata": {
                    "id": "fixture", "version": "1.0.0", "title": "Fixture",
                    "description": "Schema model fixture", "created": "2026-01-01", "schema_version": "1.0.0"
                  },
                  "nodes": [
                    {"id":"NODE_A","name":"Node A","type":"finding","description":"A",
                     "aliases":["Alias A"],"external_references":[{"system":"HPO","code":"HP:0000001","label":"Example"}],"tags":["sample"]},
                    {"id":"NODE_B","name":"Node B","type":"condition","description":"B"}
                  ],
                  "edges": [
                    {"id":"E001","source":"NODE_A","target":"NODE_B","type":"supports","description":"A supports B",
                     "conditions":[
                       {"field":"field_one","operator":"equals","value":true,"unit":"unit"},
                       {"field":"field_two","operator":"greater_than","value":1.5},
                       {"field":"field_three","operator":"present"},
                       {"field":"field_four","operator":"within_range","value":{"min":1,"max":5}}
                     ],"evidence":[{"source_id":"SRC-001","document":"Doc","year":2026,"source_version":"v1","locator":"p. 1","passage_summary":"Summary","status":"VERIFIED"}]},
                    {"id":"E002","source":"NODE_B","target":"NODE_A","type":"associated_with","description":"B associated with A",
                     "conditions":[
                       {"field":"field_five","operator":"not_equals","value":"x"},
                       {"field":"field_six","operator":"greater_than_or_equal","value":1},
                       {"field":"field_seven","operator":"less_than","value":2},
                       {"field":"field_eight","operator":"less_than_or_equal","value":3},
                       {"field":"field_nine","operator":"absent"},
                       {"field":"field_ten","operator":"outside_range","value":{"min":1,"max":5}}
                     ],"evidence":[{"source_id":"SRC-002","document":"Doc","year":2026,"source_version":"v1","locator":"p. 2","passage_summary":"Summary","status":"VERIFIED","doi":"10.1000/example","pmid":"12345678","url":"https://example.org/source"}]}
                  ],
                  "logical_groups": [
                    {"id":"LG001","target_node":"NODE_A","operator":"AT_LEAST","required_count":1,
                     "members":[{"ref_type":"edge","ref_id":"E001"},{"ref_type":"logical_group","ref_id":"LG002"}],
                     "description":"Threshold fixture","evidence":[{"source_id":"SRC-001","document":"Doc","year":2026,"source_version":"v1","locator":"p. 1","passage_summary":"Summary","status":"VERIFIED"}]},
                    {"id":"LG002","target_node":"NODE_B","operator":"OR",
                     "members":[{"ref_type":"edge","ref_id":"E001"},{"ref_type":"edge","ref_id":"E002"}],
                     "description":"OR fixture","evidence":[{"source_id":"SRC-001","document":"Doc","year":2026,"source_version":"v1","locator":"p. 1","passage_summary":"Summary","status":"VERIFIED"}]}
                  ]
                }
                """;
    }
}
