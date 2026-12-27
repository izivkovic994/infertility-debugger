package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Keeps the results of version 0.1.0 while Proposals A and B are implemented (TASK-041). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class RegressionBaselineTests {
    private static final Path PROJECT = Path.of("..");

    private static final List<String> INTERFACE = List.of("vignette-1", "vignette-2", "vignette-3", "vignette-4",
            "vignette-5", "vignette-6", "vignette-7", "vignette-1-unclassified",
            "vignette-1-testosterone-unclassified", "vignette-4-semen-applicable",
            "vignette-5-tubal-applicable", "vignette-7-ultrasound-applicable", "vignette-7-ultrasound-unknown",
            "vignette-7-both-applicable", "pain-absent", "pain-conflicting", "states-without-finding",
            "prolactin-with-range", "both-partners", "empty").stream().map(name -> "interface-" + name).toList();
    /** The records of a vignette with the "unknown" entries that the prepared requests had before TASK-071. */
    private static final List<String> PREPARED = IntStream.rangeClosed(1, 7)
            .mapToObj(number -> "prepared-vignette-" + number).toList();
    private static final List<String> SCENARIOS = Stream.concat(INTERFACE.stream(), PREPARED.stream()).toList();

    /** The approved semen analysis situation that each additional case represents. */
    private static final Map<String, Integer> SEMEN = Map.of(
            "semen-performed-and-not-performed", 1,
            "semen-applicable-and-not-applicable", 1,
            "semen-performed-and-not-applicable", 1,
            "semen-positive-performance-unknown", 2,
            "semen-negative-performance-unknown", 2,
            "semen-value-with-unknown-state", 3,
            "semen-performed-at-only", 4);

    /** SHA-256 with normalized line ends. The graph is version 3.0.0. No implementation task may change these files. */
    private static final Map<String, String> PROTECTED = Map.of(
            "fertility-knowledge-graph/fertility-knowledge-graph.json",
            "f4e18423b222db0ab236d51141de7580969bcf7aba6a6575acddc27efedfdf1a",
            "fertility-knowledge-graph/data/graph.schema.json",
            "31e7357fa06ad5cabe64358511cb9b85cd4ce99861d57e2ea6e8171d8940e950",
            "fertility-knowledge-graph/data/sources.json",
            "943eb159ffafeaae01dc1b7f24ecf9c550c5d376cdcb851b95e5c5e4b71e3fe7",
            vignetteFile(1), "21d8c8b2778b2a61ec5737ea5a04e775a5a27ce4d071a651f9f650de87ebd620",
            vignetteFile(2), "2e8e60c57de49d82d2ca25137aea3b941983c9f555ec2296bc173e675dd75867",
            vignetteFile(3), "8dca7f3330b6fab9b416948ee9d58a97a9c17a14bd9176bdff8eeec17278c58f",
            vignetteFile(4), "4e1c404f64af7464b31d87675e887e486b4957f00c53bb5648eaeaab4222c6b6",
            vignetteFile(5), "cec48783e2471f083f14dec60698aa0c7a589ba5d85f4ee1d3f91dda2c94a900",
            vignetteFile(6), "8c13d324d920423fb1a6b14c97cae9c5f3d8d7d582013fed1126cbc64d9a2b04",
            vignetteFile(7), "49c6915eeb0f2e264bbeab4ab7e9e7cec94f23a4da690a8c03b110594110dc45");

    @LocalServerPort
    private int port;

    @TestFactory
    Stream<DynamicTest> theBackendGivesTheStoredResult() {
        return allCases().map(name -> DynamicTest.dynamicTest(name, () -> {
            JsonNode stored = RegressionBaseline.stored(name);
            JsonNode actual = new ApiClient(port).assess(stored.get("request").toString());
            assertUnchanged(name, stored.get("response"), actual);
        }));
    }

    @Test
    void exactlyThe27ScenariosAndTheSemenAnalysisCasesAreStored() throws IOException {
        assertEquals(20, INTERFACE.size());
        assertEquals(27, SCENARIOS.size());
        TreeSet<String> expected = new TreeSet<>(allCases().toList());
        try (Stream<Path> files = Files.list(RegressionBaseline.FOLDER.resolve("cases"))) {
            assertEquals(expected, new TreeSet<>(files
                    .map(file -> file.getFileName().toString().replaceFirst("\\.json$", "")).toList()));
        }
        assertEquals(expected, new TreeSet<>(RegressionBaseline.APPROVED.get("cases").propertyNames()));
    }

    @Test
    void theGraphAndThePreparedVignettesAreTheOriginalOnes() throws Exception {
        for (Map.Entry<String, String> file : PROTECTED.entrySet()) {
            String text = Files.readString(PROJECT.resolve(file.getKey())).replace("\r\n", "\n");
            assertEquals(file.getValue(), HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(text.getBytes(StandardCharsets.UTF_8))), file.getKey());
        }
        for (int number = 1; number <= 7; number++) {
            assertEquals(RegressionBaseline.read(PROJECT.resolve(vignetteFile(number))).toString(),
                    RegressionBaseline.stored("interface-vignette-" + number).get("request").toString());
        }
    }

    /** No other open question may change, and none of the 27 scenarios needs an exemption. */
    @Test
    void onlyTheFourApprovedSituationsMayChangeAnOpenQuestion() {
        JsonNode approved = RegressionBaseline.APPROVED;
        Map<Integer, String> situations = new TreeMap<>();
        approved.get("semenAnalysisSituations").forEach(item -> situations.put(item.get("situation").asInt(),
                item.get("before").asString() + " " + item.get("after").asString()));
        assertEquals(Map.of(1, "CLOSED OPEN", 2, "CLOSED OPEN", 3, "OPEN CLOSED", 4, "OPEN CLOSED"), situations);

        SCENARIOS.forEach(name -> assertEquals(List.of("investigationsAfter"),
                List.copyOf(approved.get("cases").get(name).propertyNames()), name));
        SEMEN.forEach((name, situation) -> {
            JsonNode change = approved.get("cases").get(name);
            assertEquals(situation, change.get("semenAnalysisSituation").asInt(), name);
            JsonNode before = RegressionBaseline.stored(name).at("/response/coverage/unresolvedTargets");
            JsonNode after = change.get("unresolvedTargetsAfter");
            assertEquals(situations.get(situation), openness(before) + " " + openness(after), name);
            assertEquals(withoutSemenQuestion(before), withoutSemenQuestion(after), name);
            assertFalse(withoutSemenQuestion(before).isEmpty(), "another open question must stay");
        });
    }

    @Test
    void onlyThePropertiesOfTheApprovedContractMayBeAdded() {
        assertEquals(List.of("/causeCoverage", "/investigationRecordConflicts", "/candidates/*/sourceSummaries",
                "/candidates/*/unevaluatedConnectedCauses", "/graphEdges/*/shortDescription", "/missingClassifications",
                "/workupWithoutRecord", "/guidelineNotes", "/inputs/*/rangeComparison", "/candidates/*/toConsider",
                "/candidates/*/consideration", "/candidates/*/criterion", "/candidates/*/notFitting",
                "/logicalGroups/*/requiredCount", "/logicalGroups/*/members/*/refType",
                "/logicalGroups/*/members/*/countsAs"),
                ResponseAssertions.texts(RegressionBaseline.APPROVED.get("newProperties"), "path"));
    }

    @TestFactory
    Stream<DynamicTest> theApprovedResponseIsAcceptedInFull() {
        return allCases().map(name -> DynamicTest.dynamicTest(name, () ->
                assertUnchanged(name, stored(name), amended(name))));
    }

    @Test
    void anApprovedDifferenceThatDoesNotOccurFails() {
        for (String name : SEMEN.keySet()) {
            ObjectNode response = amended(name);
            object(response, "/coverage").set("unresolvedTargets", stored(name).at("/coverage/unresolvedTargets"));
            assertDetected(name, response, "/coverage/unresolvedTargets");
        }
        String name = "interface-vignette-7-both-applicable";
        for (String property : List.of("/causeCoverage", "/investigationRecordConflicts",
                "/candidates/0/sourceSummaries", "/candidates/0/unevaluatedConnectedCauses",
                "/graphEdges/0/shortDescription", "/missingClassifications", "/workupWithoutRecord",
                "/guidelineNotes", "/inputs/0/rangeComparison", "/candidates/0/toConsider",
                "/candidates/0/consideration", "/candidates/0/criterion", "/candidates/0/notFitting")) {
            ObjectNode response = amended(name);
            int end = property.lastIndexOf('/');
            object(response, property.substring(0, end)).remove(property.substring(end + 1));
            assertDetected(name, response, property.startsWith("/graphEdges") ? "/graphEdges" : property);
        }
        ObjectNode response = amended(name);
        response.set("investigations", stored(name).get("investigations"));
        assertDetected(name, response, "/investigations");
    }

    @Test
    void anApprovedDifferenceBeforeTheNewResponseFormatFails() {
        SEMEN.keySet().forEach(name -> {
            ObjectNode response = stored(name);
            object(response, "/coverage").set("unresolvedTargets",
                    RegressionBaseline.APPROVED.get("cases").get(name).get("unresolvedTargetsAfter"));
            assertDetected(name, response, "/coverage/unresolvedTargets");
        });
    }

    /** Each protected part, altered in the original and in the amended response. */
    @TestFactory
    Stream<DynamicTest> aDeliberateChangeIsDetected() {
        String two = "interface-vignette-2";
        String seven = "interface-vignette-7-both-applicable";
        return Stream.of(
                change("candidate group", seven, "/candidates/0/category",
                        response -> object(response, "/candidates/0").put("category", "CONTEXTUAL")),
                change("candidate order", two, "/candidates/0", response -> swap(response, "/candidates")),
                change("candidate removed", seven, "/candidates", response -> array(response, "/candidates").remove(1)),
                change("support removed", seven, "/candidates/0/support",
                        response -> array(response, "/candidates/0/support").remove(0)),
                change("support from another input", seven, "/candidates/0/support/0/originalInputIds/0",
                        response -> array(response, "/candidates/0/support/0/originalInputIds").set(0, "r1")),
                change("reasoning", seven, "/candidates/0/reasoning",
                        response -> array(response, "/candidates/0/reasoning/0/traceIds").remove(0)),
                change("relationship outcome", seven, "/relationships/reached/0/outcome",
                        response -> object(response, "/relationships/reached/0").put("outcome", "NOT_SATISFIED")),
                change("relationship no longer reached", seven, "/relationships/reached",
                        response -> array(response, "/relationships/reached").remove(0)),
                change("logical group outcome", "prepared-vignette-1", "/logicalGroups/0/outcome",
                        response -> object(response, "/logicalGroups/0").put("outcome", "INDETERMINATE")),
                change("evidence passage", seven, "/graphEdges/0/evidence/0/passageSummary",
                        response -> object(response, "/graphEdges/0/evidence/0").put("passageSummary", "Changed")),
                change("evidence removed", seven, "/graphEdges/0/evidence",
                        response -> array(response, "/graphEdges/0/evidence").remove(0)),
                change("cited edge removed", seven, "/graphEdges",
                        response -> array(response, "/graphEdges").remove(0)),
                change("cited edge without a reference", "interface-empty", "/graphEdges", response -> array(response,
                        "/graphEdges").addObject().put("id", "E001").put("shortDescription", "x")),
                change("input state", seven, "/inputs/2/input/state",
                        response -> object(response, "/inputs/2/input").put("state", "NEGATIVE")),
                change("input value", seven, "/inputs/2/input/value",
                        response -> object(response, "/inputs/2/input").put("value", "mild")),
                change("unanswered fact filled in", seven, "/inputs", response -> object(response,
                        "/inputs/0/input").putObject("investigationLifecycle").put("performance", "PERFORMED")),
                change("validation issue", seven, "/validationIssues",
                        response -> array(response, "/validationIssues").remove(0)),
                change("open question closed", seven, "/coverage/unresolvedTargets",
                        response -> array(response, "/coverage/unresolvedTargets").remove(2)),
                change("open question opened", "interface-empty", "/coverage/unresolvedTargets",
                        response -> array(response, "/coverage/unresolvedTargets").add(
                                stored(seven).at("/coverage/unresolvedTargets/2"))),
                change("basis of an open question", seven, "/coverage/unresolvedTargets/0/bases",
                        response -> array(response, "/coverage/unresolvedTargets/0/bases").add("GROUP_2_CANDIDATE")),
                // Until TASK-061 no stored case has a combination, so one that is not stored is added.
                change("coverage", seven, "/coverage/alternatives", response -> array(response,
                        "/coverage/alternatives").addObject().putArray("investigationIds").add("PELVIC_ULTRASOUND")),
                change("investigation removed", seven, "/investigations",
                        response -> array(response, "/investigations").remove(0)),
                change("unapproved property", seven, "/score", response -> response.put("score", 1)),
                change("unapproved candidate property", seven, "/candidates/0/rank",
                        response -> object(response, "/candidates/0").put("rank", 1)))
                .flatMap(stream -> stream);
    }

    @Test
    void aWrongInvestigationStatusOrReasonIsDetected() {
        String name = "interface-vignette-4";
        for (String property : List.of("status", "reasons")) {
            ObjectNode response = amended(name);
            ObjectNode target = object(response, "/investigations/0/targets/0");
            if (property.equals("status")) target.put("status", "OUTSTANDING");
            else target.putArray("reasons");
            assertDetected(name, response, "/investigations");
        }
    }

    /**
     * Alters every single value, removes every item and exchanges every two neighbors. The four responses
     * together contain every part. In the amended format the replaced investigations are left out.
     */
    @TestFactory
    Stream<DynamicTest> everySingleAlterationIsDetected() {
        return Stream.of("prepared-vignette-1", "interface-vignette-7-both-applicable", "interface-both-partners",
                "semen-value-with-unknown-state").flatMap(name -> Stream.of(false, true)
                .map(amended -> DynamicTest.dynamicTest(name + (amended ? ", amended" : ", original"), () -> {
                    JsonNode stored = stored(name);
                    ObjectNode response = amended ? amended(name) : stored(name);
                    int[] count = {0};
                    Runnable check = () -> {
                        count[0]++;
                        assertFalse(RegressionBaseline.differences(name, stored, response).isEmpty());
                    };
                    alterAll(amended ? withoutNewParts(stored) : stored, response, check);
                    assertTrue(count[0] > 20, "alterations: " + count[0]);
                    assertUnchanged(name, stored, response);
                })));
    }

    /** The same through the running backend: other input data must not pass as the stored case. */
    @Test
    void anAlteredRequestIsDetectedInTheInputsAndTheCandidates() {
        String name = "interface-vignette-7";
        JsonNode request = RegressionBaseline.stored(name).get("request");
        ObjectNode pain = (ObjectNode) request.at("/partnerOne/inputs").valueStream()
                .filter(input -> input.get("concept").asString().equals("symptom.dysmenorrhea")).findFirst().orElseThrow();
        pain.put("state", "UNKNOWN");
        List<String> differences = RegressionBaseline.differences(name, stored(name),
                new ApiClient(port).assess(request.toString()));
        for (String part : List.of("/inputs/", "/candidates/", "/relationships/")) {
            assertTrue(differences.stream().anyMatch(line -> line.startsWith(part)), part + " in " + differences);
        }
    }

    private static void alterAll(JsonNode original, JsonNode response, Runnable check) {
        if (response instanceof ObjectNode object) {
            for (String property : List.copyOf(original.propertyNames())) {
                JsonNode value = object.get(property);
                if (value.isContainer()) {
                    alterAll(original.get(property), value, check);
                } else {
                    object.put(property, value.asString("") + "x");
                    check.run();
                    object.set(property, value);
                }
            }
        } else if (response instanceof ArrayNode array) {
            // In the amended format the array of edges can be longer; the added ones come last here.
            for (int i = 0; i < original.size(); i++) {
                JsonNode item = array.get(i);
                array.remove(i);
                check.run();
                array.insert(i, item);
                if (i > 0 && !array.get(i - 1).equals(item)) {
                    array.set(i, array.get(i - 1));
                    array.set(i - 1, item);
                    check.run();
                    array.set(i - 1, array.get(i));
                    array.set(i, item);
                }
                if (item.isContainer()) {
                    alterAll(original.get(i), item, check);
                } else {
                    array.set(i, item.asString("") + "x");
                    check.run();
                    array.set(i, item);
                }
            }
        }
    }

    /** Open questions are covered too, except in the cases where the list itself is replaced. */
    private static JsonNode withoutNewParts(JsonNode stored) {
        ObjectNode copy = (ObjectNode) stored.deepCopy();
        copy.remove("investigations");
        String caseId = copy.get("caseId").asString();
        if (SEMEN.containsKey(caseId)) {
            object(copy, "/coverage").set("unresolvedTargets",
                    RegressionBaseline.APPROVED.get("cases").get(caseId).get("unresolvedTargetsAfter"));
        }
        return copy;
    }

    /** The stored response with every approved difference, as TASK-046 has to return it. */
    private static ObjectNode amended(String name) {
        ObjectNode response = stored(name);
        JsonNode approved = RegressionBaseline.APPROVED.get("cases").get(name);
        response.putObject("causeCoverage");
        response.putArray("investigationRecordConflicts");
        response.get("candidates").forEach(candidate -> {
            ((ObjectNode) candidate).putArray("sourceSummaries");
            ((ObjectNode) candidate).putArray("unevaluatedConnectedCauses");
            ((ObjectNode) candidate).put("toConsider", false).putNull("criterion").putArray("consideration");
            ((ObjectNode) candidate).putArray("notFitting");
        });
        for (String part : List.of("missingClassifications", "workupWithoutRecord", "guidelineNotes")) {
            response.putArray(part);
        }
        response.get("inputs").forEach(input -> ((ObjectNode) input).putNull("rangeComparison"));
        response.get("logicalGroups").forEach(group -> {
            ((ObjectNode) group).putNull("requiredCount");
            group.get("members").forEach(member ->
                    ((ObjectNode) member).put("refType", "EDGE").putNull("countsAs"));
        });
        if (approved.has("unresolvedTargetsAfter")) {
            object(response, "/coverage").set("unresolvedTargets", approved.get("unresolvedTargetsAfter").deepCopy());
        }
        ArrayNode investigations = response.putArray("investigations");
        ArrayNode edges = array(response, "/graphEdges");
        for (JsonNode status : approved.get("investigationsAfter")) {
            ObjectNode entry = investigations.addObject();
            entry.putObject("node").set("id", status.get("investigation"));
            entry.set("subject", status.get("subject"));
            ObjectNode target = entry.putArray("targets").addObject();
            target.set("targetNodeId", status.get("target"));
            for (String property : List.of("edgeId", "status", "reasons")) {
                target.set(property, status.get(property).deepCopy());
            }
            if (!ResponseAssertions.texts(edges, "id").contains(status.get("edgeId").asString())) {
                edges.addObject().set("id", status.get("edgeId"));
            }
        }
        edges.forEach(edge -> ((ObjectNode) edge).putNull("shortDescription"));
        return response;
    }

    private static Stream<DynamicTest> change(String title, String name, String place, Consumer<ObjectNode> change) {
        return Stream.of(false, true).map(amended -> DynamicTest.dynamicTest(
                title + (amended ? ", amended" : ", original"), () -> {
                    ObjectNode response = amended ? amended(name) : stored(name);
                    change.accept(response);
                    assertDetected(name, response, place);
                }));
    }

    private static void assertDetected(String name, JsonNode response, String place) {
        List<String> differences = RegressionBaseline.differences(name, stored(name), response);
        assertTrue(differences.stream().anyMatch(line -> line.startsWith(place)), place + " in " + differences);
    }

    private static void assertUnchanged(String name, JsonNode stored, JsonNode actual) {
        List<String> differences = RegressionBaseline.differences(name, stored, actual);
        assertEquals("", String.join("\n", differences), name);
    }

    private static Stream<String> allCases() {
        return Stream.concat(SCENARIOS.stream(), SEMEN.keySet().stream().sorted());
    }

    private static ObjectNode stored(String name) {
        return (ObjectNode) RegressionBaseline.stored(name).get("response");
    }

    private static ObjectNode object(JsonNode node, String path) {
        return (ObjectNode) node.at(path);
    }

    private static ArrayNode array(JsonNode node, String path) {
        return (ArrayNode) node.at(path);
    }

    private static void swap(JsonNode node, String path) {
        ArrayNode array = array(node, path);
        JsonNode first = array.get(0);
        assertNotEquals(first, array.get(1));
        array.set(0, array.get(1));
        array.set(1, first);
    }

    private static boolean isSemenQuestion(JsonNode target) {
        return target.at("/node/id").asString().equals("MALE_FACTOR_INFERTILITY")
                && target.get("subject").asString().equals("PARTNER_TWO")
                && target.get("bases").toString().equals("[\"PARTNER_EVALUATION\"]");
    }

    private static String openness(JsonNode targets) {
        return targets.valueStream().anyMatch(RegressionBaselineTests::isSemenQuestion) ? "OPEN" : "CLOSED";
    }

    private static List<JsonNode> withoutSemenQuestion(JsonNode targets) {
        return targets.valueStream().filter(target -> !isSemenQuestion(target)).toList();
    }

    private static String vignetteFile(int number) {
        return "app-specification/vignette-assessments/cases/vignette-" + number + ".json";
    }
}
