package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static com.infertilitydebugger.backend.api.ResponseAssertions.assertConsistent;
import static com.infertilitydebugger.backend.api.ResponseAssertions.texts;
import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** The response parts of REST API contract Section 16, over HTTP (criteria 49 to 52, TASK-063). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CompleteResponseTests {
    private static final Path SPECIFICATION = Path.of("..", "app-specification");
    private static final String TESTOSTERONE = classified("testosterone", "lab.testosterone_result", "RAISED", ONE);
    private static final String PCOM = input("pcom", "imaging.pcom_report", "POSITIVE", ONE);
    private static final String UTERINE_REPORT = input("report", "imaging.uterine_structural_report", "POSITIVE", ONE,
            "\"value\":{\"classification\":\"UNCLEAR\"}");

    @LocalServerPort
    private int port;

    // Range comparison (16.1)

    @ParameterizedTest
    @CsvSource(delimiter = '|', nullValues = "-", value = {
            "0.3 | mIU/L | {\"low\":0.4,\"high\":4.0,\"unit\":\"mIU/L\"} | BELOW | -",
            "0.4 | mIU/L | {\"low\":0.4,\"high\":4.0,\"unit\":\"mIU/L\"} | WITHIN | -",
            "4.1 | mIU/L | {\"low\":0.4,\"high\":4.0,\"unit\":\"mIU/L\"} | ABOVE | -",
            "3 | mIU/L | {\"high\":4.0,\"unit\":\"mIU/L\"} | NOT_ABOVE_UPPER | -",
            "3 | mIU/L | {\"low\":0.4,\"unit\":\"mIU/L\"} | NOT_BELOW_LOWER | -",
            "3 | mIU/L | - | NOT_COMPARED | NO_RANGE",
            "3 | - | {\"low\":0.4,\"high\":4.0} | NOT_COMPARED | NO_UNIT",
            "3 | mIU/L | {\"low\":0.4,\"high\":4.0,\"unit\":\"mU/L\"} | NOT_COMPARED | UNITS_DIFFER",
            "{\"reportedValue\":0.5,\"comparator\":\"LESS_THAN\"} | mIU/L | {\"low\":0.4,\"high\":4.0,\"unit\":\"mIU/L\"} | NOT_COMPARED | NOT_A_SINGLE_NUMBER",
            "3 | mIU/L | {\"low\":4.0,\"high\":0.4,\"unit\":\"mIU/L\"} | NOT_COMPARED | LIMITS_REVERSED"})
    void everyPositionIsReturnedBesideTheUnchangedRecord(String value, String unit, String range, String position,
            String reason) {
        String record = lab("t", value, "\"unit\":" + (unit == null ? null : "\"" + unit + "\""),
                "\"referenceRange\":" + range);
        JsonNode use = assess(record).at("/inputs/0");
        JsonNode comparison = use.get("rangeComparison");
        assertEquals(position, comparison.get("position").asString());
        assertEquals(reason, comparison.get("reason").asString(null));
        assertFalse(comparison.get("differsFromClassification").asBoolean());
        // The number and the range are returned as sent, and no classification is added.
        assertEquals(value, use.at("/input/value").toString());
        assertFalse(use.get("input").toString().contains("classification\":"));
    }

    @Test
    void theClassificationOfTheDoctorStaysTheBasisWhenItDiffers() {
        String range = "\"referenceRange\":{\"low\":0.4,\"high\":4.0,\"unit\":\"mIU/L\"}";
        JsonNode classified = assess(lab("t", "{\"reportedDetails\":\"5,20\",\"reportedValue\":5.20,"
                + "\"classification\":\"NORMAL\"}", "\"unit\":\"mIU/L\"", range));
        assertEquals("{\"position\":\"ABOVE\",\"reason\":null,\"differsFromClassification\":true,"
                + "\"usedInEvaluation\":false}", classified.at("/inputs/0/rangeComparison").toString());
        assertEquals("NORMAL", classified.at("/inputs/0/input/value/classification").asString());
        assertEquals("5.20", classified.at("/inputs/0/input/value/reportedValue").toString());
        assertFalse(candidate(classified, "THYROID_DYSFUNCTION").get("toConsider").asBoolean());

        JsonNode open = assess(lab("t", "{\"reportedDetails\":\"5,20\",\"reportedValue\":5.20}",
                "\"unit\":\"mIU/L\"", range));
        assertEquals("{\"position\":\"ABOVE\",\"reason\":null,\"differsFromClassification\":false,"
                + "\"usedInEvaluation\":true}", open.at("/inputs/0/rangeComparison").toString());
        assertTrue(candidate(open, "THYROID_DYSFUNCTION").get("toConsider").asBoolean());
    }

    // Supported causes, causes to consider and the counted criterion

    @Test
    void aSupportedCauseAndACauseToConsiderAreReturnedApart() {
        JsonNode consider = assess(TESTOSTERONE);
        JsonNode pcos = candidate(consider, "PCOS");
        assertEquals("GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION", pcos.get("category").asString());
        assertTrue(pcos.get("toConsider").asBoolean());
        assertEquals("[]", pcos.get("support").toString());
        assertEquals(ApiJson.MAPPER.readTree("""
                {"groupId":"LG006","requiredCount":2,"present":["LG001"],"absent":[],"open":["E016","E017"],
                 "cannotCount":[],"notCounted":[],"ageGroup":"ADULT","ageInputIds":["added-age"],
                 "adultMinimumAge":18}"""), pcos.get("criterion"));

        JsonNode supported = candidate(assess(TESTOSTERONE, PCOM), "PCOS");
        assertEquals("GROUP_1_GRAPH_SUPPORTED_PROVISIONAL", supported.get("category").asString());
        assertFalse(supported.get("toConsider").asBoolean());
        assertEquals("LG006", supported.at("/support/0/logicalGroupId").asString());
        assertEquals("[\"LG001\",\"E017\"]", supported.at("/criterion/present").toString());

        // Thyroid dysfunction can only be considered. The result behind it is no support.
        JsonNode thyroid = candidate(assess(classified("t", "lab.tsh_result", "RAISED", ONE)), "THYROID_DYSFUNCTION");
        assertTrue(thyroid.get("toConsider").asBoolean());
        assertEquals("[]", thyroid.get("support").toString());
        assertEquals("[{\"kind\":\"EDGE_RESULT\",\"subject\":\"PARTNER_ONE\",\"edgeId\":\"E064\","
                + "\"logicalGroupId\":null,\"originalInputIds\":[\"t\"]}]", thyroid.get("consideration").toString());
        assertTrue(thyroid.get("criterion").isNull());
    }

    @Test
    void theAgeOfPartnerOneDecidesWhichFeaturesCount() {
        JsonNode young = assess(TESTOSTERONE, PCOM, age(17, ONE), age(40, TWO));
        JsonNode criterion = candidate(young, "PCOS").get("criterion");
        assertEquals("ADOLESCENT", criterion.get("ageGroup").asString());
        assertEquals("[\"LG001\"]", criterion.get("present").toString());
        assertEquals("[\"E016\"]", criterion.get("open").toString());
        assertEquals("[\"E017\"]", criterion.get("notCounted").toString());
        assertEquals("[\"age-PARTNER_ONE\"]", criterion.get("ageInputIds").toString());
        assertTrue(candidate(young, "PCOS").get("toConsider").asBoolean());
        JsonNode group = young.get("logicalGroups").valueStream()
                .filter(item -> item.get("groupId").asString().equals("LG006")).findFirst().orElseThrow();
        assertEquals(2, group.get("requiredCount").asInt());
        assertEquals(List.of("LG001 LOGICAL_GROUP PRESENT", "E016 EDGE OPEN", "E017 EDGE null"),
                group.get("members").valueStream().map(member -> member.get("memberId").asString() + " "
                        + member.get("refType").asString() + " " + member.get("countsAs").asString("null")).toList());
    }

    @Test
    void theAgeOfPartnerTwoIsOptionalAndChangesNoResult() {
        ObjectNode without = (ObjectNode) assess(TESTOSTERONE, PCOM);
        ObjectNode with = (ObjectNode) assess(TESTOSTERONE, PCOM, AGE, age(15, TWO));
        assertEquals(without.get("inputs").size() + 1, with.get("inputs").size());
        without.remove(List.of("inputs", "validationIssues"));
        with.remove(List.of("inputs", "validationIssues"));
        assertEquals(without, with);
    }

    @Test
    void aResultThatDoesNotFitIsNamedAndIsNoEvidenceAgainstTheCause() {
        String ectopic = input("ectopic", "history.ectopic_pregnancy", "POSITIVE", ONE);
        JsonNode with = candidate(assess(ectopic,
                classified("open", "investigation.tubal_patency_assessment", "OPEN", ONE)), "TUBAL_FACTOR_INFERTILITY");
        JsonNode without = candidate(assess(ectopic), "TUBAL_FACTOR_INFERTILITY");
        assertEquals("[{\"edgeId\":\"E065\",\"inputIds\":[\"open\"]}]", with.get("notFitting").toString());
        assertEquals("[]", without.get("notFitting").toString());
        for (String property : List.of("category", "toConsider", "support", "consideration")) {
            assertEquals(without.get(property), with.get(property), property);
        }
    }

    // Missing information

    @Test
    void aMissingClassificationNamesWhatItKeepsOpen() {
        JsonNode response = assess(lab("t", "{\"reportedDetails\":\"2,10\"}"),
                input("m", "history.menstrual_pattern", "POSITIVE", ONE, "\"value\":{\"longestCycleDays\":45}"));
        JsonNode thyroid = entry(response.get("missingClassifications"), "inputId", "t");
        assertEquals("PARTNER_ONE", thyroid.get("subject").asString());
        assertEquals(List.of("THYROID_DYSFUNCTION"), texts(thyroid.get("causes"), "id"));
        assertEquals("[\"LOW\",\"NORMAL\",\"RAISED\"]", thyroid.get("recognizedValues").toString());
        JsonNode cycle = entry(response.get("missingClassifications"), "inputId", "m");
        assertTrue(texts(cycle.get("findings"), "id").contains("OVULATORY_DYSFUNCTION"));
        assertEquals("[]", assess(classified("t", "lab.tsh_result", "NORMAL", ONE))
                .get("missingClassifications").toString());
    }

    @Test
    void oneOfTwoResultsNamesTheOneThatIsMissing() {
        String cycle = menstrual("m", "AMENORRHEA", ONE);
        String fsh = classified("fsh", "lab.fsh_result", "NORMAL", ONE);
        JsonNode partial = target(assess(cycle, fsh), "GONADOTROPIN_MEASUREMENT");
        assertEquals("OUTSTANDING", partial.get("status").asString());
        assertEquals("[\"NO_RECORD\",\"PARTIAL_RELATED_RESULT\"]", partial.get("reasons").toString());
        assertEquals("[\"lab.lh_result\"]", partial.get("missingInputKeys").toString());
        assertEquals("[{\"rule\":\"CONDITION\",\"edgeIds\":[\"E070\"]}]", partial.get("relevance").toString());

        JsonNode complete = target(assess(cycle, fsh, classified("lh", "lab.lh_result", "NORMAL", ONE)),
                "GONADOTROPIN_MEASUREMENT");
        assertEquals("RESULT_RECORDED", complete.get("status").asString());
        assertEquals("[]", complete.get("missingInputKeys").toString());
    }

    @Test
    void unknownAndMissingInformationIsNeverReturnedAsAbsent() {
        for (String state : List.of("UNKNOWN", "NOT_ASSESSED", "MISSING_NOT_RECORDED")) {
            JsonNode criterion = candidate(assess(TESTOSTERONE, input("pcom", "imaging.pcom_report", state, ONE)),
                    "PCOS").get("criterion");
            assertEquals("[]", criterion.get("absent").toString(), state);
            assertTrue(criterion.get("open").toString().contains("E017"), state);
        }
        JsonNode negative = candidate(assess(TESTOSTERONE, input("pcom", "imaging.pcom_report", "NEGATIVE", ONE)),
                "PCOS").get("criterion");
        assertEquals("[\"E017\"]", negative.get("absent").toString());
    }

    /** Clinical Input Model 13.2: a record for the work-up, and evidence for no cause. */
    @Test
    void aUterineReportCountsForTheWorkupAndIsNoEvidenceForACause() {
        String finding = dysmenorrhea("pain", "POSITIVE", ONE);
        JsonNode without = assess(finding);
        JsonNode with = assess(finding, UTERINE_REPORT);
        assertTrue(workup(without).contains("PELVIC_ULTRASOUND PARTNER_ONE"));
        assertFalse(workup(with).contains("PELVIC_ULTRASOUND PARTNER_ONE"));
        assertEquals("[]", candidate(with, "UTERINE_FACTOR_INFERTILITY").get("support").toString());
        assertFalse(candidate(with, "UTERINE_FACTOR_INFERTILITY").get("toConsider").asBoolean());
        assertEquals(candidate(without, "ENDOMETRIOSIS").get("support"),
                candidate(with, "ENDOMETRIOSIS").get("support"));
        // The report is listed as related, and the question of endometriosis stays open.
        JsonNode ultrasound = target(with, "PELVIC_ULTRASOUND");
        assertEquals("ENDOMETRIOSIS OUTSTANDING", ultrasound.get("targetNodeId").asString() + " "
                + ultrasound.get("status").asString());
        assertEquals("[{\"inputId\":\"report\",\"edgeId\":\"E040\"}]",
                investigation(with, "PELVIC_ULTRASOUND").get("relatedResults").toString());
    }

    // Guideline notes and documented examples

    @Test
    void aGuidelineNoteIsReturnedWithItsSources() {
        JsonNode note = entry(assess(menstrual("m", "OLIGOMENORRHEA", ONE)).get("guidelineNotes"), "id", "G4");
        assertEquals("{\"id\":\"G4\",\"subject\":\"PARTNER_ONE\",\"sourceReferences\":[\"SRC-002\",\"SRC-003\"]}",
                note.toString());
        assertEquals("[]", assess().get("guidelineNotes").toString());
    }

    @Test
    void theDocumentedWithheldInvestigationAndRangeComparisonMatchTheResponse() throws IOException {
        JsonNode vignette = new ApiClient(port).assess(Files.readString(
                SPECIFICATION.resolve(Path.of("vignette-assessments", "cases", "vignette-2.json"))));
        assertEquals(example("#### 11.6.4"), target(vignette, "ANDROGEN_ASSESSMENT"));
        assertEquals(example("#### 11.6.5"), assess(lab("t", "{\"reportedDetails\":\"5,20\",\"reportedValue\":5.2}",
                "\"unit\":\"mIU/L\"", "\"referenceRange\":{\"low\":0.4,\"high\":4.0,\"unit\":\"mIU/L\"}"))
                        .at("/inputs/0/rangeComparison"));
    }

    // Changed cases

    @Test
    void aChangedOrRemovedRecordLeavesNoTrace() {
        String raised = classified("t", "lab.tsh_result", "RAISED", ONE);
        String normal = classified("t", "lab.tsh_result", "NORMAL", ONE);
        String cycle = menstrual("m", "AMENORRHEA", ONE);
        for (String[] later : new String[][] {{normal, cycle}, {cycle}, {raised}, {}, {cycle, age(17, ONE)}}) {
            String first = new ApiClient(port).post(caseOf(later)).body();
            assess(raised, cycle, TESTOSTERONE, PCOM);
            assertEquals(first, new ApiClient(port).post(caseOf(later)).body());
        }
    }

    private static JsonNode example(String heading) throws IOException {
        String contract = Files.readString(SPECIFICATION.resolve(
                Path.of("specifications", "03-backend", "rest-api-contract.md")));
        int start = contract.indexOf("```json", contract.indexOf("\n" + heading + " ")) + "```json".length();
        return ApiJson.MAPPER.readTree(contract.substring(start, contract.indexOf("```", start)));
    }

    private static List<String> workup(JsonNode response) {
        return response.get("workupWithoutRecord").valueStream().map(part -> part.at("/node/id").asString() + " "
                + part.get("subject").asString()).toList();
    }

    private static JsonNode entry(JsonNode entries, String property, String value) {
        return entries.valueStream().filter(item -> item.get(property).asString().equals(value)).findFirst()
                .orElseThrow();
    }

    private static JsonNode candidate(JsonNode response, String id) {
        return node(response.get("candidates"), id);
    }

    private static JsonNode investigation(JsonNode response, String id) {
        return node(response.get("investigations"), id);
    }

    private static JsonNode target(JsonNode response, String investigation) {
        ArrayNode targets = (ArrayNode) investigation(response, investigation).get("targets");
        assertEquals(1, targets.size());
        return targets.get(0);
    }

    private static JsonNode node(JsonNode entries, String id) {
        return entries.valueStream().filter(item -> item.at("/node/id").asString().equals(id)).findFirst()
                .orElseThrow();
    }

    private static String classified(String id, String concept, String classification, String subject) {
        return input(id, concept, "POSITIVE", subject, "\"value\":{\"classification\":\"" + classification + "\"}");
    }

    private JsonNode assess(String... inputs) {
        JsonNode response = new ApiClient(port).assess(caseOf(inputs));
        assertConsistent(response);
        return response;
    }
}
