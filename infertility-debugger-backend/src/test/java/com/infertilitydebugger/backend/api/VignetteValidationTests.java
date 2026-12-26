package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static com.infertilitydebugger.backend.api.ResponseAssertions.assertConsistent;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * The seven assignment vignettes and the three result scenarios, over HTTP (TASK-064). The expected results in
 * {@code vignette-validation/expected-results.json} were written by hand from Frontend Specification 44.4, the
 * amendment of 2026-12-26 and the Stage 1 proposal, before the first run. They are never recorded from a response.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VignetteValidationTests {
    private static final ArrayNode STATES = (ArrayNode) RegressionBaseline.read(
            Path.of("src", "test", "resources", "vignette-validation", "expected-results.json"));
    /** SHA-256 of the seven stored requests as the application loads them. The classifications are not part of them. */
    private static final List<String> AS_LOADED = List.of(
            "b09460c7234028e5b9ce1034aab499b44ff55c3f51bed01914f5dd23ce1f8ce2",
            "5a459fc12c21a25f31b6a60e4f41378716c3c45c9995e26b5420211ea01ff503",
            "50cffd836a96280bf84d0949831d9e062502a44efa2dbc996f84442d2e8dc7e0",
            "0065fefc96a924fe6c5a8fe930393cd52ef52457c1b47c21954bc545d35f876e",
            "224625b1682d86af7621ce0842e264f14c22f56b20cd7958c8e100cea363fb18",
            "3e4b68e2eba32c64339816c3c67ff011b164895bca43c90ea25d8c33ccd830df",
            "3e6643d3a906e808884c002787205b0ffe5b0055d4c02f2fb9dddc5c036f22cd");
    private static final String FSH_RAISED = classified("fsh", "lab.fsh_result", "RAISED");

    @LocalServerPort
    private int port;

    @TestFactory
    Stream<DynamicTest> everyStateGivesTheExpectedResult() {
        return STATES.valueStream().map(state -> DynamicTest.dynamicTest(state.get("state").asString(), () -> {
            ObjectNode expected = (ObjectNode) state.get("expected").deepCopy();
            if (state.has("openConflict")) {
                // Two approved texts disagree. The expectation stays; the test fails as soon as either side changes.
                JsonNode other = state.at("/openConflict/byTheAmendment");
                assertNotEquals(expected.get("investigations"), other.get("investigations"));
                expected.setAll((ObjectNode) other);
            }
            ObjectNode actual = summary(assess(request(state)));
            JsonNode mainPassages = expected.remove("sources");
            JsonNode cited = actual.remove("sources");
            assertEquals(expected.toPrettyString(), actual.toPrettyString());
            // The expectation names one main passage of each suggestion. The response can cite more.
            assertEquals(Set.copyOf(mainPassages.propertyNames()), Set.copyOf(cited.propertyNames()));
            for (String investigation : mainPassages.propertyNames()) {
                assertTrue(List.of(cited.get(investigation).asString().split("; "))
                        .contains(mainPassages.get(investigation).asString()), investigation);
            }
        }));
    }

    @Test
    void onlyOneStateHasAnOpenConflictBetweenApprovedTexts() {
        assertEquals(List.of("C6: vignette 3 without the prolactin result"), STATES.valueStream()
                .filter(state -> state.has("openConflict")).map(state -> state.get("state").asString()).toList());
    }

    @Test
    void theVignetteRecordsAreTheOriginalOnes() throws Exception {
        for (int number = 1; number <= 7; number++) {
            byte[] text = RegressionBaseline.stored("interface-vignette-" + number).get("request").toString()
                    .getBytes(StandardCharsets.UTF_8);
            assertEquals(AS_LOADED.get(number - 1), HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(text)), "vignette " + number);
        }
    }

    /** Every step sends the whole case. The answer is the one of the same case sent for the first time. */
    @Test
    void noStepOfAScenarioLeavesATrace() {
        for (String scenario : List.of("Tubes: ", "Semen: ", "TSH: ")) {
            List<JsonNode> steps = STATES.valueStream()
                    .filter(state -> state.get("state").asString().startsWith(scenario)).toList();
            assertTrue(steps.size() >= 3);
            ObjectNode original = (ObjectNode) RegressionBaseline.stored(steps.getFirst().get("case").asString())
                    .get("request");
            JsonNode before = assess(original);
            List<JsonNode> first = steps.stream().map(step -> assess(request(step))).toList();
            for (int index = steps.size() - 1; index >= 0; index--) {
                JsonNode step = steps.get(index);
                assertEquals(first.get(index), assess(request(step)), step.get("state").asString());
            }
            // The doctor returns to the original records.
            assertEquals(before, assess(original));
        }
    }

    /** A suggestion helps only if it says why, for whom, and where the source can be checked. */
    @Test
    void everySuggestionNamesItsReasonAndAPassage() {
        for (JsonNode state : STATES) {
            JsonNode response = assess(request(state));
            for (JsonNode investigation : response.get("investigations")) {
                for (JsonNode target : investigation.get("targets")) {
                    if (!target.get("status").asString().equals("OUTSTANDING")) continue;
                    assertFalse(target.get("reasons").isEmpty());
                    assertFalse(target.get("relevance").isEmpty());
                    JsonNode evidence = edge(response, target.get("edgeId").asString()).get("evidence");
                    assertTrue(evidence.valueStream().allMatch(source ->
                            source.get("status").asString().equals("VERIFIED")
                            && !source.get("locator").asString().isBlank()
                            && !source.get("passageSummary").asString().isBlank()));
                }
            }
            // No rank, and unexplained infertility is never more than an unresolved question.
            response.get("candidates").valueStream()
                    .filter(candidate -> candidate.at("/node/id").asString().equals("UNEXPLAINED_INFERTILITY"))
                    .forEach(candidate -> assertEquals("GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION false",
                            candidate.get("category").asString() + " " + candidate.get("toConsider").asString()));
        }
    }

    /** The age selects the PCOS criterion and nothing else. It is no laboratory result. */
    @Test
    void theAgeIsNeverTreatedAsAResult() {
        for (int number = 1; number <= 7; number++) {
            JsonNode original = RegressionBaseline.stored("interface-vignette-" + number).get("request");
            JsonNode response = assess(original);
            JsonNode use = response.get("inputs").valueStream()
                    .filter(item -> item.at("/input/concept").asString().equals("person.age"))
                    .findFirst().orElseThrow();
            assertTrue(use.get("rangeComparison").isNull());
            assertEquals("[]", use.get("reachedEdgeIds").toString());
            assertEquals("UNMAPPED", use.at("/mapping/status").asString());

            ObjectNode changed = (ObjectNode) original.deepCopy();
            ObjectNode age = (ObjectNode) changed.at("/partnerOne/inputs").valueStream()
                    .filter(item -> item.get("concept").asString().equals("person.age")).findFirst().orElseThrow();
            age.remove("valueAsRecorded");
            age.put("value", 44).put("unit", "years");
            age.putObject("referenceRange").put("low", 18).put("high", 30).put("unit", "years");
            JsonNode other = assess(changed);
            for (String part : response.propertyNames()) {
                if (!List.of("inputs", "validationIssues").contains(part)) {
                    assertEquals(response.get(part), other.get(part), "vignette " + number + " " + part);
                }
            }
        }
    }

    /** The five known limitations: nothing is claimed that this version cannot do. */
    @Test
    void theKnownLimitationsStayClosed() {
        String pain = dysmenorrhea("pain", "POSITIVE", ONE);
        // 1. Hirsutism alone does not lead to 17-hydroxyprogesterone.
        JsonNode hirsutism = assess(caseOf(input("h", "symptom.hirsutism", "POSITIVE", ONE)));
        assertFalse(texts(hirsutism, "investigations").contains("HYDROXYPROGESTERONE_MEASUREMENT"));
        // 2. A raised 17-hydroxyprogesterone gives no finding and no cause.
        JsonNode raised = assess(caseOf(input("o", "investigation.hydroxyprogesterone_measurement", "POSITIVE", ONE,
                "\"value\":\"raised\"")));
        assertEquals("[]", summary(raised).get("supported").toString());
        assertEquals("[]", summary(raised).get("toConsider").toString());
        // 3. Raised FSH with absent periods does not lead to premature ovarian insufficiency.
        JsonNode insufficiency = summary(assess(caseOf(FSH_RAISED, menstrual("m", "AMENORRHEA", ONE))));
        assertEquals("[]", insufficiency.get("supported").toString());
        assertEquals("[\"PCOS of PARTNER_ONE: E016\"]", insufficiency.get("toConsider").toString());
        // 4. Endometriosis seen on ultrasound gives no finding.
        JsonNode seen = assess(caseOf(input("u", "investigation.pelvic_ultrasound", "POSITIVE", ONE,
                "\"value\":\"endometrioma\"")));
        assertEquals("[]", summary(seen).get("supported").toString());
        assertEquals("[]", summary(seen).get("toConsider").toString());
        assertTrue(summary(assess(caseOf(pain))).get("supported").toString().contains("ENDOMETRIOSIS"));
        // 5. Free T4 is not in the graph.
        JsonNode freeT4 = assess(caseOf(input("t4", "lab.free_t4_result", "POSITIVE", ONE,
                "\"value\":{\"classification\":\"LOW\"}")));
        assertEquals("OUT_OF_CONTRACT", freeT4.at("/inputs/0/mapping/status").asString());
        assertEquals("[]", freeT4.get("candidates").toString());
    }

    private static List<String> texts(JsonNode response, String part) {
        return response.get(part).valueStream().map(item -> item.at("/node/id").asString()).toList();
    }

    private static String classified(String id, String concept, String classification) {
        return input(id, concept, "POSITIVE", ONE, "\"value\":{\"classification\":\"" + classification + "\"}");
    }

    private JsonNode assess(JsonNode request) {
        return assess(request.toString());
    }

    private JsonNode assess(String request) {
        JsonNode response = new ApiClient(port).assess(request);
        assertConsistent(response);
        return response;
    }

    /** The stored records, changed only as the state names. A classification is the doctor's answer. */
    private static ObjectNode request(JsonNode state) {
        ObjectNode request = (ObjectNode) RegressionBaseline.stored(state.get("case").asString())
                .get("request").deepCopy();
        int added = 0;
        for (JsonNode change : state.get("changes")) {
            if (change.has("add")) {
                ObjectNode record = (ObjectNode) change.get("add").deepCopy();
                String subject = record.remove("subject").asString();
                record.put("id", "added-" + ++added);
                record.putObject("attribution").put("subject", subject);
                record.putObject("provenance").put("origin", "CLINICIAN_OBSERVED");
                records(request, subject.equals(ONE) ? "partnerOne" : "partnerTwo").add(record);
                continue;
            }
            String concept = change.get(change.has("remove") ? "remove" : "classify").asString();
            int changed = 0;
            for (String partner : List.of("partnerOne", "partnerTwo")) {
                ArrayNode records = records(request, partner);
                for (int index = records.size() - 1; index >= 0; index--) {
                    ObjectNode record = (ObjectNode) records.get(index);
                    if (!record.get("concept").asString().equals(concept)) continue;
                    changed++;
                    if (change.has("remove")) {
                        records.remove(index);
                    } else {
                        JsonNode value = record.get("value");
                        ObjectNode object = value.isObject() ? (ObjectNode) value
                                : record.putObject("value").put("reportedDetails", value.asString());
                        object.put("classification", change.get("as").asString());
                    }
                }
            }
            assertEquals(1, changed, concept);
        }
        return request;
    }

    private static ArrayNode records(ObjectNode request, String partner) {
        return (ArrayNode) request.at("/" + partner + "/inputs");
    }

    /** The parts of the response that a doctor acts on, in the form of the expected results. It decides nothing. */
    private static ObjectNode summary(JsonNode response) {
        List<String> supported = new ArrayList<>();
        List<String> toConsider = new ArrayList<>();
        List<String> notYetEvaluated = new ArrayList<>();
        List<String> notFitting = new ArrayList<>();
        String criterion = null;
        for (JsonNode candidate : response.get("candidates")) {
            String cause = candidate.at("/node/id").asString();
            boolean group1 = candidate.get("category").asString().startsWith("GROUP_1");
            if (candidate.get("category").asString().startsWith("GROUP_2") && !candidate.get("toConsider").asBoolean()
                    && !cause.equals("UNEXPLAINED_INFERTILITY")) {
                notYetEvaluated.add(cause);
            }
            for (String partner : List.of(ONE, TWO)) {
                List<String> support = basis(response, candidate, "support", partner);
                List<String> consideration = basis(response, candidate, "consideration", partner);
                if (group1 && !support.isEmpty()) supported.add(line(cause, partner, support));
                if (candidate.get("toConsider").asBoolean()) {
                    List<String> basis = new ArrayList<>(consideration);
                    if (partner.equals(ONE) && !candidate.get("criterion").isNull()) {
                        basis.addAll(present(response, candidate));
                    }
                    if (!basis.isEmpty()) toConsider.add(line(cause, partner, basis));
                }
            }
            candidate.get("notFitting").forEach(result -> notFitting.add(cause + ": " + result.get("edgeId").asString()
                    + " " + concepts(response, result.get("inputIds"))));
            JsonNode counted = candidate.get("criterion");
            if (!counted.isNull() && (group1 || candidate.get("toConsider").asBoolean())) {
                criterion = counted.get("ageGroup").asString() + ", " + counted.get("requiredCount").asInt()
                        + " required; present " + members(counted, "present") + "; open " + members(counted, "open")
                        + "; absent " + members(counted, "absent") + "; not counted " + members(counted, "notCounted");
            }
        }
        List<String> investigations = new ArrayList<>();
        TreeMap<String, String> sources = new TreeMap<>();
        for (JsonNode entry : response.get("investigations")) {
            for (JsonNode target : entry.get("targets")) {
                String id = entry.at("/node/id").asString();
                String line = id + " for " + target.get("targetNodeId").asString() + " of "
                        + entry.get("subject").asString() + ": " + target.get("status").asString()
                        + (target.get("reasons").isEmpty() ? "" : " [" + joined(target.get("reasons")) + "]") + " by "
                        + String.join(", ", target.get("relevance").valueStream()
                                .map(relevance -> relevance.get("rule").asString()).distinct().sorted().toList());
                JsonNode withheld = target.get("withheld");
                if (!withheld.isNull()) {
                    line += " because of " + concepts(response, withheld.get("inputIds")) + " ("
                            + withheld.get("sourceReference").asString() + " "
                            + page(withheld.get("locator").asString()) + ")";
                }
                investigations.add(line);
                if (target.get("status").asString().equals("OUTSTANDING")) {
                    sources.put(id, passages(response, target));
                }
            }
        }
        ObjectNode summary = ApiJson.MAPPER.createObjectNode();
        put(summary, "supported", supported);
        put(summary, "toConsider", toConsider);
        put(summary, "notYetEvaluated", notYetEvaluated);
        summary.put("pcosCriterion", criterion);
        put(summary, "notFitting", notFitting);
        put(summary, "investigations", investigations);
        ObjectNode cited = summary.putObject("sources");
        sources.forEach(cited::put);
        put(summary, "missingClassifications", response.get("missingClassifications").valueStream()
                .map(entry -> concept(response, entry.get("inputId").asString()) + ": " + String.join(", ",
                        Stream.of("causes", "findings").flatMap(part -> entry.get(part).valueStream())
                                .map(node -> node.get("id").asString()).toList())).toList());
        put(summary, "workupWithoutRecord", response.get("workupWithoutRecord").valueStream()
                .map(part -> part.at("/node/id").asString() + " of " + part.get("subject").asString()).toList());
        put(summary, "guidelineNotes", ResponseAssertions.texts(response.get("guidelineNotes"), "id"));
        return summary;
    }

    private static String line(String cause, String partner, List<String> basis) {
        return cause + " of " + partner + ": " + String.join(", ", basis.stream().distinct().sorted().toList());
    }

    private static List<String> basis(JsonNode response, JsonNode candidate, String part, String partner) {
        List<String> edges = new ArrayList<>();
        for (JsonNode result : candidate.get(part)) {
            if (!result.get("subject").asString().equals(partner)) continue;
            if (result.get("edgeId").isNull()) {
                edges.addAll(present(response, candidate));
            } else {
                edges.add(result.get("edgeId").asString());
            }
        }
        return edges;
    }

    /** The satisfied relationships behind the present features of a counted criterion. */
    private static List<String> present(JsonNode response, JsonNode candidate) {
        List<String> edges = new ArrayList<>();
        for (JsonNode feature : candidate.at("/criterion/present")) {
            response.get("logicalGroups").valueStream().filter(group -> group.get("groupId").equals(feature))
                    .flatMap(group -> group.get("members").valueStream())
                    .filter(member -> member.get("outcome").asString().equals("SATISFIED"))
                    .forEach(member -> edges.add(member.get("memberId").asString()));
            if (feature.asString().startsWith("E")) edges.add(feature.asString());
        }
        return edges;
    }

    private static String passages(JsonNode response, JsonNode target) {
        List<String> edges = new ArrayList<>(List.of(target.get("edgeId").asString()));
        target.get("relevance").forEach(relevance -> relevance.get("edgeIds")
                .forEach(edge -> edges.add(edge.asString())));
        return String.join("; ", edges.stream().distinct()
                .flatMap(id -> edge(response, id).get("evidence").valueStream())
                .map(source -> source.get("sourceId").asString() + " " + page(source.get("locator").asString()))
                .distinct().sorted().toList());
    }

    private static JsonNode edge(JsonNode response, String id) {
        return response.get("graphEdges").valueStream().filter(edge -> edge.get("id").asString().equals(id))
                .findFirst().orElseThrow();
    }

    private static String page(String locator) {
        return locator.split("[,;]")[0];
    }

    private static String members(JsonNode criterion, String part) {
        return criterion.get(part).isEmpty() ? "-" : joined(criterion.get(part));
    }

    private static String joined(JsonNode values) {
        return String.join(", ", values.valueStream().map(JsonNode::asString).toList());
    }

    private static String concepts(JsonNode response, JsonNode inputIds) {
        return String.join(", ", inputIds.valueStream().map(id -> concept(response, id.asString())).toList());
    }

    private static String concept(JsonNode response, String inputId) {
        return response.get("inputs").valueStream().map(use -> use.get("input"))
                .filter(input -> input.get("id").asString().equals(inputId)).findFirst().orElseThrow()
                .get("concept").asString();
    }

    private static void put(ObjectNode summary, String name, List<String> values) {
        ArrayNode array = summary.putArray(name);
        values.stream().sorted().forEach(array::add);
    }
}
