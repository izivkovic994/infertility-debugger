package com.infertilitydebugger.backend.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.ConditionFieldMapping;
import com.infertilitydebugger.backend.mapping.GraphNodeMapping;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.EdgePolicy;
import com.infertilitydebugger.backend.traversal.TraversalPropagationPolicy;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Explainability Section 3.8. Each changed artifact differs from the real one in one thing. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class CauseCoverageTests {
    private static final List<String> FEMALE = List.of("PCOS", "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA",
            "HYPERPROLACTINEMIA", "DIMINISHED_OVARIAN_RESERVE", "ENDOMETRIOSIS", "TUBAL_FACTOR_INFERTILITY");
    private static final List<String> NOT_EVALUATED = List.of("THYROID_DYSFUNCTION",
            "DRUG_INDUCED_HYPERPROLACTINEMIA", "RENAL_FAILURE", "PROLACTINOMA", "CONGENITAL_ADRENAL_HYPERPLASIA",
            "PREMATURE_OVARIAN_INSUFFICIENCY", "MALE_FACTOR_INFERTILITY");
    private static final List<String> SUPPORTING = List.of("E011", "E012", "E013", "E015", "E016", "E017", "E026",
            "E052", "E053", "E055", "E056", "E057");

    @Autowired
    private CauseCoverage started;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private MappingCatalog mapping;
    @Autowired
    private RelationshipEligibilityPolicy policy;
    @Autowired
    private TraversalPropagationPolicy propagation;
    @Autowired
    private VocabularyRegistry vocabulary;
    @Autowired
    private ObjectMapper mapper;

    @Test
    void theLoadedArtifactsGiveTheApprovedCauses() {
        assertEquals(FEMALE, supportable(started, Subject.PARTNER_ONE));
        assertEquals(List.of("HYPERPROLACTINEMIA"), supportable(started, Subject.PARTNER_TWO));
        assertEquals(NOT_EVALUATED, notEvaluated(started));
        assertEquals(SUPPORTING, supporting(started));
        assertFalse(started.causes().stream().anyMatch(cause -> cause.id().equals("UNEXPLAINED_INFERTILITY")));
        assertTrue(supportable(started, Subject.COUPLE).isEmpty());
    }

    @Test
    void aRelationshipWithoutConditionsNeverMakesACauseSupportable() throws IOException {
        var changed = coverage(changedGraph(graph -> edge(graph, "E026").remove("conditions")), mapping, policy);
        assertFalse(supportable(changed, Subject.PARTNER_ONE).contains("HYPERPROLACTINEMIA"));
        assertTrue(supportable(changed, Subject.PARTNER_TWO).isEmpty());
        // It takes its place in graph order.
        assertEquals(List.of("THYROID_DYSFUNCTION", "HYPERPROLACTINEMIA", "DRUG_INDUCED_HYPERPROLACTINEMIA"),
                notEvaluated(changed).subList(0, 3));

        var empty = changedGraph(graph -> edge(graph, "E026").putArray("conditions"));
        assertTrue(supportable(coverage(empty, mapping, policy), Subject.PARTNER_TWO).isEmpty());
    }

    @Test
    void everyConditionMustBeSupportedAndMapped() throws IOException {
        for (String operator : List.of("absent", "equals", "greater_than")) {
            var unsupported = changedGraph(graph -> condition(graph, "E056", 0).put("operator", operator));
            assertFalse(supporting(coverage(unsupported, mapping, policy)).contains("E056"), operator);
        }
        // One of three conditions without a mapping is enough.
        var unmapped = changedGraph(graph -> condition(graph, "E012", 1).put("field", "unmapped_field"));
        assertFalse(supporting(coverage(unmapped, mapping, policy)).contains("E012"));
        var withoutOutcomes = changedGraph(graph -> edge(graph, "E055").remove("conditionOutcomePolicy"));
        assertTrue(notEvaluated(coverage(withoutOutcomes, mapping, policy)).contains("DIMINISHED_OVARIAN_RESERVE"));
    }

    @Test
    void anExecutableConditionMakesACauseSupportable() throws IOException {
        var changed = changedGraph(graph -> {
            for (String property : List.of("conditions", "conditionOutcomePolicy")) {
                edge(graph, "E035").set(property, edge(graph, "E016").get(property).deepCopy());
            }
        });
        var original = mapping.conditionFieldMappings().stream()
                .filter(field -> field.edgeId().equals("E016")).findFirst().orElseThrow();
        List<ConditionFieldMapping> fields = new ArrayList<>(mapping.conditionFieldMappings());
        fields.add(new ConditionFieldMapping(original.inputKey(), original.meaning(), "E035",
                original.conditionField(), original.operator(), original.valuePath(), original.restrictions()));
        var coverage = coverage(changed, new MappingCatalog(mapping.catalogVersion(), mapping.description(),
                mapping.graphNodeMappings(), fields), policy);

        assertEquals(List.of("PCOS", "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "HYPERPROLACTINEMIA",
                "DIMINISHED_OVARIAN_RESERVE", "PREMATURE_OVARIAN_INSUFFICIENCY", "ENDOMETRIOSIS",
                "TUBAL_FACTOR_INFERTILITY"), supportable(coverage, Subject.PARTNER_ONE));
        assertFalse(notEvaluated(coverage).contains("PREMATURE_OVARIAN_INSUFFICIENCY"));
        assertTrue(supporting(coverage).contains("E035"));
    }

    @Test
    void theSourceMustBeReachable() throws IOException {
        // Directly, from a mapped input.
        List<GraphNodeMapping> nodes = mapping.graphNodeMappings().stream()
                .filter(node -> !node.graphNodeTargets().contains("AMH")).toList();
        var unmapped = coverage(graph, new MappingCatalog(mapping.catalogVersion(), mapping.description(), nodes,
                mapping.conditionFieldMappings()), policy);
        assertFalse(supporting(unmapped).contains("E055"));

        // Through an approved derived finding, which must itself be possible.
        var upstream = changedGraph(graph -> edge(graph, "E022").remove("conditions"));
        assertFalse(supporting(coverage(upstream, mapping, policy)).contains("E015"));
        var withoutRules = new CauseCoverage(graph, mapping, policy, new TraversalPropagationPolicy(
                propagation.policyVersion(), propagation.defaultDisposition(), List.of()), conditions(mapping));
        assertFalse(supporting(withoutRules).contains("E015"));
        assertFalse(supporting(withoutRules).contains("E016"));
        // Ovarian morphology still supports PCOS.
        assertTrue(supportable(withoutRules, Subject.PARTNER_ONE).contains("PCOS"));
    }

    @Test
    void thePolicyDecidesForWhichPartnerACauseIsSupportable() {
        var femaleOnly = coverage(graph, mapping, changedPolicy("E026", edge -> new EdgePolicy(edge.edgeId(),
                edge.sourceNodeId(), edge.targetNodeId(), edge.evaluationScope(), edge.disposition(),
                Set.of(Subject.PARTNER_ONE), edge.eligibleAttributionCombinations(), edge.coupleTargetStatus())));
        assertEquals(FEMALE, supportable(femaleOnly, Subject.PARTNER_ONE));
        assertTrue(supportable(femaleOnly, Subject.PARTNER_TWO).isEmpty());
        assertEquals(NOT_EVALUATED, notEvaluated(femaleOnly));

        var bothPartners = coverage(graph, mapping, changedPolicy("E056", edge -> new EdgePolicy(edge.edgeId(),
                edge.sourceNodeId(), edge.targetNodeId(), edge.evaluationScope(), edge.disposition(),
                Set.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO),
                List.of("PARTNER_ONE_TO_PARTNER_ONE", "PARTNER_TWO_TO_PARTNER_TWO"), edge.coupleTargetStatus())));
        assertEquals(List.of("HYPERPROLACTINEMIA", "TUBAL_FACTOR_INFERTILITY"),
                supportable(bothPartners, Subject.PARTNER_TWO));
    }

    @Test
    void theListsFollowTheOrderOfTheGraphNodes() {
        var reversed = new KnowledgeGraph(graph.metadata(), graph.nodes().reversed(), graph.edges(),
                graph.logicalGroups());
        var coverage = coverage(reversed, mapping, policy);
        assertEquals(FEMALE.reversed(), supportable(coverage, Subject.PARTNER_ONE));
        assertEquals(NOT_EVALUATED.reversed(), notEvaluated(coverage));
    }

    private CauseCoverage coverage(KnowledgeGraph graph, MappingCatalog mapping, RelationshipEligibilityPolicy policy) {
        return new CauseCoverage(graph, mapping, policy, propagation, conditions(mapping));
    }

    private ConditionEvaluator conditions(MappingCatalog mapping) {
        return new ConditionEvaluator(new MappingRegistry(mapping), vocabulary);
    }

    private RelationshipEligibilityPolicy changedPolicy(String edgeId, UnaryOperator<EdgePolicy> change) {
        return new RelationshipEligibilityPolicy(graph.edges().stream().map(edge -> policy.forEdge(edge.id()))
                .map(edge -> edge.edgeId().equals(edgeId) ? change.apply(edge) : edge).toList());
    }

    private KnowledgeGraph changedGraph(Consumer<ObjectNode> change) throws IOException {
        ObjectNode changed = (ObjectNode) mapper.readTree(Files.readString(
                Path.of("..", "fertility-knowledge-graph", "fertility-knowledge-graph.json")));
        change.accept(changed);
        return mapper.treeToValue(changed, KnowledgeGraph.class);
    }

    private static ObjectNode edge(ObjectNode graph, String edgeId) {
        return (ObjectNode) ((ArrayNode) graph.get("edges")).valueStream()
                .filter(edge -> edge.get("id").asString().equals(edgeId)).findFirst().orElseThrow();
    }

    private static ObjectNode condition(ObjectNode graph, String edgeId, int index) {
        return (ObjectNode) edge(graph, edgeId).get("conditions").get(index);
    }

    private static List<String> supportable(CauseCoverage coverage, Subject partner) {
        return coverage.supportable(partner).stream().map(KnowledgeGraph.GraphNode::id).toList();
    }

    private static List<String> notEvaluated(CauseCoverage coverage) {
        return coverage.notEvaluated().stream().map(KnowledgeGraph.GraphNode::id).toList();
    }

    private static List<String> supporting(CauseCoverage coverage) {
        return coverage.supportingRelationships().stream().map(KnowledgeGraph.GraphEdge::id).toList();
    }
}
