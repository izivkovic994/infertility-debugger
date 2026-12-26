package com.infertilitydebugger.backend.traversal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicyLoader;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

class TraversalPolicyTests {
    private final ObjectMapper mapper = JsonMapper.builder().build();
    private KnowledgeGraph graph;
    private RelationshipEligibilityPolicy eligibility;
    private TraversalPropagationPolicyLoader loader;

    @BeforeEach
    void setUp() {
        graph = new GraphLoader(mapper).load(Path.of(
                "..", "fertility-knowledge-graph", "fertility-knowledge-graph.json"));
        eligibility = new RelationshipEligibilityPolicyLoader(mapper).load(
                Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.json"),
                Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.schema.json"),
                graph);
        loader = new TraversalPropagationPolicyLoader(mapper);
    }

    @Test
    void loadsOnlyTheE001ToE016AndE022ToE015Rules() {
        TraversalPropagationPolicy policy = loader.load(
                new ClassPathResource("traversal/traversal-propagation-policy-v1.json"),
                new ClassPathResource("traversal/traversal-propagation-policy-v1.schema.json"),
                graph, eligibility);

        assertEquals("1.1.0", policy.policyVersion());
        assertEquals("UNRESOLVED", policy.defaultDisposition());
        assertEquals(2, policy.rules().size());
        assertNotNull(policy.rule("E022", "E015"));
        TraversalPropagationPolicy.Rule rule = policy.rule("E001", "E016");
        assertNotNull(rule);
        assertEquals("OVULATORY_DYSFUNCTION", rule.derivedNodeId());
        assertEquals("SATISFIED", rule.requiredUpstreamOutcome());
        assertEquals(TraversalPropagationPolicy.Disposition.ESTABLISHES_INTERMEDIATE,
                rule.disposition());
        assertNull(policy.rule("E006", "E007"));
    }

    @Test
    void rejectsAnEarlierVersion() throws Exception {
        String policy = new ClassPathResource("traversal/traversal-propagation-policy-v1.json")
                .getContentAsString(StandardCharsets.UTF_8);
        String schema = new ClassPathResource("traversal/traversal-propagation-policy-v1.schema.json")
                .getContentAsString(StandardCharsets.UTF_8);
        for (String used : new String[] {schema, schema.replace("\"1.1.0\"", "\"1.0.0\"")}) {
            assertThrows(TraversalPolicyException.class, () -> loader.load(policy.replace("\"1.1.0\"", "\"1.0.0\""),
                    used, graph, eligibility));
        }
    }

    @Test
    void rejectsDuplicateMalformedAndDanglingRules() throws Exception {
        String policyJson = Files.readString(
                new ClassPathResource("traversal/traversal-propagation-policy-v1.json")
                        .getFile().toPath(), StandardCharsets.UTF_8);
        String schemaJson = Files.readString(
                new ClassPathResource("traversal/traversal-propagation-policy-v1.schema.json")
                        .getFile().toPath(), StandardCharsets.UTF_8);

        var duplicate = mapper.readTree(policyJson).deepCopy();
        var rules = duplicate.withArray("rules");
        rules.add(rules.get(0).deepCopy());
        assertThrows(TraversalPolicyException.class,
                () -> loader.load(mapper.writeValueAsString(duplicate), schemaJson, graph, eligibility));

        var dangling = (ObjectNode) mapper.readTree(policyJson).deepCopy();
        ((ObjectNode) dangling.withArray("rules").get(0)).put("downstreamEdgeId", "E999");
        assertThrows(TraversalPolicyException.class,
                () -> loader.load(mapper.writeValueAsString(dangling), schemaJson, graph, eligibility));

        var wrongDerived = (ObjectNode) mapper.readTree(policyJson).deepCopy();
        ((ObjectNode) wrongDerived.withArray("rules").get(0)).put("derivedNodeId", "PCOS");
        assertThrows(TraversalPolicyException.class,
                () -> loader.load(mapper.writeValueAsString(wrongDerived), schemaJson, graph, eligibility));

        var wrongOutcome = (ObjectNode) mapper.readTree(policyJson).deepCopy();
        ((ObjectNode) wrongOutcome.withArray("rules").get(0)).put("requiredUpstreamOutcome", "INDETERMINATE");
        assertThrows(TraversalPolicyException.class,
                () -> loader.load(mapper.writeValueAsString(wrongOutcome), schemaJson, graph, eligibility));
    }

    @Test
    void crossValidationRequiresSatisfiedOnBothSidesIndependentlyOfTheSchema() throws Exception {
        ObjectNode policy = (ObjectNode) mapper.readTree(
                new ClassPathResource("traversal/traversal-propagation-policy-v1.json").getFile());
        ObjectNode schema = (ObjectNode) mapper.readTree(
                new ClassPathResource("traversal/traversal-propagation-policy-v1.schema.json").getFile());

        ObjectNode graphJson = (ObjectNode) mapper.readTree(Path.of(
                "..", "fertility-knowledge-graph", "fertility-knowledge-graph.json").toFile());
        for (var edge : graphJson.withArray("edges")) {
            if ("E001".equals(edge.path("id").asString())) {
                ((ObjectNode) edge.get("targetDerivation")).put("onEdgeOutcome", "INDETERMINATE");
            }
        }
        KnowledgeGraph incompatible = mapper.treeToValue(graphJson, KnowledgeGraph.class);
        TraversalPolicyException declared = assertThrows(TraversalPolicyException.class,
                () -> loader.load(policy.toString(), schema.toString(), incompatible, eligibility));
        assertTrue(declared.getMessage().contains("outcome derivation is incompatible"), declared.getMessage());

        ((ObjectNode) schema.at("/$defs/rule/properties/requiredUpstreamOutcome")).removeAll();
        ((ObjectNode) policy.withArray("rules").get(0)).put("requiredUpstreamOutcome", "INDETERMINATE");
        for (KnowledgeGraph candidate : java.util.List.of(graph, incompatible)) {
            TraversalPolicyException required = assertThrows(TraversalPolicyException.class,
                    () -> loader.load(policy.toString(), schema.toString(), candidate, eligibility));
            assertTrue(required.getMessage().contains("outcome derivation is incompatible"), required.getMessage());
        }
    }
}
