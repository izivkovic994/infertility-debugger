package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static com.infertilitydebugger.backend.api.ResponseAssertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleMatrixTests;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import tools.jackson.databind.JsonNode;

/** The approved acceptance criteria over HTTP against a running server with its default configuration. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ExtendWith(OutputCaptureExtension.class)
class AssessmentApiTests {

    @LocalServerPort
    private int port;
    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;
    private ApiClient api;

    @BeforeEach
    void connect() {
        api = new ApiClient(port);
    }

    @Test
    void completeCaseReturnsEverySection() {
        JsonNode response = api.assess(caseWithId("Case/1 ü", dysmenorrhea("a", "POSITIVE", ONE),
                notPerformed("s", "investigation.semen_analysis", TWO), input("c", "couple.trying_duration",
                        "UNKNOWN", COUPLE), dysmenorrhea("u", "POSITIVE", UNRESOLVED)));

        assertEquals("Case/1 ü", response.get("caseId").asString());
        assertEquals(new TreeSet<>(Set.of("caseId", "evaluationContext", "limitations", "inputs",
                "validationIssues", "candidates", "causeCoverage", "investigations", "investigationRecordConflicts",
                "coverage", "relationships", "logicalGroups", "cycleBoundaries", "graphEdges", "missingClassifications",
                "workupWithoutRecord", "guidelineNotes")), new TreeSet<>(response.propertyNames()));
        assertTrue(response.get("evaluationContext").isNull());
        assertEquals(List.of("a", "added-age", "s", "c", "u"), inputIds(response));
        assertEquals("[{\"code\":\"SUBJECT_UNRESOLVED\",\"relatedIds\":[\"u\"]}]",
                response.at("/inputs/4/limitations").toString());
        assertEquals("[]", response.at("/inputs/4/reachedEdgeIds").toString());
        assertConsistent(response);
    }

    @Test
    void emptyCaseIsAssessedWithoutCandidates() {
        JsonNode response = api.assess(caseOf());

        assertConsistent(response);
        assertEquals(List.of("added-age"), inputIds(response));
        for (String section : List.of("validationIssues", "candidates", "investigations",
                "investigationRecordConflicts", "logicalGroups", "cycleBoundaries", "graphEdges")) {
            assertEquals("[]", response.get(section).toString(), section);
        }
    }

    @Test
    void requestsAreIndependentAndRepeatable() {
        String positive = caseOf(dysmenorrhea("a", "POSITIVE", ONE));
        String negative = caseOf(dysmenorrhea("a", "NEGATIVE", ONE));
        JsonNode first = api.assess(positive);

        assertEquals("GROUP_1_GRAPH_SUPPORTED_PROVISIONAL", first.at("/candidates/0/category").asString());
        assertEquals("CONTEXTUAL", api.assess(negative).at("/candidates/0/category").asString());
        assertEquals(first.toString(), api.assess(positive).toString());
    }

    @Test
    void everyInformationStateIsEchoedAndNoneIsInvented() {
        for (InformationState state : InformationState.values()) {
            JsonNode response = api.assess(caseOf(dysmenorrhea("a", state.name(), ONE)));
            assertEquals(List.of("a", "added-age"), inputIds(response));
            assertEquals(state.name(), response.at("/inputs/0/input/state").asString());
            assertConsistent(response);
        }
    }

    @Test
    void explicitNullGivesTheSameAssessmentAsOmission() {
        String omitted = caseOf(dysmenorrhea("a", "POSITIVE", ONE));
        String nulls = caseOf(input("a", "symptom.dysmenorrhea", "POSITIVE", ONE, "\"value\":null",
                "\"valueAsRecorded\":null", "\"unit\":null", "\"referenceRange\":null",
                "\"classificationProvenance\":null", "\"investigationLifecycle\":null"))
                .replace("\"caseId\"", "\"evaluationContext\":null,\"caseId\"")
                .replace("\"origin\"", "\"sourceReference\":null,\"recordedAt\":null,\"origin\"");
        assertEquals(api.post(omitted).body(), api.post(nulls).body());
    }

    @Test
    void evaluationContextIsReturnedAsSupplied() {
        for (String[] context : new String[][] {{"null", "null"}, {"{}", "{\"evaluatedAt\":null,\"description\":null}"},
                {"{\"description\":\"d\"}", "{\"evaluatedAt\":null,\"description\":\"d\"}"}}) {
            assertEquals(context[1], api.assess(caseOf().replace("\"caseId\"",
                    "\"evaluationContext\":" + context[0] + ",\"caseId\"")).get("evaluationContext").toString());
        }
    }

    @Test
    void evaluationIsTheOnlyApplicationOperation() {
        assertEquals(List.of("{POST [/api/assessments/evaluate], consumes [application/json], "
                + "produces [application/json]}"), handlerMapping.getHandlerMethods().entrySet().stream()
                        .filter(entry -> entry.getValue().getBeanType().getName()
                                .startsWith("com.infertilitydebugger"))
                        .map(entry -> entry.getKey().toString()).toList());
    }

    @Test
    void decimalsAndRangesAreReturnedExactlyAsReceived() {
        for (String number : List.of("5.20", "5.0", "0.125", "12345678901234567890.1234567890123456789", "7")) {
            String body = api.post(caseOf(lab("a", number, "\"unit\":\" µIU/mL \"",
                    "\"referenceRange\":{\"low\":" + number + ",\"high\":0.40}"))).body();
            assertTrue(body.contains("\"value\":" + number + ","), number);
            assertTrue(body.contains("\"referenceRange\":{\"low\":" + number
                    + ",\"high\":0.40,\"unit\":null,\"text\":null}"), number);
            assertTrue(body.contains("\"unit\":\" µIU/mL \""));
        }
        String nested = api.post(caseOf(input("a", "not.in.catalog", "POSITIVE", ONE,
                "\"value\":{\"free\":[1.50,null,{}],\"x\":\"\"}"))).body();
        assertTrue(nested.contains("\"value\":{\"free\":[1.50,null,{}],\"x\":\"\"}"));
        String deep = "[".repeat(494) + "]".repeat(494);
        assertEquals(200, api.post(caseOf(input("a", "not.in.catalog", "POSITIVE", UNRESOLVED,
                "\"value\":" + deep))).statusCode());
    }

    @Test
    void anySubsetOfAReferenceRangeIsReturnedWithNothingAdded() {
        String[] parts = {"\"low\":9.0", "\"high\":1.5", "\"unit\":\"x\"", "\"text\":\"0,40 - 4,00\""};
        for (int subset = 0; subset < 16; subset++) {
            StringBuilder range = new StringBuilder();
            StringBuilder expected = new StringBuilder();
            for (int part = 0; part < 4; part++) {
                boolean included = (subset & 1 << part) != 0;
                if (included) range.append(range.isEmpty() ? "" : ",").append(parts[part]);
                expected.append(expected.isEmpty() ? "" : ",").append(included ? parts[part]
                        : parts[part].substring(0, parts[part].indexOf(':')) + ":null");
            }
            JsonNode response = api.assess(caseOf(lab("a", "5", "\"unit\":\"x\"",
                    "\"referenceRange\":{" + range + "}")));
            assertEquals("{" + expected + "}", response.at("/inputs/0/input/referenceRange").toString());
            boolean hasRange = (subset & 0b1011) != 0;
            assertEquals(hasRange ? List.of() : List.of("NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED"),
                    texts(response.get("validationIssues"), "code"));
        }
        assertEquals(List.of("INVALID_TYPE /partnerOne/inputs/0/referenceRange/low",
                "UNKNOWN_PROPERTY /partnerOne/inputs/0/referenceRange/flag"),
                api.errors(caseOf(lab("a", "5", "\"referenceRange\":{\"low\":\"4\",\"flag\":\"H\"}")))
                        .stream().sorted().toList());
    }

    @Test
    void missingUnitsAndDifferingUnitTextsAreReportedWithoutInterpretation() {
        for (String unit : List.of("\"unit\":null", "\"unit\":\" \"")) {
            assertEquals(List.of("NUMERIC_UNIT_NOT_SUPPLIED", "NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED"),
                    texts(api.assess(caseOf(lab("a", "5", unit))).get("validationIssues"), "code"));
        }
        String range = "\"referenceRange\":{\"low\":1,\"high\":2,\"unit\":\"%s\"}";
        JsonNode same = api.assess(caseOf(lab("a", "5", "\"unit\":\"mIU/L\"", range.formatted("mIU/L"))));
        JsonNode different = api.assess(caseOf(lab("a", "5", "\"unit\":\"mIU/L\"", range.formatted("µIU/mL"))));

        assertEquals("[]", same.get("validationIssues").toString());
        assertEquals("[{\"inputId\":\"a\",\"field\":\"referenceRange.unit\",\"code\":\"REFERENCE_RANGE_UNIT_DIFFERS\","
                + "\"message\":\"The unit texts of the value and the reference range differ; "
                + "their equivalence was not determined.\"}]", different.get("validationIssues").toString());
        // The same unit allows the comparison of 5 with 1 to 2. Different units give the result of no range.
        assertEquals("SATISFIED", outcome(same, "E064"));
        assertEquals("INDETERMINATE", outcome(different, "E064"));
        assertEquals(evaluation(api.assess(caseOf(lab("a", "5", "\"unit\":\"mIU/L\"")))), evaluation(different));
    }

    @Test
    void duplicateIdentifiersAndAttributionErrorsReturnTheirPaths() {
        assertEquals(List.of("DUPLICATE_INPUT_ID /partnerTwo/inputs/0/id", "DUPLICATE_INPUT_ID /couple/inputs/0/id",
                "DUPLICATE_INPUT_ID /unresolvedInputs/0/id"),
                api.errors(caseOf(dysmenorrhea("x", "POSITIVE", ONE), dysmenorrhea("x", "POSITIVE", TWO),
                        dysmenorrhea("x", "POSITIVE", COUPLE), dysmenorrhea("x", "POSITIVE", UNRESOLVED))));
        assertEquals(List.of("SUBJECT_ATTRIBUTION_MISMATCH /partnerOne/inputs/0/attribution/subject"),
                api.errors(replaceFirst(caseOf(dysmenorrhea("x", "POSITIVE", ONE)), ONE, TWO)));
    }

    @Test
    void lifecycleMatrixIsEnforcedOverHttp() {
        for (String concept : List.of("investigation.semen_analysis", "imaging.uterine_structural_report",
                "not.in.catalog")) {
            int accepted = 0;
            int rejected = 0;
            int withoutResult = 0;
            for (var combination : InvestigationLifecycleMatrixTests.combinations(concept)) {
                HttpResponse<String> response = api.post(
                        caseOf(ApiFixtures.withChoice(combination.input()).toString()));
                boolean lacksItsResult = ApiFixtures.lacksItsResult(combination.input());
                assertEquals(combination.approved() && !lacksItsResult ? 200 : 400, response.statusCode(),
                        combination::toString);
                if (combination.approved() && lacksItsResult) {
                    withoutResult++;
                    assertEquals("[\"RESULT_NOT_SUPPLIED\"]", ApiJson.MAPPER.readTree(response.body()).get("errors")
                            .valueStream().map(error -> error.get("code")).toList().toString());
                } else if (combination.approved()) {
                    accepted++;
                } else {
                    rejected++;
                    ApiJson.MAPPER.readTree(response.body()).get("errors").valueStream()
                            .filter(error -> !error.get("code").asString().equals("RESULT_NOT_SUPPLIED"))
                            .forEach(error -> assertTrue(error.get("rule").asString().matches("L([1-9]|1[0-4])")));
                }
            }
            assertEquals(288, accepted + withoutResult);
            assertEquals(concept.equals("not.in.catalog") ? 0 : 9, withoutResult);
            assertEquals(1632, rejected);
        }
    }

    @Test
    void documentedLifecycleExamplesBehaveAsDescribed() {
        String ultrasound = "investigation.pelvic_ultrasound";
        api.assess(caseOf(input("x", ultrasound, "NOT_APPLICABLE", TWO,
                "\"investigationLifecycle\":{\"applicability\":\"KNOWN_NOT_APPLICABLE\"}")));
        api.assess(caseOf(dysmenorrhea("x", "NOT_APPLICABLE", TWO)));
        for (String[] lifecycle : new String[][] {{}, {"\"investigationLifecycle\":{}"}}) {
            JsonNode error = api.rejected(caseOf(input("x", ultrasound, "NOT_APPLICABLE", TWO, lifecycle)));
            assertEquals("L8", error.at("/errors/0/rule").asString());
        }

        String unknown = input("x", ultrasound, "UNKNOWN", ONE,
                "\"investigationLifecycle\":{\"performance\":\"UNKNOWN\"}");
        JsonNode response = api.assess(caseOf(dysmenorrhea("d", "POSITIVE", ONE), unknown));
        assertTrue(response.at("/inputs/1/input/investigationLifecycle/resultAvailability").isNull());
        assertFalse(response.toString().contains("NEGATIVE"));
        assertFalse(response.toString().contains("\"REPORT_UNAVAILABLE\""));
        JsonNode error = api.rejected(caseOf(unknown.replace("\"performance\":\"UNKNOWN\"",
                "\"performance\":\"UNKNOWN\",\"resultAvailability\":\"UNKNOWN\"")));
        assertEquals("L9", error.at("/errors/0/rule").asString());

        JsonNode l10 = api.rejected(caseOf(input("p1-tubal", "investigation.tubal_patency_assessment", "UNKNOWN", ONE,
                "\"value\":{\"classification\":\"UNCLEAR\"}", lifecycle("APPLICABLE", "PERFORMED", "REPORT_UNAVAILABLE"))));
        assertEquals(ApiJson.MAPPER.readTree("""
                {"code":"VALIDATION_FAILED","message":"The request contains invalid or contradictory data.",
                 "errors":[{"code":"CONTRADICTORY_INVESTIGATION_LIFECYCLE",
                   "path":"/partnerOne/inputs/0/investigationLifecycle","inputId":"p1-tubal","rule":"L10",
                   "message":"A value conflicts with the result availability."}]}"""), l10);
    }

    @Test
    void unmappedInputsAreKeptWithTheirStatus() {
        JsonNode response = api.assess(caseOf(input("a", "symptom.acne", "POSITIVE", ONE),
                input("b", "not.in.catalog", "POSITIVE", ONE)));

        assertEquals("UNMAPPED", response.at("/inputs/0/mapping/status").asString());
        assertEquals("OUT_OF_CONTRACT", response.at("/inputs/1/mapping/status").asString());
        assertEquals("INPUT_UNMAPPED", response.at("/inputs/0/limitations/0/code").asString());
        assertEquals("INPUT_OUT_OF_CONTRACT", response.at("/inputs/1/limitations/0/code").asString());
        assertConsistent(response);
    }

    @Test
    void unresolvedOutcomesAreResultsAndNotErrors() {
        JsonNode response = api.assess(caseOf(dysmenorrhea("a", "UNKNOWN", ONE),
                notPerformed("u", "investigation.pelvic_ultrasound", ONE),
                dysmenorrhea("n", "NOT_APPLICABLE", TWO)));

        List<String> outcomes = texts(response.at("/relationships/reached"), "outcome");
        assertTrue(outcomes.containsAll(List.of("INDETERMINATE", "UNSUPPORTED", "NOT_EVALUABLE")), outcomes::toString);
        assertFalse(response.has("errors"));
        assertConsistent(response);
    }

    @Test
    void unexplainedInfertilityAppearsOnlyWhenOneOfItsRelationshipsWasReached() {
        assertFalse(candidateIds(api.assess(caseOf(dysmenorrhea("a", "POSITIVE", ONE))))
                .contains("UNEXPLAINED_INFERTILITY"));
        JsonNode response = api.assess(caseOf(notPerformed("s", "investigation.semen_analysis", TWO)));
        assertTrue(candidateIds(response).contains("UNEXPLAINED_INFERTILITY"));
        assertConsistent(response);
    }

    @Test
    void aRelevantInvestigationIsSuggestedWithAndWithoutARecord() {
        String finding = dysmenorrhea("a", "POSITIVE", ONE);
        JsonNode without = api.assess(caseOf(finding));
        assertEquals("OUTSTANDING", without.at("/investigations/0/targets/0/status").asString());
        assertEquals("[\"NO_RECORD\"]", without.at("/investigations/0/targets/0/reasons").toString());
        assertEquals("[]", without.at("/investigations/0/records").toString());
        assertEquals(1, without.at("/coverage/alternatives").size());
        assertEquals("ENDOMETRIOSIS", without.at("/coverage/unresolvedTargets/0/node/id").asString());
        assertTrue(without.at("/coverage/unresolvedTargets/0/discoverable").asBoolean());

        JsonNode with = api.assess(caseOf(finding, notPerformed("u", "investigation.pelvic_ultrasound", ONE)));
        assertEquals("PELVIC_ULTRASOUND", with.at("/investigations/0/node/id").asString());
        assertEquals("OUTSTANDING", with.at("/investigations/0/targets/0/status").asString());
        assertEquals("[\"NOT_PERFORMED\"]", with.at("/investigations/0/targets/0/reasons").toString());
        assertFalse(with.at("/coverage/alternatives/0/tied").asBoolean());
        // A record of the other partner changes nothing.
        assertEquals(without.get("investigations"), api.assess(caseOf(finding,
                notPerformed("u", "investigation.pelvic_ultrasound", TWO))).get("investigations"));
    }

    @Test
    void originalDecimalTextChangesNothingButItsEcho() {
        JsonNode plain = api.assess(caseOf(lab("a", "5.2", "\"valueAsRecorded\":\"5.2\"")));
        JsonNode padded = api.assess(caseOf(lab("a", "5.2", "\"valueAsRecorded\":\"5.20\"")));
        assertNotEquals(plain, padded);
        assertEquals(plain.toString().replace("\"valueAsRecorded\":\"5.2\"", "\"valueAsRecorded\":\"5.20\""),
                padded.toString());
        assertTrue(api.assess(caseOf(lab("a", "5.2"))).at("/inputs/0/input/valueAsRecorded").isNull());
        assertEquals(List.of("VALUE_AS_RECORDED_MISMATCH /partnerOne/inputs/0/valueAsRecorded"),
                api.errors(caseOf(lab("a", "5.2", "\"valueAsRecorded\":\"5,21\""))));
        for (String value : List.of("1.234", "1234")) {
            assertEquals(List.of("INVALID_VALUE /partnerOne/inputs/0/valueAsRecorded"),
                    api.errors(caseOf(lab("a", value, "\"valueAsRecorded\":\"1,234\""))));
        }
    }

    @Test
    void timingIsReturnedButNeverChangesTheEvaluation() {
        String finding = dysmenorrhea("a", "POSITIVE", ONE);
        String performed = input("u", "investigation.pelvic_ultrasound", "UNKNOWN", ONE,
                "\"investigationLifecycle\":{\"applicability\":\"APPLICABLE\",\"performance\":\"PERFORMED\"%s}");
        JsonNode undated = api.assess(caseOf(finding, performed.formatted("")));
        JsonNode dated = api.assess(caseOf(finding.replace("\"origin\":\"CLINICIAN_OBSERVED\"",
                "\"origin\":\"CLINICIAN_OBSERVED\",\"recordedAt\":\"2026-12-22T23:30:00-05:00\","
                        + "\"methodOrContext\":\"Collected 12 March, cycle day 3\""),
                performed.formatted(",\"performedAt\":\"2026-01-01T00:00:00+02:00\"")));

        assertEquals("2026-12-23T04:30:00Z", dated.at("/inputs/0/input/provenance/recordedAt").asString());
        assertEquals("2025-12-31T22:00:00Z",
                dated.at("/inputs/1/input/investigationLifecycle/performedAt").asString());
        assertEquals("Collected 12 March, cycle day 3",
                dated.at("/inputs/0/input/provenance/methodOrContext").asString());
        assertTrue(undated.toString().contains("TIMING_NOT_RECORDED"));
        assertEquals(withoutTimingLimitation(evaluation(undated)), withoutTimingLimitation(evaluation(dated)));
        for (String invalid : List.of("2026-12-22", "2026-12-22T10:00:00", "12 March")) {
            assertEquals(List.of("INVALID_VALUE /partnerOne/inputs/0/provenance/recordedAt"),
                    api.errors(caseOf(finding.replace("\"origin\":\"CLINICIAN_OBSERVED\"",
                            "\"origin\":\"CLINICIAN_OBSERVED\",\"recordedAt\":\"" + invalid + "\""))));
        }
    }

    @Test
    void responsesContainNoScoreOrInterpretationProperty() {
        Set<String> names = new TreeSet<>();
        collectNames(api.assess(caseOf(dysmenorrhea("a", "POSITIVE", ONE), menstrual("m", "OLIGOMENORRHEA", ONE),
                notPerformed("u", "investigation.pelvic_ultrasound", ONE), lab("t", "9", "\"unit\":\"x\"",
                        "\"referenceRange\":{\"low\":1,\"high\":2,\"unit\":\"y\"}"))), names);
        // The approved names of the counted criterion (contract 7.8 and 16.2). They count findings, not evidence.
        names.removeAll(Set.of("requiredCount", "notCounted", "cannotCount", "countsAs"));
        for (String name : names) {
            assertFalse(name.toLowerCase().matches(".*(score|rank|probab|percent|likel|weight|priorit|urgen|count|"
                    + "abnormal|normal|inrange|flag|user|account|email|password|token|patientname).*"), name);
        }
    }

    @Test
    void protocolErrorsAreStructuredForEveryApiPath() {
        String valid = caseOf(dysmenorrhea("a", "POSITIVE", ONE));
        assertError(415, "UNSUPPORTED_MEDIA_TYPE", api.send("POST", ApiClient.PATH, valid, Map.of("Content-Type", "text/plain")));
        assertError(415, "UNSUPPORTED_MEDIA_TYPE", api.send("POST", ApiClient.PATH, valid, Map.of()));
        assertError(406, "NOT_ACCEPTABLE", api.send("POST", ApiClient.PATH, valid,
                Map.of("Content-Type", "application/json", "Accept", "text/html")));
        assertError(400, "MALFORMED_REQUEST", api.post(""));
        assertError(400, "MALFORMED_REQUEST", api.post("{\"caseId\":\"SECRET"));
        for (String method : List.of("GET", "PUT", "PATCH", "DELETE")) {
            var response = api.send(method, ApiClient.PATH, valid, Map.of("Content-Type", "application/json"));
            assertError(405, "METHOD_NOT_ALLOWED", response);
            assertEquals("POST", response.headers().firstValue("Allow").orElseThrow());
        }
        for (String path : List.of("/api", "/api/", "/api/assessments", "/api/assessments/case-1",
                "/api/assessments/evaluate/case-1", "/%61pi/unknown")) {
            for (String method : List.of("GET", "POST")) {
                assertError(404, "NOT_FOUND", api.send(method, path, valid, Map.of("Content-Type", "application/json")));
            }
        }
    }

    @Test
    void corsAllowsOnlyTheConfiguredOrigin() {
        Map<String, String> preflight = Map.of("Access-Control-Request-Method", "POST",
                "Access-Control-Request-Headers", "content-type");
        var allowed = api.send("OPTIONS", ApiClient.PATH, null, with(preflight, "Origin", "http://localhost:4200"));
        assertEquals(200, allowed.statusCode());
        assertEquals("http://localhost:4200", allowed.headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
        assertEquals("POST", allowed.headers().firstValue("Access-Control-Allow-Methods").orElseThrow());
        assertEquals("content-type", allowed.headers().firstValue("Access-Control-Allow-Headers").orElseThrow());
        assertTrue(allowed.headers().firstValue("Access-Control-Allow-Credentials").isEmpty());

        for (String origin : List.of("http://127.0.0.1:4200", "http://localhost:4201", "https://localhost:4200",
                "http://example.com", "null")) {
            var rejected = api.send("OPTIONS", ApiClient.PATH, null, with(preflight, "Origin", origin));
            assertEquals(403, rejected.statusCode(), origin);
            assertTrue(rejected.headers().firstValue("Access-Control-Allow-Origin").isEmpty());
            assertEquals(403, api.send("POST", ApiClient.PATH, caseOf(),
                    Map.of("Content-Type", "application/json", "Origin", origin)).statusCode());
        }
        assertEquals(403, api.send("OPTIONS", ApiClient.PATH, null, Map.of("Origin", "http://localhost:4200",
                "Access-Control-Request-Method", "DELETE")).statusCode());
        assertEquals(403, api.send("OPTIONS", ApiClient.PATH, null, with(with(preflight, "Origin",
                "http://localhost:4200"), "Access-Control-Request-Headers", "authorization")).statusCode());

        for (String body : List.of(caseOf(), "{")) {
            var response = api.send("POST", ApiClient.PATH, body,
                    Map.of("Content-Type", "application/json", "Origin", "http://localhost:4200"));
            assertEquals("http://localhost:4200",
                    response.headers().firstValue("Access-Control-Allow-Origin").orElseThrow());
            assertTrue(response.headers().firstValue("Access-Control-Expose-Headers").isEmpty());
        }
    }

    @Test
    void healthShowsOnlyItsStatusAndNoOtherEndpointExists() {
        assertEquals("{\"status\":\"UP\"}", api.send("GET", "/actuator/health", null, Map.of()).body());
        for (String path : List.of("", "/env", "/configprops", "/beans", "/info", "/mappings", "/loggers",
                "/heapdump", "/health/diskSpace", "/health/liveness")) {
            assertEquals(404, api.send("GET", "/actuator" + path, null, Map.of()).statusCode(), path);
        }
    }

    @Test
    void nothingSubmittedIsLoggedOrRepeatedInErrors(CapturedOutput output) {
        String secret = "SECRET";
        String record = input("SECRET-id", "SECRET.concept", "POSITIVE", ONE, "\"value\":\"SECRET-value\"",
                "\"unit\":\"SECRET-unit\"").replace("\"CLINICIAN_OBSERVED\"",
                        "\"CLINICIAN_OBSERVED\",\"sourceDescription\":\"SECRET-text\"");
        String valid = caseWithId("SECRET-case", record);
        assertEquals(200, api.post(valid).statusCode());
        for (String body : List.of(valid.substring(0, valid.length() - 1), valid + "SECRET",
                valid.replace("\"POSITIVE\"", "\"SECRET-state\""), valid.replace("\"SECRET-unit\"", "{\"SECRET\":1}"),
                valid.replace("\"value\"", "\"valueAsRecorded\":\"SECRET\",\"value\""),
                valid.replace(ONE, TWO), caseWithId("SECRET-case", record, record), "SECRET", "\"SECRET\"")) {
            var response = api.post(body);
            assertEquals(400, response.statusCode());
            assertFalse(response.body().replaceAll("\"(path|inputId)\":\"[^\"]*\"", "").contains(secret),
                    response.body());
        }
        api.send("GET", "/api/assessments/SECRET-case?SECRET=1", null, Map.of());
        api.send("POST", ApiClient.PATH, valid, Map.of("Content-Type", "SECRET/SECRET"));
        api.send("POST", ApiClient.PATH, valid, Map.of("Content-Type", "SECRET"));

        assertFalse(output.getAll().contains(secret), output.getAll());
        assertTrue(output.getAll().contains("status=400 code=VALIDATION_FAILED"));
    }

    @Test
    void noSessionOrCookieIsCreated() {
        var response = api.post(caseOf(dysmenorrhea("a", "POSITIVE", ONE)));
        assertTrue(response.headers().firstValue("Set-Cookie").isEmpty());
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElseThrow());
    }

    private static void assertError(int status, String code, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response.body());
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElseThrow());
        JsonNode error = ApiJson.MAPPER.readTree(response.body());
        assertEquals(Set.of("code", "message", "errors"), Set.copyOf(error.propertyNames()));
        assertEquals(code, error.get("code").asString());
        assertEquals("[]", error.get("errors").toString());
        assertFalse(response.body().contains("SECRET"));
    }

    /** Everything the reasoning produced, without the echoed records and their validation issues. */
    private static String outcome(JsonNode response, String edgeId) {
        return response.at("/relationships/reached").valueStream()
                .filter(edge -> edge.path("edgeId").asString().equals(edgeId)).findFirst().orElseThrow()
                .path("outcome").asString();
    }

    private static String evaluation(JsonNode response) {
        var copy = (tools.jackson.databind.node.ObjectNode) response.deepCopy();
        copy.remove(List.of("inputs", "validationIssues"));
        return copy.toString();
    }

    private static String withoutTimingLimitation(String evaluation) {
        return evaluation.replaceAll("\\{\"code\":\"TIMING_NOT_RECORDED\",\"relatedIds\":\\[\"u\"]},?", "")
                .replace("},]", "}]");
    }

    private static void collectNames(JsonNode node, Set<String> names) {
        names.addAll(node.propertyNames());
        node.forEach(child -> collectNames(child, names));
    }

    private static List<String> inputIds(JsonNode response) {
        return response.get("inputs").valueStream().map(use -> use.at("/input/id").asString()).toList();
    }

    private static List<String> candidateIds(JsonNode response) {
        return response.get("candidates").valueStream().map(item -> item.at("/node/id").asString()).toList();
    }

    private static Map<String, String> with(Map<String, String> headers, String name, String value) {
        Map<String, String> all = new java.util.HashMap<>(headers);
        all.put(name, value);
        return all;
    }
}
