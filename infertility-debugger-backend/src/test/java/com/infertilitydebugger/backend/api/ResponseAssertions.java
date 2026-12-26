package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import tools.jackson.databind.JsonNode;

/** Checks that hold for every assessment, whatever its content. */
final class ResponseAssertions {

    private static final Set<String> TRACE_PROPERTIES = Set.of("traceId", "traceIds", "upstreamTraceId");
    private static final Set<String> EDGE_PROPERTIES = Set.of("edgeId", "edgeIds", "edgePath", "reachedEdgeIds",
            "upstreamEdgeIds");
    private static final Set<String> GROUPS = Set.of("LG001", "LG006");
    private static final Set<String> INPUT_PROPERTIES = Set.of("inputId", "originalInputIds",
            "contributingInputIds", "excludedInputIds", "upstreamInputIds", "inputIds",
            "ageInputIds");

    private static final Set<String> STATUSES = Set.of("OUTSTANDING", "RECORD_UNCLEAR", "RESULT_RECORDED",
            "WITHHELD", "PERFORMED", "NOT_APPLICABLE");

    private ResponseAssertions() {
    }

    static void assertConsistent(JsonNode response) {
        assertEquals(List.of("PROVISIONAL_DECISION_SUPPORT_ONLY", "EVIDENCE_SOURCES_NOT_OPENED",
                "NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION"), texts(response.get("limitations"), "code"));

        Set<String> traces = unique(texts(response.at("/relationships/reached"), "traceId"));
        Set<String> groups = unique(texts(response.get("logicalGroups"), "logicalGroupTraceId"));
        Set<String> edges = unique(texts(response.get("graphEdges"), "id"));
        Set<String> inputs = new HashSet<>();
        response.get("inputs").forEach(use -> assertTrue(inputs.add(use.at("/input/id").asString())));

        Set<String> referenced = new TreeSet<>();
        for (Map.Entry<String, JsonNode> section : response.properties()) {
            if (section.getKey().equals("relationships")) {
                section.getValue().get("reached")
                        .forEach(reached -> check(reached, traces, groups, inputs, referenced));
            } else {
                check(section.getValue(), traces, groups, inputs, referenced);
            }
        }
        // A member is a relationship or another group. A group has no edge definition and no trace of its own.
        response.get("logicalGroups").forEach(group -> group.get("members").forEach(member -> {
            if (!GROUPS.contains(member.get("memberId").asString())) {
                referenced.add(member.get("memberId").asString());
            } else {
                assertTrue(member.get("traceId").isNull());
            }
        }));
        assertEquals(referenced, new TreeSet<>(edges), "exactly the referenced edges are defined");
        response.get("graphEdges").forEach(edge -> {
            assertFalse(edge.get("evidence").isEmpty(), edge.get("id").asString());
            assertTrue(edge.at("/source/name").isString() && edge.at("/target/name").isString());
        });
        assertEdgePartition(response);
        assertInvestigations(response);
        assertCards(response);
        assertInformationParts(response);
    }

    /** REST API contract 7.8 and Section 16: each part is present exactly when it applies. */
    private static void assertInformationParts(JsonNode response) {
        for (JsonNode use : response.get("inputs")) {
            JsonNode comparison = use.get("rangeComparison");
            assertFalse(use.get("input").has("rangeComparison"));
            assertEquals(comparison.isNull(), !use.at("/input/concept").asString().startsWith("lab."));
            if (comparison.isNull()) continue;
            boolean compared = !comparison.get("position").asString().equals("NOT_COMPARED");
            assertEquals(compared, comparison.get("reason").isNull());
            assertTrue(compared || !comparison.get("differsFromClassification").asBoolean()
                    && !comparison.get("usedInEvaluation").asBoolean());
        }
        for (JsonNode entry : response.get("investigations")) {
            for (JsonNode target : entry.get("targets")) {
                assertTrue(STATUSES.contains(target.get("status").asString()));
                assertEquals(target.get("status").asString().equals("WITHHELD"), !target.get("withheld").isNull());
                assertEquals(target.get("reasons").toString().contains("PARTIAL_RELATED_RESULT"),
                        !target.get("missingInputKeys").isEmpty());
                assertFalse(target.get("relevance").isEmpty());
                target.get("relevance").forEach(relevance -> assertEquals(
                        relevance.get("rule").asString().equals("PARTNER_EVALUATION"),
                        relevance.get("edgeIds").isEmpty()));
            }
        }
        for (JsonNode candidate : response.get("candidates")) {
            if (candidate.get("toConsider").asBoolean()) {
                assertTrue(candidate.get("category").asString().startsWith("GROUP_2"));
                assertTrue(candidate.get("support").isEmpty());
            }
            candidate.get("consideration").forEach(result ->
                    assertFalse(candidate.get("support").valueStream().anyMatch(result::equals)));
        }
        for (JsonNode group : response.get("logicalGroups")) {
            boolean counted = !group.get("operator").asString().equals("OR");
            assertTrue(counted || group.get("requiredCount").isNull());
            JsonNode criterion = response.get("candidates").valueStream()
                    .map(candidate -> candidate.get("criterion")).filter(item -> !item.isNull()
                            && item.get("groupId").equals(group.get("groupId"))).findFirst().orElse(null);
            for (JsonNode member : group.get("members")) {
                assertEquals(GROUPS.contains(member.get("memberId").asString()) ? "LOGICAL_GROUP" : "EDGE",
                        member.get("refType").asString());
                String countsAs = member.get("countsAs").asString(null);
                assertTrue(counted || countsAs == null);
                if (criterion == null) continue;
                String list = countsAs == null ? "notCounted" : Map.of("PRESENT", "present", "ABSENT", "absent",
                        "OPEN", "open", "CANNOT_COUNT", "cannotCount").get(countsAs);
                assertTrue(criterion.get(list).valueStream().anyMatch(member.get("memberId")::equals));
            }
        }
    }

