package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleMatrixTests;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AssessmentRequestValidationTests {

    private static final AssessmentRequestReader READER = new AssessmentRequestReader();

    @Autowired
    private AssessmentService service;
    @Autowired
    private StructuredValueValidator structuredValues;

    @Test
    void completeCaseIsReadWithoutLoss() {
        AssessmentRequest request = accept("""
                {"caseId":" Case/1 ","evaluationContext":{"evaluatedAt":"2026-12-23T12:00:00+01:00","description":"d"},
                 "partnerOne":{"inputs":[{"id":"a","concept":"lab.tsh_result","state":"POSITIVE","value":5.20,
                   "valueAsRecorded":"5,20","unit":"mIU/L","referenceRange":{"low":0.40,"high":4.0,"unit":"u","text":"t"},
                   "attribution":{"subject":"PARTNER_ONE","reportedPartnerLabel":{"label":"FEMALE_PARTNER","sourceText":"she"}},
                   "provenance":{"origin":"LABORATORY_REPORTED","sourceDescription":"s","sourceReference":"r",
                     "recordedAt":"2026-12-22T10:00:00Z","methodOrContext":"cycle day 3"}},%s]},
                 "partnerTwo":{"inputs":[]},"couple":{"inputs":[]},"unresolvedInputs":[]}""".formatted(ApiFixtures.AGE));
        assertEquals(" Case/1 ", request.caseId());
        assertEquals(Instant.parse("2026-12-23T11:00:00Z"), request.evaluationContext().evaluatedAt());
        ClinicalInputDto input = request.partnerOne().inputs().getFirst();
        assertEquals("5.20", input.value().toString());
        assertEquals("5,20", input.valueAsRecorded());
        assertEquals("0.40", input.referenceRange().low().toString());
        assertEquals("cycle day 3", input.provenance().methodOrContext());
        assertEquals(input, ClinicalCaseMapper.toDto(ClinicalCaseMapper.toCase(request).allInputs().getFirst()));
    }

    @Test
    void everyInformationStateIsAcceptedUnchanged() {
        for (InformationState state : InformationState.values()) {
            assertEquals(state, accept(caseOf(dysmenorrhea("a", state.name(), ONE)))
                    .partnerOne().inputs().getFirst().state());
        }
    }

    @Test
    void malformedJsonAndDuplicatePropertiesAreRejected() {
        String valid = caseOf(dysmenorrhea("a", "POSITIVE", ONE));
        for (String body : List.of("", "  ", "{", "{} {}", "{\"caseId\":NaN}", valid + "x",
                valid.replace("\"caseId\"", "\"caseId\":\"x\",\"caseId\""),
                caseOf(dysmenorrhea("a", "POSITIVE", ONE)).replace("\"id\":\"a\"", "\"id\":\"a\",\"id\":\"b\""),
                caseOf(lab("a", "{\"k\":1}")).replace("\"k\":1", "\"k\":1,\"k\":2"))) {
            var failure = assertThrows(InvalidRequestException.class, () -> READER.read(bytes(body)), body);
            assertEquals(ApiError.Code.MALFORMED_REQUEST, failure.error().code(), body);
            assertTrue(failure.error().errors().isEmpty());
            assertNull(failure.getCause());
        }
        assertThrows(InvalidRequestException.class, () -> READER.read(null));
    }

    @Test
    void structuralErrorsAreReportedTogetherWithTheirPaths() {
        assertEquals(List.of("REQUIRED /caseId", "REQUIRED /partnerOne", "REQUIRED /partnerTwo",
                "REQUIRED /couple", "REQUIRED /unresolvedInputs"), reject("{}"));
        assertEquals(List.of("INVALID_TYPE "), reject("[]"));
        assertEquals(List.of("INVALID_TYPE "), reject("null"));
        assertEquals(List.of("UNKNOWN_PROPERTY /name~1x", "REQUIRED /caseId", "INVALID_VALUE /evaluationContext/evaluatedAt",
                "REQUIRED /partnerOne/inputs", "INVALID_TYPE /partnerTwo", "INVALID_TYPE /couple/inputs/0",
                "INVALID_TYPE /unresolvedInputs"), reject("""
                {"name/x":1,"caseId":" ","evaluationContext":{"evaluatedAt":"2026-12-23"},"partnerOne":{"inputs":null},
                 "partnerTwo":[],"couple":{"inputs":[null]},"unresolvedInputs":{}}"""));
        assertEquals(List.of("UNKNOWN_PROPERTY /partnerOne/inputs/0/score a", "INVALID_TYPE /partnerOne/inputs/0/valueAsRecorded a",
                "REQUIRED /partnerOne/inputs/0/concept a", "INVALID_VALUE /partnerOne/inputs/0/state a",
                "INVALID_VALUE /partnerOne/inputs/0/attribution/subject a",
                "REQUIRED /partnerOne/inputs/0/attribution/reportedPartnerLabel/label a",
                "REQUIRED /partnerOne/inputs/0/attribution/reportedPartnerLabel/sourceText a",
                "REQUIRED /partnerOne/inputs/0/provenance/origin a", "INVALID_TYPE /partnerOne/inputs/0/unit a",
                "UNKNOWN_PROPERTY /partnerOne/inputs/0/referenceRange/mean a",
                "INVALID_TYPE /partnerOne/inputs/0/referenceRange/low a",
                "INVALID_VALUE /partnerOne/inputs/0/investigationLifecycle/performance a",
                "INVALID_VALUE /partnerOne/inputs/0/investigationLifecycle/performedAt a"), reject("""
                {"caseId":"c","partnerOne":{"inputs":[{"id":"a","concept":null,"state":"positive","score":1,"unit":5,
                  "valueAsRecorded":5,"attribution":{"subject":"WIFE","reportedPartnerLabel":{"sourceText":" "}},
                  "provenance":{},"referenceRange":{"low":"1","mean":2},
                  "investigationLifecycle":{"performance":"DONE","performedAt":"2026-12-23T10:00:00"}}]},
                 "partnerTwo":{"inputs":[]},"couple":{"inputs":[]},"unresolvedInputs":[]}"""));
    }

    @Test
    void explicitNullMeansNotSuppliedOnlyForPropertiesAndIsKeptInsideAValue() {
        String nulls = caseOf(input("a", "investigation.pelvic_ultrasound", "NOT_ASSESSED", ONE, "\"value\":null",
                "\"valueAsRecorded\":null", "\"unit\":null", "\"referenceRange\":null",
                "\"classificationProvenance\":null", "\"investigationLifecycle\":{\"applicability\":null,"
                        + "\"performance\":\"NOT_PERFORMED\",\"resultAvailability\":null,\"performedAt\":null}"));
        ClinicalInputDto input = accept(nulls).partnerOne().inputs().getFirst();
        assertNull(input.value());
        assertNull(input.investigationLifecycle().resultAvailability());

        ClinicalInputDto nested = accept(caseOf(outsideTheCatalog("b", "{\"reported\":null,\"other\":[null]}")))
                .partnerOne().inputs().getFirst();
        assertEquals("{\"reported\":null,\"other\":[null]}", nested.value().toString());

        assertEquals(List.of("REQUIRED /partnerOne/inputs/0/state c"),
                reject(replaceFirst(caseOf(dysmenorrhea("c", "POSITIVE", ONE)), "\"POSITIVE\"", "null")));
        assertNull(accept(caseOf(lab("d", "1"))).partnerOne().inputs().getFirst().referenceRange());
        assertNotNull(accept(caseOf(lab("d", "1", "\"referenceRange\":{}")))
                .partnerOne().inputs().getFirst().referenceRange());
    }

    @Test
    void duplicateIdentifiersAreRejectedAcrossTheWholeCase() {
        String one = dysmenorrhea("x", "POSITIVE", ONE);
        assertEquals(List.of("DUPLICATE_INPUT_ID /partnerOne/inputs/1/id x",
                "DUPLICATE_INPUT_ID /partnerOne/inputs/2/id x"), reject(caseOf(one, one, one)));
        assertEquals(List.of("DUPLICATE_INPUT_ID /partnerTwo/inputs/0/id x"),
                reject(caseOf(one, dysmenorrhea("x", "POSITIVE", TWO))));
        assertEquals(List.of("DUPLICATE_INPUT_ID /couple/inputs/0/id x",
                "DUPLICATE_INPUT_ID /unresolvedInputs/0/id x"),
                reject(caseOf(one, dysmenorrhea("x", "UNKNOWN", COUPLE), dysmenorrhea("x", "UNKNOWN", UNRESOLVED))));
    }

    @Test
    void contradictoryAttributionIsRejectedAndNotReassigned() {
        for (String subject : List.of(TWO, COUPLE, UNRESOLVED)) {
            assertEquals(List.of("SUBJECT_ATTRIBUTION_MISMATCH /partnerOne/inputs/0/attribution/subject x"),
                    reject(replaceFirst(caseOf(dysmenorrhea("x", "POSITIVE", ONE)), ONE, subject)), subject);
        }
        assertEquals(List.of("SUBJECT_ATTRIBUTION_MISMATCH /unresolvedInputs/0/attribution/subject x"),
                reject(caseOf(dysmenorrhea("x", "POSITIVE", UNRESOLVED)).replace(UNRESOLVED, ONE)));
        String label = ",\"reportedPartnerLabel\":{\"label\":\"MALE_PARTNER\",\"sourceText\":\"he\"}}";
        assertEquals(List.of("PARTNER_LABEL_ON_COUPLE_INPUT /couple/inputs/0/attribution/reportedPartnerLabel x"),
                reject(caseOf(dysmenorrhea("x", "POSITIVE", COUPLE)
                        .replace("\"COUPLE\"}", "\"COUPLE\"" + label))));
        accept(caseOf(dysmenorrhea("x", "POSITIVE", UNRESOLVED)
                .replace("\"UNRESOLVED\"}", "\"UNRESOLVED\"" + label)));
    }

    @Test
    void aLabelThatContradictsTheFixedRoleIsRejectedAndNeverMovesTheRecord() {
        for (String[] role : new String[][] {{ONE, "partnerOne", "FEMALE_PARTNER", "MALE_PARTNER"},
                {TWO, "partnerTwo", "MALE_PARTNER", "FEMALE_PARTNER"}}) {
            String request = caseOf(input("x", "symptom.acne", "UNKNOWN", role[0]));
            String plain = "\"" + role[0] + "\"}";
            String labeled = "\"" + role[0] + "\",\"reportedPartnerLabel\":{\"label\":\"%s\",\"sourceText\":\"text\"}}";
            accept(replaceFirst(request, plain, labeled.formatted(role[2])));
            assertEquals(List.of("PARTNER_LABEL_ROLE_MISMATCH /" + role[1]
                            + "/inputs/0/attribution/reportedPartnerLabel/label x"),
                    reject(replaceFirst(request, plain, labeled.formatted(role[3]))));
        }
    }

    @Test
    void everyLifecycleCombinationGetsTheApprovedVerdict() {
        for (String concept : List.of("investigation.semen_analysis", "imaging.uterine_structural_report",
                "not.in.catalog")) {
            for (var combination : InvestigationLifecycleMatrixTests.combinations(concept)) {
                var expected = service.lifecycleViolations(combination.input()).stream()
                        .map(violation -> violation.rule()).toList();
                String body = caseOf(ApiFixtures.withChoice(combination.input()).toString());
                boolean lacksItsResult = ApiFixtures.lacksItsResult(combination.input());
                if (combination.approved() && !lacksItsResult) {
                    accept(body);
                } else {
                    var failure = assertThrows(InvalidRequestException.class, () -> validate(body), body);
                    var errors = failure.error().errors().stream()
                            .filter(entry -> entry.code() != ApiError.EntryCode.RESULT_NOT_SUPPLIED).toList();
                    assertEquals(lacksItsResult ? 1 : 0, failure.error().errors().size() - errors.size());
                    assertEquals(expected, errors.stream().map(ApiError.Entry::rule).toList());
                    assertTrue(errors.stream().allMatch(entry ->
                            entry.code() == ApiError.EntryCode.CONTRADICTORY_INVESTIGATION_LIFECYCLE
                                    && entry.path().equals("/partnerOne/inputs/0/investigationLifecycle")));
                }
            }
        }
    }

    @Test
    void notApplicableInvestigationMustStateItsApplicability() {
        String concept = "investigation.pelvic_ultrasound";
        accept(caseOf(input("x", concept, "NOT_APPLICABLE", TWO,
                "\"investigationLifecycle\":{\"applicability\":\"KNOWN_NOT_APPLICABLE\"}")));
        assertEquals(List.of("CONTRADICTORY_INVESTIGATION_LIFECYCLE /partnerTwo/inputs/0 x L8"),
                reject(caseOf(input("x", concept, "NOT_APPLICABLE", TWO))));
        assertEquals(List.of("CONTRADICTORY_INVESTIGATION_LIFECYCLE /partnerTwo/inputs/0/investigationLifecycle x L8"),
                reject(caseOf(input("x", concept, "NOT_APPLICABLE", TWO, "\"investigationLifecycle\":{}"))));
        accept(caseOf(dysmenorrhea("x", "NOT_APPLICABLE", TWO)));
    }

    @Test
    void originalDecimalTextMustBeUnambiguousAndEqualToTheValue() {
        for (String[] pair : new String[][] {{"5.2", "5.20"}, {"5.2", "5,20"}, {"0.125", "0,125"},
                {"1234.5", "1234,5"}, {"1.234", "1.234"}, {"-5", "-5.0"}, {"5000", "5e3"}, {"5.20", "+5.2"}}) {
            assertEquals(pair[1], accept(recorded(pair[0], pair[1])).partnerOne().inputs().getFirst()
                    .valueAsRecorded());
        }
        for (String[] pair : new String[][] {{"5.2", "5.21"}, {"5.2", "5,21"}, {"1234", "1.234"}}) {
            assertEquals(List.of("VALUE_AS_RECORDED_MISMATCH /partnerOne/inputs/0/valueAsRecorded a"),
                    reject(recorded(pair[0], pair[1])));
        }
        for (String[] pair : new String[][] {{"1.234", "1,234"}, {"1234", "1,234"}, {"-12.5", "-12,500"},
                {"1234.5", "1,234.5"}, {"1234.5", "1.234,5"}, {"1234", "1 234"}, {"5.2", "5.20 mIU/L"},
                {"5.2", ""}, {"5", "5."}, {"0.5", ",5"}, {"5", "\u0665"}, {"1", "1e99999999999"}}) {
            assertEquals(List.of("INVALID_VALUE /partnerOne/inputs/0/valueAsRecorded a"),
                    reject(recorded(pair[0], pair[1])), pair[1]);
        }
        for (String value : List.of("\"5.2\"", "null", "{\"v\":5.2}")) {
            assertEquals(List.of("VALUE_AS_RECORDED_WITHOUT_NUMERIC_VALUE /partnerOne/inputs/0/valueAsRecorded a"),
                    reject(recorded(value, "5.2")));
        }
    }

    @Test
    void contradictionsAreReportedTogetherButOnlyAfterTheStructureIsValid() {
        String first = notPerformed("x", "investigation.pelvic_ultrasound", ONE);
        String second = notPerformed("x", "investigation.semen_analysis", ONE)
                .replace("NO_RESULT_RECORD", "AVAILABLE").replace(ONE, TWO);
        assertEquals(List.of("DUPLICATE_INPUT_ID /partnerOne/inputs/1/id x",
                "SUBJECT_ATTRIBUTION_MISMATCH /partnerOne/inputs/1/attribution/subject x",
                "CONTRADICTORY_INVESTIGATION_LIFECYCLE /partnerOne/inputs/1/investigationLifecycle x L1",
                "CONTRADICTORY_INVESTIGATION_LIFECYCLE /partnerOne/inputs/1/investigationLifecycle x L4"),
                reject(inPartnerOne(first, second)));
        assertEquals(List.of("REQUIRED /caseId"), reject(inPartnerOne(first, second).replace("\"c\"", "\"\"")));
    }

    /** API-077 and Clinical Input Model 6.6. */
    @Test
    void partnerOneNeedsExactlyOneUsableAge() {
        for (String usable : List.of("10", "29", "17.9", "100", "1.80e1")) {
            accept(onlyAge("POSITIVE", "\"value\":" + usable));
            accept(onlyAge("POSITIVE", "\"value\":" + usable, "\"unit\":\"years\""));
        }
        accept(onlyAge("POSITIVE", "\"value\":29", "\"unit\":\" \""));
        accept(onlyAge("POSITIVE", "\"value\":29", "\"unit\":null"));

        List<String> unusable = List.of("AGE_REQUIRED /partnerOne/inputs/0 age");
        for (InformationState state : InformationState.values()) {
            if (state == InformationState.POSITIVE) continue;
            assertEquals(unusable, reject(onlyAge(state.name(), "\"value\":29")), state.name());
        }
        for (String value : List.of("0", "0.0", "-29", "9.9", "100.1")) {
            assertEquals(List.of("VALUE_OUT_OF_LIMITS /partnerOne/inputs/0/value age"),
                    reject(onlyAge("POSITIVE", "\"value\":" + value)), value);
        }
        for (String value : List.of("null", "\"about thirty\"", "\"28-32\"", "\"1997-03-01\"",
                "{\"low\":28,\"high\":32}", "[29]", "true", "{}")) {
            assertEquals(unusable, reject(onlyAge("POSITIVE", "\"value\":" + value)), value);
        }
        assertEquals(unusable, reject(onlyAge("POSITIVE")));
        for (String unit : List.of("months", "days", "Years old")) {
            assertEquals(unusable, reject(onlyAge("POSITIVE", "\"value\":48", "\"unit\":\"" + unit + "\"")), unit);
        }
    }

    @Test
    void anAgeOfAnyoneElseIsNeverUsedForPartnerOne() {
        List<String> missing = List.of("AGE_REQUIRED /partnerOne/inputs");
        assertEquals(missing, reject(ApiFixtures.caseExactly("c")));
        for (String subject : List.of(TWO, COUPLE, UNRESOLVED)) {
            String other = input("x", "person.age", "POSITIVE", subject, "\"value\":34");
            assertEquals(missing, reject(ApiFixtures.caseExactly("c", other)), subject);
            accept(caseOf(other));
        }
    }

    @Test
    void everyFurtherAgeOfPartnerOneIsReported() {
        String second = input("age2", "person.age", "POSITIVE", ONE, "\"value\":29");
        String third = input("age3", "person.age", "UNKNOWN", ONE);
        assertEquals(List.of("AGE_NOT_UNIQUE /partnerOne/inputs/1 age2"),
                reject(ApiFixtures.caseExactly("c", ApiFixtures.AGE, second)));
        assertEquals(List.of("AGE_REQUIRED /partnerOne/inputs/0 age3", "AGE_NOT_UNIQUE /partnerOne/inputs/1 age2",
                "AGE_NOT_UNIQUE /partnerOne/inputs/2 added-age"),
                reject(ApiFixtures.caseExactly("c", third, second, ApiFixtures.AGE)));
    }

    @Test
    void theAgeIsReportedTogetherWithTheOtherContradictions() {
        String finding = dysmenorrhea("x", "POSITIVE", ONE);
        assertEquals(List.of("DUPLICATE_INPUT_ID /partnerOne/inputs/1/id x",
                "REPORTED_VALUE_MISMATCH /partnerTwo/inputs/0/value/reportedValue y",
                "AGE_REQUIRED /partnerOne/inputs"),
                reject(ApiFixtures.caseExactly("c", finding, finding,
                        reported("y", TWO, "5.2", "\"5.3\""))));
    }

    /** API-074. Only two numbers that differ are a contradiction. Every accepted text is kept. */
    @Test
    void aReportedValueMustNotContradictItsOriginalText() {
        for (String[] pair : new String[][] {{"5.20", "\"5.2\""}, {"5.2", "\"5,20\""}, {"5.2", "\" 5.2 \""},
                {"5.2", "5.20"}, {"5000", "\"5e3\""}, {"0.5", "\"<0.5\""}, {"1234", "\"1,234\""},
                {"5.2", "\"5.2 mIU/L\""}, {"5.2", "\"\""}, {"5.2", "null"}, {"\"5.2\"", "\"5.3\""}}) {
            ClinicalInputDto input = accept(caseOf(reported("a", ONE, pair[0], pair[1])))
                    .partnerOne().inputs().getFirst();
            assertEquals("{\"reportedValue\":" + pair[0] + ",\"reportedDetails\":" + pair[1] + "}",
                    input.value().toString());
        }
        accept(caseOf(outsideTheCatalog("a", "{\"reportedValue\":5.2}")));
        for (String[] pair : new String[][] {{"5.2", "\"5.21\""}, {"5.2", "\"52\""},
                {"5.2", "6"}, {"1234", "\"1.234\""}}) {
            assertEquals(List.of("REPORTED_VALUE_MISMATCH /partnerOne/inputs/0/value/reportedValue a"),
                    reject(caseOf(reported("a", ONE, pair[0], pair[1]))), pair[1]);
        }
    }

    private static String reported(String id, String subject, String value, String details) {
        return input(id, "lab.free_t4_result", "POSITIVE", subject, "\"value\":{\"reportedValue\":" + value
                + ",\"reportedDetails\":" + details + "}");
    }

    /** These rules hold for every input. The structured forms of the catalog are in StructuredValueTests. */
    private static String outsideTheCatalog(String id, String value, String... extra) {
        return lab(id, value, extra).replace("lab.tsh_result", "lab.free_t4_result");
    }

    private static String onlyAge(String state, String... extra) {
        return ApiFixtures.caseExactly("c", input("age", "person.age", state, ONE, extra));
    }

    private static String inPartnerOne(String... inputs) {
        return "{\"caseId\":\"c\",\"partnerOne\":{\"inputs\":[" + String.join(",", inputs) + "," + ApiFixtures.AGE
                + "]},\"partnerTwo\":{\"inputs\":[]},\"couple\":{\"inputs\":[]},\"unresolvedInputs\":[]}";
    }

    private static String recorded(String value, String text) {
        return inPartnerOne(outsideTheCatalog("a", value, "\"valueAsRecorded\":\"" + text + "\""));
    }

    private AssessmentRequest accept(String body) {
        return validate(body);
    }

    private AssessmentRequest validate(String body) {
        AssessmentRequest request = READER.read(bytes(body));
        new AssessmentRequestValidator(service, structuredValues).validate(request);
        return request;
    }

    /** Returns "code path inputId rule" for each error, leaving out absent parts. */
    private List<String> reject(String body) {
        var failure = assertThrows(InvalidRequestException.class, () -> validate(body), body);
        assertEquals(ApiError.Code.VALIDATION_FAILED, failure.error().code());
        List<String> entries = new ArrayList<>();
        for (ApiError.Entry entry : failure.error().errors()) {
            entries.add(entry.code() + " " + entry.path() + (entry.inputId() == null ? "" : " " + entry.inputId())
                    + (entry.rule() == null ? "" : " " + entry.rule()));
        }
        return entries;
    }
}
