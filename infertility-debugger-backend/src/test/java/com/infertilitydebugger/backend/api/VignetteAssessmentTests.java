package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Records what the one generic engine concludes for the seven prepared cases, gaps included. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class VignetteAssessmentTests {
    private static final Path CASES = Path.of("..", "app-specification", "vignette-assessments", "cases");

    @LocalServerPort
    private int port;

    @Test
    void preparedVignettesKeepTheirSupportedCandidates() throws IOException {
        assertEquals(List.of("PCOS"), supported(1));
        // Absent periods are one PCOS feature, which is not enough to support it.
        assertEquals(List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA"), supported(2));
        assertEquals(List.of("HYPERPROLACTINEMIA"), supported(3));
        assertEquals(List.of("DIMINISHED_OVARIAN_RESERVE"), supported(4));
        assertEquals(List.of("TUBAL_FACTOR_INFERTILITY"), supported(5));
        assertEquals(List.of(), supported(6));
        assertEquals(List.of("ENDOMETRIOSIS"), supported(7));
    }

    /**
     * Written from the approved results in Frontend Specification 44.4. The stored cases hold her cycle pattern for
     * 1, 2 and 4 to 7. TASK-064 checks the vignettes completely.
     */
    @Test
    void everyRelevantInvestigationHasItsApprovedStatus() throws IOException {
        assertEquals(List.of("GONADOTROPIN_MEASUREMENT OUTSTANDING", "HYDROXYPROGESTERONE_MEASUREMENT OUTSTANDING",
                "PROLACTIN_MEASUREMENT OUTSTANDING", "THYROID_FUNCTION_ASSESSMENT OUTSTANDING"), statuses(1));
        assertEquals(List.of("ANDROGEN_ASSESSMENT WITHHELD", "GONADOTROPIN_MEASUREMENT RESULT_RECORDED",
                "PELVIC_ULTRASOUND WITHHELD", "PROLACTIN_MEASUREMENT RESULT_RECORDED",
                "THYROID_FUNCTION_ASSESSMENT RESULT_RECORDED"), statuses(2));
        assertEquals(List.of("THYROID_FUNCTION_ASSESSMENT OUTSTANDING"), statuses(3));
        assertEquals(List.of("OVARIAN_RESERVE_ASSESSMENT RESULT_RECORDED", "SEMEN_ANALYSIS OUTSTANDING"), statuses(4));
        assertEquals(List.of("TUBAL_PATENCY_ASSESSMENT OUTSTANDING"), statuses(5));
        assertEquals(List.of(), statuses(6));
        assertEquals(List.of("PELVIC_ULTRASOUND OUTSTANDING", "SEMEN_ANALYSIS OUTSTANDING"), statuses(7));
    }

    @Test
    void theSuggestionsAfterTheDoctorsClassificationAreTheApprovedOnes() throws IOException {
        ObjectNode request = (ObjectNode) JsonMapper.builder().build().readTree(body(3));
        ObjectNode periods = (ObjectNode) request.at("/partnerOne/inputs").valueStream()
                .filter(input -> input.get("concept").asString().equals("history.menstrual_pattern"))
                .findFirst().orElseThrow();
        periods.putObject("value").put("classification", "IRREGULAR");
        periods.set("classificationProvenance", periods.get("provenance").deepCopy());
        assertEquals(List.of("GONADOTROPIN_MEASUREMENT OUTSTANDING", "OVULATION_ASSESSMENT OUTSTANDING",
                "THYROID_FUNCTION_ASSESSMENT OUTSTANDING"), statuses(new ApiClient(port).assess(request.toString())));
    }

    @Test
    void theUntestedPartnerIsNamedAndNothingSuggestsAMaleFactor() throws IOException {
        for (int number : new int[] {4, 7}) {
            JsonNode suggestion = response(number).get("investigations").valueStream()
                    .filter(entry -> entry.at("/node/id").asString().equals("SEMEN_ANALYSIS")).findFirst().orElseThrow();
            assertEquals("PARTNER_TWO", suggestion.get("subject").asString());
            assertTrue(response(number).get("candidates").valueStream()
                    .filter(candidate -> candidate.at("/node/id").asString().equals("MALE_FACTOR_INFERTILITY"))
                    .allMatch(candidate -> candidate.get("category").asString().equals("CONTEXTUAL")));
        }
    }

    @Test
    void aClassifiedResultKeepsTheEnteredTextUnitRangeAndSeparateOrigin() throws IOException {
        ObjectNode request = (ObjectNode) JsonMapper.builder().build().readTree(body(1));
        ObjectNode result = (ObjectNode) request.at("/partnerOne/inputs").valueStream()
                .filter(input -> input.get("concept").asString().equals("lab.testosterone_result"))
                .findFirst().orElseThrow();
        result.putObject("value").put("reportedDetails", "5.20").put("classification", "RAISED");
        result.put("unit", "nmol/L");
        result.putObject("referenceRange").put("text", "as printed on the report");
        result.set("classificationProvenance", result.get("provenance").deepCopy());

        JsonNode returned = new ApiClient(port).assess(request.toString()).get("inputs").valueStream()
                .map(entry -> entry.get("input"))
                .filter(input -> input.get("id").equals(result.get("id"))).findFirst().orElseThrow();
        assertEquals("5.20", returned.at("/value/reportedDetails").asString());
        assertEquals("RAISED", returned.at("/value/classification").asString());
        assertEquals("nmol/L", returned.get("unit").asString());
        assertEquals("as printed on the report", returned.at("/referenceRange/text").asString());
        assertTrue(returned.get("classificationProvenance").isObject());
    }

    /** The seven cases with both partners exchanged: a direct request cannot obtain cross-partner conditions. */
    @TestFactory
    List<DynamicTest> exchangedPartnersNeverReceiveEachOthersConditions() {
        return IntStream.rangeClosed(1, 7).mapToObj(number -> DynamicTest.dynamicTest("vignette " + number, () -> {
            String exchanged = body(number).replace("\"partnerOne\"", "\"x\"").replace("\"partnerTwo\"", "\"partnerOne\"")
                    .replace("\"x\"", "\"partnerTwo\"").replace("PARTNER_ONE", "PARTNER_X")
                    .replace("PARTNER_TWO", "PARTNER_ONE").replace("PARTNER_X", "PARTNER_TWO");
            ObjectNode request = (ObjectNode) JsonMapper.builder().build().readTree(exchanged);
            ((ArrayNode) request.at("/partnerOne/inputs")).add(JsonMapper.builder().build().readTree(ApiFixtures.AGE));
            JsonNode response = new ApiClient(port).assess(request.toString());
            assertTrue(response.get("candidates").valueStream().map(item -> item.at("/node/id").asString())
                    .allMatch("HYPERPROLACTINEMIA"::equals));
            // Every case records how long the couple has tried, and his semen analysis is now recorded for her.
            assertEquals(List.of("PARTNER_TWO SEMEN_ANALYSIS OUTSTANDING"),
                    response.get("investigations").valueStream().map(item -> item.get("subject").asString() + " "
                            + item.at("/node/id").asString() + " " + item.at("/targets/0/status").asString()).toList());
            assertEquals(1, response.at("/coverage/alternatives").size());
            // Only the normal prolactin result of vignette 2 is evaluated for him, by E068, and it supports nothing.
            assertEquals(number == 2 ? List.of("E068") : List.of(), response.at("/relationships/reached").valueStream()
                    .filter(item -> item.get("outcome").asString().equals("NOT_SATISFIED"))
                    .map(item -> item.get("edgeId").asString()).toList());
            assertEquals(JsonMapper.builder().build().readTree(exchanged).at("/partnerTwo/inputs").size(),
                    response.get("inputs").valueStream().filter(item -> item.at("/input/attribution/subject")
                            .asString().equals("PARTNER_TWO")).count());
        })).toList();
    }

    @TestFactory
    List<DynamicTest> everyRecordIsReturnedUnchangedAndEveryResultStaysProvisional() {
        return IntStream.rangeClosed(1, 7).mapToObj(number -> DynamicTest.dynamicTest("vignette " + number, () -> {
            JsonNode request = JsonMapper.builder().build().readTree(body(number));
            JsonNode response = response(number);
            int submitted = 0;
            for (String container : List.of("partnerOne", "partnerTwo", "couple")) {
                for (JsonNode record : request.at("/" + container + "/inputs")) {
                    submitted++;
                    JsonNode returned = response.get("inputs").valueStream().map(entry -> entry.get("input"))
                            .filter(input -> input.get("id").equals(record.get("id"))).findFirst().orElseThrow();
                    for (String field : List.of("concept", "state")) {
                        assertEquals(record.get(field), returned.get(field));
                    }
                    assertEquals(record.at("/attribution/subject"), returned.at("/attribution/subject"));
                    assertEquals(record.path("originalWording").asString(null),
                            returned.get("originalWording").asString(null));
                    if (record.has("value")) {
                        assertEquals(record.get("value").toString(), returned.get("value").toString());
                    }
                }
            }
            assertEquals(submitted, response.get("inputs").size());
            assertTrue(response.get("candidates").valueStream().allMatch(c -> c.get("provisional").asBoolean()));
        })).toList();
    }

    private List<String> supported(int number) throws IOException {
        return response(number).get("candidates").valueStream()
                .filter(candidate -> candidate.get("category").asString().startsWith("GROUP_1"))
                .map(candidate -> candidate.at("/node/id").asString()).sorted().toList();
    }

    private List<String> statuses(int number) throws IOException {
        return statuses(response(number));
    }

    private static List<String> statuses(JsonNode response) {
        return response.get("investigations").valueStream()
                .flatMap(entry -> entry.get("targets").valueStream().map(target -> entry.at("/node/id").asString()
                        + " " + target.get("status").asString())).sorted().toList();
    }

    private JsonNode response(int number) throws IOException {
        return new ApiClient(port).assess(body(number));
    }

    private static String body(int number) throws IOException {
        return Files.readString(CASES.resolve("vignette-" + number + ".json"));
    }
}
