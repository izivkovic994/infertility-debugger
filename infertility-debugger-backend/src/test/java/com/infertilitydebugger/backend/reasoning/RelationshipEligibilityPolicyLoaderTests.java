package com.infertilitydebugger.backend.reasoning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.ContributionLimit;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.CountRule;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.GroupAgeRule;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** TASK-058: the content of policy 1.2.0, and every change that must stop the startup. */
class RelationshipEligibilityPolicyLoaderTests {
    private static final Path FOLDER = Path.of("..", "app-specification");
    private static final Path POLICY = FOLDER.resolve("task-011-v1-relationship-eligibility-policy.json");
    private static final Path SCHEMA = FOLDER.resolve("task-011-v1-relationship-eligibility-policy.schema.json");

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final KnowledgeGraph graph = new GraphLoader(mapper).load(Path.of("..", "fertility-knowledge-graph",
            "fertility-knowledge-graph.json"));
    private final RelationshipEligibilityPolicyLoader loader = new RelationshipEligibilityPolicyLoader(mapper);

    @TempDir
    Path folder;

    @Test
    void theLimitAndTheAgeRuleAreLoadedAsApproved() {
        RelationshipEligibilityPolicy policy = loader.load(POLICY, SCHEMA, graph);
        assertEquals(List.of("E064"), graph.edges().stream().map(KnowledgeGraph.GraphEdge::id)
                .filter(id -> policy.forEdge(id).contributionLimit() == ContributionLimit.CONSIDERATION_ONLY).toList());
        assertEquals(Optional.of(new GroupAgeRule("LG006", "person.age", "years", new BigDecimal(18),
                new CountRule(List.of("LG001", "E016", "E017"), 2), new CountRule(List.of("LG001", "E016"), 2))),
                policy.ageRule("LG006"));
        assertEquals(Optional.empty(), policy.ageRule("LG001"));
    }

    @Test
    void anotherVersionFails() throws IOException {
        assertFails("schema errors", policy -> policy.put("policyVersion", "1.1.0"));
        // The loader checks the version itself, also when the schema would allow it.
        String schema = Files.readString(SCHEMA);
        assertTrue(schema.contains("\"1.2.0\""));
        Path earlierSchema = Files.writeString(folder.resolve("schema.json"), schema.replace("\"1.2.0\"", "\"1.1.0\""));
        assertFails("only approved policy version 1.2.0", earlierSchema, policy -> policy.put("policyVersion", "1.1.0"));
        assertFails("schema errors", policy -> policy.put("graphVersion", "2.2.0"));
    }

    @Test
    void aCopyThatDiffersFromTheGraphFails() {
        assertFails("policy copy differs from graph edge E011",
                policy -> edge(policy, "E011").put("graphDescription", "Another description."));
        assertFails("policy copy differs from graph edge E011", policy ->
                ((ArrayNode) edge(policy, "E011").get("conditions").get(0).get("value")).add("NORMAL"));
        assertFails("policy copy differs from graph edge E013", policy ->
                ((ArrayNode) edge(policy, "E013").get("conditions")).remove(1));
        assertFails("policy copy differs from graph edge E011", policy ->
                ((ObjectNode) edge(policy, "E011").get("evidence").get(0)).put("locator", "PDF p. 99"));
        assertFails("policy copy differs from graph edge E013", policy ->
                ((ArrayNode) edge(policy, "E013").get("evidence")).remove(1));
    }

    @Test
    void anUnknownMarkerFails() {
        assertFails("schema errors", policy -> edge(policy, "E064").put("contributionLimit", "HALF"));
    }

    @Test
    void anAgeRuleThatDoesNotFitItsGroupFails() {
        assertFails("needs one counted logical group: LG999", policy -> rule(policy).put("groupId", "LG999"));
        // LG001 is an OR group, so there is nothing to count.
        assertFails("needs one counted logical group: LG001", policy -> rule(policy).put("groupId", "LG001"));
        assertFails("needs one counted logical group: LG006", policy ->
                ((ArrayNode) policy.get("groupAgeRules")).add(rule(policy).deepCopy().put("boundaryStatement", "Another text.")));
        for (String part : List.of("adult", "belowMinimumAge")) {
            assertFails("counts a member the group does not have: LG006", policy ->
                    ((ArrayNode) rule(policy).get(part).get("countedMembers")).set(0, "E011"));
            assertFails("requires more members than it counts: LG006", policy ->
                    ((ObjectNode) rule(policy).get(part)).put("requiredCount", 4));
        }
    }

    private static ObjectNode edge(ObjectNode policy, String edgeId) {
        return (ObjectNode) policy.get("edges").valueStream()
                .filter(edge -> edge.get("edgeId").asString().equals(edgeId)).findFirst().orElseThrow();
    }

    private static ObjectNode rule(ObjectNode policy) {
        JsonNode rules = policy.get("groupAgeRules");
        return (ObjectNode) rules.get(0);
    }

    private void assertFails(String message, Consumer<ObjectNode> change) {
        assertFails(message, SCHEMA, change);
    }

    private void assertFails(String message, Path schema, Consumer<ObjectNode> change) {
        try {
            ObjectNode policy = (ObjectNode) mapper.readTree(Files.readString(POLICY));
            change.accept(policy);
            Path file = Files.writeString(folder.resolve("policy.json"), mapper.writeValueAsString(policy));
            var failure = assertThrows(IllegalArgumentException.class, () -> loader.load(file, schema, graph));
            assertTrue(failure.getMessage().contains(message), failure.getMessage());
        } catch (IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
    }
}