    /** REST API contract 7.5, 7.6 and API-069: questions, statuses, coverage and limitations agree. */
    private static void assertInvestigations(JsonNode response) {
        Set<String> withStatus = new TreeSet<>();
        Set<String> outstanding = new HashSet<>();
        Set<String> entries = new HashSet<>();
        for (JsonNode entry : response.get("investigations")) {
            String subject = entry.get("subject").asString();
            assertTrue(entries.add(subject + entry.at("/node/id").asString()), "one entry per partner");
            assertFalse(entry.get("targets").isEmpty());
            List<String> statuses = texts(entry.get("targets"), "status");
            entry.get("targets").forEach(target -> {
                withStatus.add(subject + " " + target.get("targetNodeId").asString());
                assertEquals(List.of("OUTSTANDING", "RECORD_UNCLEAR", "RESULT_RECORDED")
                        .contains(target.get("status").asString()), !target.get("reasons").isEmpty());
                if (target.get("status").asString().equals("OUTSTANDING")) {
                    outstanding.add(subject + " " + target.get("edgeId").asString());
                }
            });
            assertEquals(statuses.contains("OUTSTANDING"),
                    texts(entry.get("limitations"), "code").contains("NOT_AN_INSTRUCTION_TO_ORDER"));
        }
        Set<String> discoverable = new TreeSet<>();
        response.at("/coverage/unresolvedTargets").forEach(target -> {
            if (target.get("discoverable").asBoolean()) discoverable.add(target.get("subject").asString() + " "
                    + target.at("/node/id").asString());
        });
        // A question with an approved link that is not relevant now stays discoverable and has no entry (7.6).
        assertTrue(discoverable.containsAll(withStatus), () -> withStatus + " " + discoverable);
        response.at("/coverage/unresolvedTargets").forEach(target -> {
            if (target.get("bases").valueStream().map(JsonNode::asString).anyMatch(List.of("PARTNER_EVALUATION",
                    "LISTED_CAUSE", "RELATIONSHIP_CONDITION")::contains)) {
                assertTrue(withStatus.contains(target.get("subject").asString() + " "
                        + target.at("/node/id").asString()));
            }
        });
        for (JsonNode alternative : response.at("/coverage/alternatives")) {
            alternative.get("coveringEdges").forEach(edge -> assertTrue(outstanding.contains(
                    edge.get("subject").asString() + " " + edge.get("edgeId").asString())));
        }
    }

    /** REST API contract 7.4 and 7.9. */
    private static void assertCards(JsonNode response) {
        for (JsonNode candidate : response.get("candidates")) {
            boolean group1 = candidate.get("category").asString().startsWith("GROUP_1");
            assertTrue(group1 || candidate.get("sourceSummaries").isEmpty()
                    && candidate.get("unevaluatedConnectedCauses").isEmpty());
            for (JsonNode summary : candidate.get("sourceSummaries")) {
                assertFalse(summary.get("passages").isEmpty());
                summary.get("passages").forEach(passage -> {
                    JsonNode edge = response.get("graphEdges").valueStream()
                            .filter(item -> item.get("id").equals(passage.get("edgeId"))).findFirst().orElseThrow();
                    assertTrue(edge.get("evidence").has(passage.get("evidenceIndex").asInt()));
                    assertTrue(edge.get("shortDescription").isString());
                });
            }
            candidate.get("unevaluatedConnectedCauses").forEach(entry -> assertFalse(entry.get("causes").isEmpty()));
        }
        response.get("graphEdges").forEach(edge -> {
            boolean supporting = List.of("supports", "indicates").contains(edge.get("type").asString().toLowerCase());
            JsonNode text = edge.get("shortDescription");
            assertTrue(supporting || text.isNull());
            if (text.isString()) {
                assertTrue(edge.get("description").asString().startsWith(text.asString()));
                assertFalse(text.asString().contains("Reasoning contribution:"));
            }
        });
    }

