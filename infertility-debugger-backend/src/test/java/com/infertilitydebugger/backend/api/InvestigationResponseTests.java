package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static com.infertilitydebugger.backend.api.ResponseAssertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleMatrixTests;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculatorTests;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/** The investigation and coverage part of the response (REST API contract criteria 18 and 39 to 48, TASK-046). */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class InvestigationResponseTests {
    private static final Path CONTRACT = Path.of("..", "app-specification", "specifications", "03-backend",
            "rest-api-contract.md");
    private static final String ULTRASOUND = "investigation.pelvic_ultrasound";
    private static final String TUBAL = "investigation.tubal_patency_assessment";
    private static final String OPEN = "\"value\":{\"classification\":\"OPEN\"}";
    private static final String SEMEN = "investigation.semen_analysis";
    private static final String FINDING = dysmenorrhea("pain", "POSITIVE", ONE);
    private static final String TRYING = input("trying", "couple.trying_duration", "POSITIVE", COUPLE,
            "\"value\":14", "\"unit\":\"months\"");
    /** At this age the ovarian report is no feature of PCOS, so it opens no further question. */
    private static final String YOUNG = ApiFixtures.age(15, ONE);
    private static final String PCOM = input("pcom", "imaging.pcom_report", "POSITIVE", ONE);

    @LocalServerPort
    private int port;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private AssessmentService service;

    /** Criteria 18 and 39. The expected values are the hand-written tables, not output of the code. */
    @Test
    void all288ValidRecordsAreReturnedUnchangedWithTheApprovedStatusReasonsAndLimitations() {
        List<ClinicalInput> records = validRecords();
        assertEquals(288, records.size());
        int unknown = 0;
        for (ClinicalInput record : records) {
            ObjectNode submitted = submitted("u", ULTRASOUND, ONE, record);
            for (boolean related : new boolean[] {false, true}) {
                String[] inputs = related ? new String[] {FINDING, submitted.toString(), PCOM, YOUNG}
                        : new String[] {FINDING, submitted.toString()};
                // An ultrasound has no value in this version. The rules for one still hold in the engine.
                if (record.value() != null) {
                    assertEquals(List.of("VALUE_FORM_NOT_ALLOWED /partnerOne/inputs/1/value"),
                            api().errors(caseOf(inputs)));
                }
                JsonNode response = record.value() == null ? assess(inputs) : assessInEngine(inputs);
                JsonNode entry = only(response.get("investigations"));
                // The report about the ovaries is shown, but does not answer the question of endometriosis.
                assertEquals(InvestigationStatusCalculatorTests.approved(record), status(entry),
                        record::toString);
                assertEquals(submitted, response.at("/inputs/1/input"));
                assertEquals(List.of("u"), texts(entry.get("records"), "inputId"));
                List<String> codes = texts(entry.at("/records/0/limitations"), "code");
                assertEquals(approvedLimitations(record), codes, record::toString);
                if (codes.contains("PERFORMANCE_UNKNOWN")) unknown++;
                assertEquals(related ? "[{\"inputId\":\"pcom\",\"edgeId\":\"E019\"}]" : "[]",
                        entry.get("relatedResults").toString());
                assertEquals("[]", response.get("investigationRecordConflicts").toString());
            }
        }
        // Of the approved table: 3 x 11 records with unknown and 3 x 9 without any sign of performance, sent twice.
        assertEquals(2 * (3 * 11 + 3 * 9), unknown);
    }

    /**
     * Project Owner decision of 2026-12-25 for PERFORMANCE_UNKNOWN and APPLICABILITY_UNKNOWN; API-069 for the
     * result. The other codes keep their earlier rule.
     */
    private static List<String> approvedLimitations(ClinicalInput record) {
        InvestigationLifecycle life = record.investigationLifecycle();
        boolean result = record.value() != null || record.state() == InformationState.POSITIVE
                || record.state() == InformationState.NEGATIVE
                || life.resultAvailability() == ResultAvailability.AVAILABLE;
        boolean notApplicable = life.applicability() == Applicability.KNOWN_NOT_APPLICABLE;
        boolean unanswered = life.performance() == null && !result && life.performedAt() == null;
        List<String> codes = new ArrayList<>();
        if (life.applicability() == Applicability.UNKNOWN) codes.add("APPLICABILITY_UNKNOWN");
        if (!notApplicable && (life.performance() == Performance.UNKNOWN || unanswered)) {
            codes.add("PERFORMANCE_UNKNOWN");
        }
        if (life.resultAvailability() == ResultAvailability.REPORT_UNAVAILABLE) codes.add("REPORT_UNAVAILABLE");
        if (result) codes.add("RESULT_INTERPRETATION_NOT_APPROVED");
        if (life.performance() == Performance.PERFORMED && life.performedAt() == null) {
            codes.add("TIMING_NOT_RECORDED");
        }
        return codes;
    }

    /** Project Owner decision of 2026-12-25: not applicable takes precedence over an unknown performance. */
    @Test
    void aRecordMarkedNotApplicableHasNoPerformanceWarningAndKeepsTheUnknownAnswer() {
        List<ClinicalInput> both = validRecords().stream().filter(record ->
                record.investigationLifecycle().applicability() == Applicability.KNOWN_NOT_APPLICABLE
                        && record.investigationLifecycle().performance() == Performance.UNKNOWN).toList();
        assertEquals(6, both.size());
        for (ClinicalInput record : both) {
            ObjectNode submitted = submitted("u", ULTRASOUND, ONE, record);
            JsonNode response = assess(FINDING, submitted.toString());
            JsonNode entry = only(response.get("investigations"));
            assertEquals("NOT_APPLICABLE", status(entry));
            assertEquals("[{\"inputId\":\"u\",\"limitations\":[]}]", entry.get("records").toString());
            JsonNode returned = response.at("/inputs/1/input");
            assertEquals(submitted, returned);
            assertEquals("UNKNOWN", returned.at("/investigationLifecycle/performance").asString());
            assertEquals("KNOWN_NOT_APPLICABLE", returned.at("/investigationLifecycle/applicability").asString());
        }
    }

    /** Next-Step Prioritization Section 3.0 for every valid record of the male partner. */
    @Test
    void theSemenQuestionIsOpenExactlyWhenTheRecordIsNeitherPerformedNorNotApplicable() {
        int open = 0;
        for (ClinicalInput record : validRecords()) {
            JsonNode response = assess(TRYING, semen(record).toString());
            String approved = InvestigationStatusCalculatorTests.approved(record);
            if (List.of("PERFORMED", "NOT_APPLICABLE").contains(approved)) {
                assertEquals("[]", response.get("investigations").toString());
                assertEquals("[]", response.at("/coverage/unresolvedTargets").toString());
            } else {
                open++;
                assertEquals(approved, status(only(response.get("investigations"))));
                assertEquals("[\"PARTNER_EVALUATION\"]", response.at("/coverage/unresolvedTargets/0/bases").toString());
                assertEquals("[\"s\",\"trying\"]",
                        response.at("/coverage/unresolvedTargets/0/upstreamInputIds").toString());
            }
            assertEquals(approved.startsWith("OUTSTANDING") ? 1 : 0, response.at("/coverage/alternatives").size());
        }
        assertEquals(3 * (9 + 4 + 11), open);
    }

    /** Criterion 40. */
    @Test
    void orderDuplicatesAndDatesChangeNoStatusReasonOrConflict() {
        String performed = input("p", ULTRASOUND, "MISSING_NOT_RECORDED", ONE,
                "\"investigationLifecycle\":{\"performance\":\"PERFORMED\"}");
        String dated = input("p", ULTRASOUND, "MISSING_NOT_RECORDED", ONE,
                "\"investigationLifecycle\":{\"performance\":\"PERFORMED\",\"performedAt\":\"2020-01-01T00:00:00Z\"}");
        String open = notPerformed("n", ULTRASOUND, ONE);
        String again = notPerformed("n2", ULTRASOUND, ONE);
        JsonNode first = assess(FINDING, performed, open, PCOM, YOUNG);
        String expected = "RECORD_UNCLEAR RECORDS_CONTRADICT NOT_PERFORMED";
        for (List<String> variant : List.of(List.of(FINDING, performed, open, PCOM, YOUNG),
                List.of(YOUNG, PCOM, open, performed, FINDING), List.of(open, FINDING, dated, PCOM, YOUNG),
                List.of(FINDING, performed, open, again, PCOM, YOUNG))) {
            JsonNode response = assess(variant.toArray(String[]::new));
            assertEquals(expected, status(only(response.get("investigations"))));
            JsonNode conflict = only(response.get("investigationRecordConflicts"));
            assertEquals("[\"PERFORMANCE\"]", conflict.get("kinds").toString());
            // The records are named in the order of the request.
            assertEquals(response.get("inputs").valueStream().map(use -> use.at("/input/id").asString())
                    .filter(id -> List.of("p", "n", "n2").contains(id)).toList(), ids(conflict.get("inputIds")));
        }
        assertEquals("[]", first.at("/coverage/alternatives").toString());
    }

    /** Criterion 41. */
    @Test
    void contradictionsWithoutAnOpenQuestionAreReturnedAndCreateNothing() {
        JsonNode response = assess(input("a", TUBAL, "POSITIVE", ONE, OPEN), notPerformed("b", TUBAL, ONE),
                input("c", TUBAL, "NOT_APPLICABLE", ONE,
                        "\"investigationLifecycle\":{\"applicability\":\"KNOWN_NOT_APPLICABLE\"}"));

        assertEquals(ApiJson.MAPPER.readTree("""
                [{"node":{"id":"TUBAL_PATENCY_ASSESSMENT","name":"Tubal patency assessment"},
                  "subject":"PARTNER_ONE","inputIds":["a","b","c"],
                  "kinds":["PERFORMANCE","APPLICABILITY","PERFORMED_AND_NOT_APPLICABLE"]}]"""),
                response.get("investigationRecordConflicts"));
        assertEquals("[]", response.get("investigations").toString());
        assertEquals("[]", response.at("/coverage/unresolvedTargets").toString());
        // The same kinds of records for different partners contradict nothing.
        assertEquals("[]", assess(notPerformed("a", ULTRASOUND, ONE), input("b", ULTRASOUND, "POSITIVE", TWO))
                .get("investigationRecordConflicts").toString());
    }

    /** Criterion 42. */
    @Test
    void anAmhResultIsRelatedToTheOvarianReserveAssessmentOfItsOwnPartnerOnly() {
        String hers = classified("amh1", "lab.amh_result", "LOW", ONE);
        JsonNode response = assess(hers, classified("amh2", "lab.amh_result", "LOW", TWO));

        JsonNode entry = only(response.get("investigations"));
        assertEquals("OVARIAN_RESERVE_ASSESSMENT", entry.at("/node/id").asString());
        assertEquals("PARTNER_ONE", entry.get("subject").asString());
        assertEquals("RESULT_RECORDED NO_RECORD RELATED_RESULT_RECORDED", status(entry));
        assertEquals("[]", entry.get("records").toString());
        assertEquals("[]", entry.get("limitations").toString());
        assertEquals("[{\"inputId\":\"amh1\",\"edgeId\":\"E039\"}]", entry.get("relatedResults").toString());
        assertEquals(List.of("amh1", "added-age", "amh2"),
                response.get("inputs").valueStream().map(use -> use.at("/input/id").asString()).toList());
        assertEquals(assess(hers).get("investigations"), response.get("investigations"));
    }

    /** Criterion 43. Prolactin measurement applies to both partners. Only her absent periods make it relevant. */
    @Test
    void anInvestigationPerformedForOnePartnerIsNotPerformedForTheOtherAndIsNoCoverage() {
        String prolactin = "investigation.prolactin_measurement";
        String cycle = menstrual("m", "AMENORRHEA", ONE);
        String performed = lifecycle("APPLICABLE", "PERFORMED", "NO_RESULT_RECORD");
        JsonNode his = assess(cycle, input("m2", prolactin, "NOT_ASSESSED", TWO, performed));
        JsonNode suggested = investigation(his, "PROLACTIN_MEASUREMENT");
        assertEquals("PARTNER_ONE OUTSTANDING NO_RECORD", suggested.get("subject").asString() + " " + status(suggested));
        assertEquals("[]", suggested.get("records").toString());
        assertEquals(1, his.at("/coverage/alternatives").size());

        JsonNode hers = assess(cycle, input("m1", prolactin, "NOT_ASSESSED", ONE, performed),
                notPerformed("m2", prolactin, TWO));
        JsonNode done = investigation(hers, "PROLACTIN_MEASUREMENT");
        assertEquals("PARTNER_ONE PERFORMED", done.get("subject").asString() + " " + status(done));
        assertEquals(List.of("m1"), texts(done.get("records"), "inputId"));
        assertEquals("[]", hers.at("/coverage/alternatives").toString());
    }

    /** The only entry of the investigation. */
    private static JsonNode investigation(JsonNode response, String id) {
        var entries = ApiJson.MAPPER.createArrayNode();
        response.get("investigations").valueStream().filter(entry -> entry.at("/node/id").asString().equals(id))
                .forEach(entries::add);
        return only(entries);
    }

    /**
     * Criterion 44. The lists are written from Explainability Section 3.8 in the order of the graph nodes.
     * Thyroid dysfunction can only be raised for consideration, so it is not named as supportable.
     */
    @Test
    void causeCoverageIsTheSameForEveryCase() throws IOException {
        JsonNode empty = assess().get("causeCoverage");
        List<String> order = graph.nodes().stream().map(KnowledgeGraph.GraphNode::id).toList();
        List<String> one = texts(empty.at("/supportable/0/causes"), "id");
        List<String> two = texts(empty.at("/supportable/1/causes"), "id");
        List<String> none = texts(empty.get("notEvaluated"), "id");
        assertEquals(List.of("PARTNER_ONE", "PARTNER_TWO"), texts(empty.get("supportable"), "subject"));
        assertEquals(new TreeSet<>(List.of("PCOS", "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "HYPERPROLACTINEMIA",
                "DIMINISHED_OVARIAN_RESERVE", "TUBAL_FACTOR_INFERTILITY", "ENDOMETRIOSIS",
                "UTERINE_FACTOR_INFERTILITY")), new TreeSet<>(one));
        assertEquals(ApiJson.MAPPER.readTree("""
                [{"subject":"PARTNER_ONE","causes":[{"id":"THYROID_DYSFUNCTION","name":"Thyroid dysfunction"}]},
                 {"subject":"PARTNER_TWO","causes":[]}]"""), empty.get("considerOnly"));
        assertEquals(List.of("HYPERPROLACTINEMIA", "MALE_FACTOR_INFERTILITY"), two);
        assertEquals(new TreeSet<>(List.of("DRUG_INDUCED_HYPERPROLACTINEMIA", "RENAL_FAILURE", "PROLACTINOMA",
                "CONGENITAL_ADRENAL_HYPERPLASIA", "PREMATURE_OVARIAN_INSUFFICIENCY")), new TreeSet<>(none));
        assertTrue(Stream.of(one, none).flatMap(List::stream).noneMatch("UNEXPLAINED_INFERTILITY"::equals));
        for (List<String> list : List.of(one, none)) {
            assertEquals(list.stream().sorted((a, b) -> order.indexOf(a) - order.indexOf(b)).toList(), list);
        }
        for (int number = 1; number <= 7; number++) {
            assertEquals(empty, api().assess(Files.readString(Path.of("..", "app-specification",
                    "vignette-assessments", "cases", "vignette-" + number + ".json"))).get("causeCoverage"));
        }
    }

    /** Criteria 43, 45 and 48 on every stored case; the checks are in ResponseAssertions. */
    @TestFactory
    Stream<DynamicTest> everyStoredCaseIsConsistent() {
        var names = RegressionBaseline.APPROVED.get("cases").propertyNames();
        assertEquals(34, names.size());
        return names.stream().map(name -> DynamicTest.dynamicTest(name, () -> {
            JsonNode request = RegressionBaseline.stored(name).get("request");
            JsonNode response = api().assess(request.toString());
            assertConsistent(response);
            response.get("candidates").forEach(candidate -> assertEquals(
                    candidate.get("category").asString().startsWith("GROUP_1"),
                    !candidate.get("sourceSummaries").isEmpty()));
            // Every answer is returned as submitted, an unanswered one as null.
            Map<String, JsonNode> returned = new java.util.HashMap<>();
            response.get("inputs").forEach(use -> returned.put(use.at("/input/id").asString(), use.get("input")));
            for (JsonNode record : ApiJson.MAPPER.valueToTree(ClinicalCaseMapper.toCase(new AssessmentRequestReader()
                    .read(bytes(request.toString()))).allInputs().stream().map(ClinicalCaseMapper::toDto).toList())) {
                assertEquals(record.toString(), returned.remove(record.get("id").asString()).toString());
            }
            assertTrue(returned.isEmpty());
        }));
    }

    @Test
    void cardsNameOnlyWhatBelongsToEachPartner() {
        String hers = classified("p1", "lab.prolactin_result", "RAISED", ONE);
        String cycle = menstrual("m1", "AMENORRHEA", ONE);
        String hirsutism = input("h1", "symptom.hirsutism", "POSITIVE", ONE);
        String age = ApiFixtures.age(30, ONE);
        String his = classified("p2", "lab.prolactin_result", "RAISED", TWO);
        JsonNode both = assess(hers, cycle, hirsutism, age, his);
        JsonNode candidate = candidate(both, "HYPERPROLACTINEMIA");
        assertEquals(List.of("PARTNER_ONE", "PARTNER_TWO"), texts(candidate.get("sourceSummaries"), "subject"));
        assertEquals("[]", candidate.get("unevaluatedConnectedCauses").toString());
        assertEquals(List.of("PARTNER_ONE"), texts(candidate(both, "PCOS").get("sourceSummaries"), "subject"));
        assertEquals(ApiJson.MAPPER.readTree("""
                [{"subject":"PARTNER_ONE","causes":[{"node":{"id":"PREMATURE_OVARIAN_INSUFFICIENCY",
                  "name":"Premature ovarian insufficiency (POI)"},"edgeIds":["E035"]}]}]"""),
                candidate(both, "PCOS").get("unevaluatedConnectedCauses"));
        // One partner's part is the same without the other partner's records.
        assertEquals(candidate(assess(his), "HYPERPROLACTINEMIA").at("/sourceSummaries/0"),
                candidate.at("/sourceSummaries/1"));
        assertEquals(candidate(assess(hers, cycle, hirsutism, age), "PCOS").get("sourceSummaries"),
                candidate(both, "PCOS").get("sourceSummaries"));
    }

    /** Criterion 46. */
    @Test
    void theQuestionScopeIsRejected() {
        String scoped = notPerformed("u", ULTRASOUND, ONE).replace("\"investigationLifecycle\":{",
                "\"investigationLifecycle\":{\"questionScope\":[],");
        assertEquals(List.of("UNKNOWN_PROPERTY /partnerOne/inputs/0/investigationLifecycle/questionScope"),
                api().errors(caseOf(scoped)));
    }

    /** Criterion 47 and the contract examples of Sections 11.6.1 and 11.6.3. Raised testosterone opens the second question. */
    @Test
    void twoQuestionsOfOneInvestigationKeepTheirOwnStatus() throws IOException {
        JsonNode response = assess(dysmenorrhea("p1-dysmenorrhea", "POSITIVE", ONE),
                classified("p1-testosterone", "lab.testosterone_result", "RAISED", ONE),
                input("p1-age", "person.age", "POSITIVE", ONE, "\"value\":30"),
                input("p1-ultrasound", ULTRASOUND, "POSITIVE", ONE, "\"investigationLifecycle\":{\"applicability\":"
                        + "\"APPLICABLE\",\"performance\":\"PERFORMED\",\"performedAt\":\"2026-12-01T00:00:00Z\"}"),
                input("p1-uterine-report", "imaging.uterine_structural_report", "POSITIVE", ONE,
                        "\"value\":{\"classification\":\"UNCLEAR\"}"));

        JsonNode documented = example("#### 11.6.1");
        JsonNode ultrasound = investigation(response, "PELVIC_ULTRASOUND");
        // Questions follow the order of the catalog. The order has no clinical meaning.
        assertEquals(List.of("E019", "E043"), texts(ultrasound.get("targets"), "edgeId"));
        assertEquals(documented.at("/investigations/0"), ultrasound);
        for (JsonNode expected : documented.at("/coverage/unresolvedTargets")) {
            JsonNode question = response.at("/coverage/unresolvedTargets").valueStream()
                    .filter(target -> target.get("node").equals(expected.get("node"))).findFirst().orElseThrow();
            expected.propertyNames().forEach(name -> assertEquals(expected.get(name), question.get(name)));
        }
        JsonNode properties = example("#### 11.6.3");
        properties.propertyNames().forEach(name -> assertEquals(properties.get(name),
                candidate(response, "PCOS").get(name), name));
    }

    /** The contract example of Section 11.6.2 continues the request of Section 11.1. */
    @Test
    void theExampleWithARelatedResultMatchesTheResponse() throws IOException {
        ObjectNode request = (ObjectNode) example("### 11.1");
        var records = (tools.jackson.databind.node.ArrayNode) request.at("/partnerOne/inputs");
        records.add(ApiJson.MAPPER.readTree(input("p1-pcom", "imaging.pcom_report", "POSITIVE", ONE)));
        records.add(ApiJson.MAPPER.readTree(input("p1-tubal", TUBAL, "POSITIVE", ONE, OPEN)));
        JsonNode response = api().assess(request.toString());

        // The report about the ovaries does not answer the question of endometriosis (Clinical Input Model 13.2).
        JsonNode documented = example("#### 11.6.2");
        assertEquals(documented.at("/investigations/0"), investigation(response, "PELVIC_ULTRASOUND"));
        assertEquals(documented.get("investigationRecordConflicts"), response.get("investigationRecordConflicts"));
        assertTrue(response.get("investigations").valueStream()
                .noneMatch(entry -> entry.at("/node/id").asString().equals("TUBAL_PATENCY_ASSESSMENT")));
    }

    private static JsonNode example(String heading) throws IOException {
        String contract = Files.readString(CONTRACT);
        int start = contract.indexOf("```json", contract.indexOf("\n" + heading + " ")) + "```json".length();
        return ApiJson.MAPPER.readTree(contract.substring(start, contract.indexOf("```", start)));
    }

    private static List<ClinicalInput> validRecords() {
        return InvestigationLifecycleMatrixTests.combinations(ULTRASOUND).stream()
                .filter(InvestigationLifecycleMatrixTests.Combination::approved)
                .map(InvestigationLifecycleMatrixTests.Combination::input).toList();
    }

    /** The complete record as the API writes it, so that the returned one can be compared exactly. */
    private static ObjectNode submitted(String id, String concept, String subject, ClinicalInput record) {
        ObjectNode node = (ObjectNode) ApiJson.MAPPER.readTree(
                ApiJson.MAPPER.writeValueAsString(ClinicalCaseMapper.toDto(record)));
        node.put("id", id).put("concept", concept);
        ((ObjectNode) node.get("attribution")).put("subject", subject);
        return node;
    }

    private static String classified(String id, String concept, String classification, String subject) {
        return input(id, concept, "POSITIVE", subject, "\"value\":{\"classification\":\"" + classification + "\"}");
    }

    private static JsonNode candidate(JsonNode response, String id) {
        return response.get("candidates").valueStream()
                .filter(candidate -> candidate.at("/node/id").asString().equals(id)).findFirst().orElseThrow();
    }

    /** Status and reasons of the only question of an entry. */
    private static String status(JsonNode entry) {
        JsonNode target = only(entry.get("targets"));
        List<String> words = new ArrayList<>(List.of(target.get("status").asString()));
        words.addAll(ids(target.get("reasons")));
        return String.join(" ", words);
    }

    private static List<String> ids(JsonNode texts) {
        return texts.valueStream().map(JsonNode::asString).toList();
    }

    private static JsonNode only(JsonNode array) {
        assertEquals(1, array.size(), array::toString);
        return array.get(0);
    }

    /** The same path without the check of the structured form. */
    private JsonNode assessInEngine(String... inputs) {
        AssessmentRequest request = new AssessmentRequestReader().read(bytes(caseOf(inputs)));
        JsonNode response = ApiJson.MAPPER.readTree(ApiJson.MAPPER.writeValueAsBytes(
                new AssessmentResponseMapper(graph).toResponse(
                        service.assess(ClinicalCaseMapper.toCase(request)), request.evaluationContext())));
        assertConsistent(response);
        return response;
    }

    private static ObjectNode semen(ClinicalInput record) {
        ObjectNode submitted = ApiFixtures.withChoice(record);
        if (ApiFixtures.lacksItsResult(record)) submitted.putObject("value").put("classification", "UNCLEAR");
        submitted.put("id", "s").put("concept", SEMEN);
        ((ObjectNode) submitted.get("attribution")).put("subject", TWO);
        return submitted;
    }

    private ApiClient api() {
        return new ApiClient(port);
    }

    private JsonNode assess(String... inputs) {
        JsonNode response = api().assess(caseOf(inputs));
        assertConsistent(response);
        return response;
    }
}