    /** Every edge is either reached or unreached for each subject, never both. */
    private static void assertEdgePartition(JsonNode response) {
        assertEquals(List.of("PARTNER_ONE", "PARTNER_TWO", "COUPLE"),
                texts(response.at("/relationships/notReached"), "subject"));
        for (JsonNode entry : response.at("/relationships/notReached")) {
            Set<String> all = new HashSet<>();
            entry.get("edgeIds").forEach(edge -> assertTrue(all.add(edge.asString())));
            Set<String> reached = new HashSet<>();
            for (JsonNode trace : response.at("/relationships/reached")) {
                if (trace.get("subject").equals(entry.get("subject"))) {
                    reached.add(trace.get("edgeId").asString());
                    assertTrue(trace.get("outcome").isString());
                    assertFalse(trace.get("processingStatus").asString().equals("NOT_REACHED_OR_NOT_RELEVANT"));
                }
            }
            reached.forEach(edge -> assertTrue(all.add(edge), edge + " is both reached and unreached"));
            assertEquals(59, all.size());
        }
    }

    private static void check(JsonNode node, Set<String> traces, Set<String> groups, Set<String> inputs,
            Set<String> referencedEdges) {
        if (node.isArray()) {
            node.forEach(item -> check(item, traces, groups, inputs, referencedEdges));
        }
        for (Map.Entry<String, JsonNode> property : node.isObject() ? node.properties()
                : Set.<Map.Entry<String, JsonNode>>of()) {
            if (property.getKey().equals("input")) continue;
            for (JsonNode id : property.getValue().isArray() ? property.getValue() : List.of(property.getValue())) {
                if (!id.isString()) continue;
                if (TRACE_PROPERTIES.contains(property.getKey())) assertTrue(traces.contains(id.asString()));
                if (property.getKey().startsWith("logicalGroupTraceId"))
                    assertTrue(groups.contains(id.asString()));
                if (INPUT_PROPERTIES.contains(property.getKey())) assertTrue(inputs.contains(id.asString()));
                if (EDGE_PROPERTIES.contains(property.getKey())) referencedEdges.add(id.asString());
            }
            check(property.getValue(), traces, groups, inputs, referencedEdges);
        }
    }

    /** Compares with an abridged example: same properties, equal values, array items may be left out. */
    static void assertContains(JsonNode expected, JsonNode actual, String path) {
        String mismatch = mismatch(expected, actual, path);
        assertTrue(mismatch == null, mismatch);
    }

    private static String mismatch(JsonNode expected, JsonNode actual, String path) {
        assertNotNull(actual, path);
        if (expected.isObject()) {
            Set<String> names = new TreeSet<>(expected.propertyNames());
            if (!actual.isObject() || !names.equals(new TreeSet<>(actual.propertyNames()))) {
                return path + ": properties differ: " + actual;
            }
            for (String name : names) {
                String mismatch = mismatch(expected.get(name), actual.get(name), path + "/" + name);
                if (mismatch != null) return mismatch;
            }
            return null;
        }
        if (expected.isArray()) {
            if (expected.isEmpty() && !actual.isEmpty()) return path + ": expected [] but was " + actual;
            int next = 0;
            for (JsonNode item : expected) {
                String first = path + ": expected items are missing";
                String mismatch = first;
                while (mismatch != null && next < actual.size()) {
                    mismatch = mismatch(item, actual.get(next), path + "/" + next);
                    if (next++ == 0) first = mismatch;
                }
                if (mismatch != null) return mismatch.equals(first) ? first : first + " ... " + mismatch;
            }
            return null;
        }
        return expected.equals(actual) ? null : path + ": expected " + expected + " but was " + actual;
    }

    static List<String> texts(JsonNode array, String property) {
        return array.valueStream().map(item -> item.get(property).asString()).toList();
    }

    private static Set<String> unique(List<String> values) {
        Set<String> set = new HashSet<>(values);
        assertEquals(values.size(), set.size());
        return set;
    }
}
