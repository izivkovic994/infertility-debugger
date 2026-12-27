package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;

import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules;
import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules.Form;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/** TASK-069: structured answers (Guided Doctor Input amendment, Section 11), and descriptions (TASK-071). */
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
class StructuredValueTests {

    private static final String SEMEN = "investigation.semen_analysis";
    private static final String TSH = "lab.tsh_result";
    private static final String TRYING = input("t", "couple.trying_duration", "POSITIVE", COUPLE,
            "\"value\":14", "\"unit\":\"months\"");
    private static final Path RECORDS_BEFORE = Path.of("src", "test", "resources", "vignette-validation",
            "records-before-guided-input.json");
    /** What the guided input amendment, Section 9, allows as an answer taken from the wording. */
    private static final Map<String, String> STATED = Map.ofEntries(
            Map.entry("BMI 31", "31"), Map.entry("BMI 18", "18"),
            Map.entry("gaining weight", "{\"classification\":\"GAIN\"}"),
            Map.entry("confirms ovulation", "{\"classification\":\"CONFIRMS_OVULATION\"}"),
            Map.entry("Periods every 35 to 60 days", "{\"shortestCycleDays\":35,\"longestCycleDays\":60}"),
            Map.entry("Regular 28-day cycles", "{\"shortestCycleDays\":28,\"longestCycleDays\":28}"),
            Map.entry("Regular 28-day cycles; heavy periods for 2 years",
                    "{\"shortestCycleDays\":28,\"longestCycleDays\":28}"));
    /** The answers that the Project Owner added to the vignettes (case files amendment, Section 5). */
    private static final Map<String, String> ADDED = Map.ofEntries(
            Map.entry("1 history.menstrual_pattern", "OLIGOMENORRHEA"),
            Map.entry("2 history.menstrual_pattern", "AMENORRHEA"),
            Map.entry("3 history.menstrual_pattern", "IRREGULAR"),
            Map.entry("4 history.menstrual_pattern", "REGULAR"), Map.entry("5 history.menstrual_pattern", "REGULAR"),
            Map.entry("6 history.menstrual_pattern", "REGULAR"), Map.entry("7 history.menstrual_pattern", "REGULAR"),
            Map.entry("1 " + SEMEN, "WITHIN_WHO_REFERENCE"), Map.entry("2 " + SEMEN, "WITHIN_WHO_REFERENCE"),
            Map.entry("3 " + SEMEN, "WITHIN_WHO_REFERENCE"), Map.entry("5 " + SEMEN, "WITHIN_WHO_REFERENCE"),
            Map.entry("6 " + SEMEN, "WITHIN_WHO_REFERENCE"), Map.entry("2 " + TSH, "NORMAL"),
            Map.entry("6 investigation.tubal_patency_assessment", "OPEN"),
            Map.entry("7 investigation.tubal_patency_assessment", "OPEN"),
            Map.entry("6 imaging.uterine_structural_report", "AFFECTS_CAVITY"));
    private static final Map<String, String> DESCRIPTIONS = Map.ofEntries(
            Map.entry("1 imaging.pcom_report", "In both ovaries"),
            Map.entry("2 history.menstrual_pattern", "No period for 8 months"),
            Map.entry("3 history.menstrual_pattern", "For a year"),
            Map.entry("3 lab.prolactin_result", "Mildly raised"),
            Map.entry("4 history.menstrual_pattern", "Shortened from 29 to 24 days over two years"),
            Map.entry("4 lab.amh_result", "Low for her age"),
            Map.entry("5 history.chlamydia_treatment", "At 22"), Map.entry("5 history.ectopic_pregnancy", "At 27"),
            Map.entry("6 history.menstrual_pattern", "Heavy periods for 2 years"),
            Map.entry("6 imaging.uterine_structural_report", "3 cm fibroid bulging into the uterine cavity"),
            Map.entry("7 symptom.dysmenorrhea", "Severe"));

    @LocalServerPort
    private int port;
    @Autowired
    private ClinicalInputValueRules rules;
    @Autowired
    private VocabularyRegistry vocabulary;

    /** Criteria 3 to 6. "-" stands for a missing unit. */
    @ParameterizedTest
    @CsvSource({
            "person.age, 9.9, years, VALUE_OUT_OF_LIMITS", "person.age, 100.1, years, VALUE_OUT_OF_LIMITS",
            "person.age, 10, years, ok", "person.age, 17.9, -, ok", "person.age, 100, years, ok",
            "person.age, 30, months, UNIT_NOT_ALLOWED",
            "couple.trying_duration, 0, months, VALUE_OUT_OF_LIMITS",
            "couple.trying_duration, 30.1, years, VALUE_OUT_OF_LIMITS",
            "couple.trying_duration, 361, months, VALUE_OUT_OF_LIMITS",
            "couple.trying_duration, 0.5, years, ok", "couple.trying_duration, 30, years, ok",
            "couple.trying_duration, 360, months, ok", "couple.trying_duration, 14, -, UNIT_NOT_ALLOWED",
            "couple.trying_duration, 60, weeks, UNIT_NOT_ALLOWED",
            "context.bmi, 0, -, VALUE_OUT_OF_LIMITS", "context.bmi, 0.1, kg/m², ok", "context.bmi, 31, kg, UNIT_NOT_ALLOWED",
            "context.weight, 0, kg, VALUE_OUT_OF_LIMITS", "context.weight, 5000.5, lb, ok",
            "context.weight, 70, -, UNIT_NOT_ALLOWED", "context.weight, 70, stone, UNIT_NOT_ALLOWED",
            "assessment.antral_follicle_count, -1, -, VALUE_OUT_OF_LIMITS",
            "assessment.antral_follicle_count, 4.5, -, VALUE_OUT_OF_LIMITS",
            "assessment.antral_follicle_count, 0, -, ok", "assessment.antral_follicle_count, 4.0, -, ok",
            "assessment.antral_follicle_count, 4, mm, UNIT_NOT_ALLOWED",
            "lab.tsh_result, -0.1, mIU/L, VALUE_OUT_OF_LIMITS", "lab.tsh_result, 0, mIU/L, ok",
            "lab.tsh_result, 99999999999999999999.123456789012345678901, mIU/L, ok",
            "lab.tsh_result, 5.20, -, ok", "lab.tsh_result, 5.20, a unit of the report, ok"})
    void limitsAndUnitsOfNumbers(String concept, String number, String unit, String expected) {
        String subject = concept.startsWith("couple.") ? COUPLE : TWO;
        String record = unit.equals("-") ? input("x", concept, "POSITIVE", subject, "\"value\":" + number)
                : input("x", concept, "POSITIVE", subject, "\"value\":" + number, "\"unit\":\"" + unit + "\"");
        if (expected.equals("ok")) {
            JsonNode returned = returned(record);
            assertEquals(number, returned.get("value").toString());
            assertEquals(unit.equals("-") ? null : unit, returned.get("unit").asString(null));
        } else {
            String place = expected.startsWith("UNIT") ? "/unit" : "/value";
            assertEquals(List.of(expected + (subject.equals(TWO) ? " /partnerTwo" : " /couple") + "/inputs/0" + place),
                    api().errors(caseOf(record)));
        }
    }

    /** Criterion 8: text is never an answer, for any input of the catalog that has a structured form. */
    @Test
    void arbitraryTextIsRejectedForEveryStructuredInput() {
        int checked = 0;
        for (var rule : rules.rules()) {
            boolean text = rule.form() == Form.TEXT;
            String record = input("x", rule.inputKey(), "POSITIVE", UNRESOLVED, "\"value\":\"asdf\"");
            List<String> errors = text ? List.of() : api().errors(caseOf(record));
            if (text) api().assess(caseOf(record));
            else {
                assertTrue(errors.contains("VALUE_FORM_NOT_ALLOWED /unresolvedInputs/0/value"), rule.inputKey());
                assertFalse(api().post(caseOf(record)).body().contains("asdf"));
                checked++;
            }
        }
        assertEquals(35, checked);
    }

    /** Every choice of the vocabulary is accepted, and no other one. */
    @Test
    void onlyTheChoicesOfTheVocabularyAreAccepted() {
        int choices = 0;
        for (var rule : rules.rules()) {
            if (!rule.form().hasClassification()) continue;
            for (String choice : vocabulary.definition(rule.inputKey(), "/classification").recognizedValues()) {
                assertEquals(choice, returned(choice(rule.inputKey(), choice)).at("/value/classification").asString());
                choices++;
            }
            for (String unknown : List.of("normal", "CUTOFF", "")) {
                assertEquals(List.of("CHOICE_NOT_RECOGNIZED /partnerTwo/inputs/0/value/classification"),
                        api().errors(caseOf(choice(rule.inputKey(), unknown))), rule.inputKey());
            }
        }
        assertEquals(5 + 7 * 3 + 3 + 4 + 3 + 3 + 3, choices);
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "lab.tsh_result | {\"reportedValue\":0.5,\"comparator\":\"LESS_THAN\"} | ok",
            "lab.tsh_result | {\"reportedDetails\":\"5,20\",\"reportedValue\":5.2,\"classification\":\"RAISED\"} | ok",
            "lab.tsh_result | {\"reportedDetails\":\"0.10000000000000000000001\"} | ok",
            "lab.tsh_result | {\"comparator\":\"LESS_THAN\"} | VALUE_FORM_NOT_ALLOWED /comparator",
            "lab.tsh_result | {\"reportedValue\":1,\"comparator\":\"ABOUT\"} | CHOICE_NOT_RECOGNIZED /comparator",
            "lab.tsh_result | {\"reportedDetails\":\"raised\"} | VALUE_FORM_NOT_ALLOWED /reportedDetails",
            "lab.tsh_result | {\"reportedDetails\":\"<0.5\",\"reportedValue\":0.5} | VALUE_FORM_NOT_ALLOWED /reportedDetails",
            "lab.tsh_result | {\"reportedDetails\":\"-3\"} | VALUE_OUT_OF_LIMITS /reportedDetails",
            "lab.tsh_result | {\"reportedValue\":\"5\"} | VALUE_FORM_NOT_ALLOWED /reportedValue",
            "lab.tsh_result | {\"classification\":null} | VALUE_FORM_NOT_ALLOWED",
            "lab.tsh_result | {\"classification\":\"LOW\",\"text\":\"low\"} | VALUE_FORM_NOT_ALLOWED",
            "lab.tsh_result | {} | VALUE_FORM_NOT_ALLOWED",
            "lab.tsh_result | [1] | VALUE_FORM_NOT_ALLOWED",
            "lab.tsh_result | true | VALUE_FORM_NOT_ALLOWED",
            "history.menstrual_pattern | {\"shortestCycleDays\":35,\"longestCycleDays\":60} | ok",
            "history.menstrual_pattern | {\"shortestCycleDays\":28,\"longestCycleDays\":28} | ok",
            "history.menstrual_pattern | {\"longestCycleDays\":60} | ok",
            "history.menstrual_pattern | {\"shortestCycleDays\":60,\"longestCycleDays\":35} | VALUE_OUT_OF_LIMITS /shortestCycleDays",
            "history.menstrual_pattern | {\"shortestCycleDays\":0} | VALUE_OUT_OF_LIMITS /shortestCycleDays",
            "history.menstrual_pattern | {\"longestCycleDays\":28.5} | VALUE_OUT_OF_LIMITS /longestCycleDays",
            "history.menstrual_pattern | {\"reportedDetails\":\"irregular\"} | VALUE_FORM_NOT_ALLOWED",
            "symptom.acne | true | VALUE_FORM_NOT_ALLOWED",
            "investigation.pelvic_ultrasound | {\"classification\":\"UNCLEAR\"} | VALUE_FORM_NOT_ALLOWED",
            "context.weight_change | 3 | VALUE_FORM_NOT_ALLOWED",
            "context.reported_diet_exercise_training | 70 | VALUE_FORM_NOT_ALLOWED"})
    void theFormOfEachValue(String concept, String value, String expected) {
        String record = input("x", concept, "POSITIVE", TWO, "\"value\":" + value);
        if (expected.equals("ok")) {
            assertEquals(value, returned(record).get("value").toString());
        } else {
            String[] parts = expected.split(" ");
            assertEquals(List.of(parts[0] + " /partnerTwo/inputs/0/value" + (parts.length > 1 ? parts[1] : "")),
                    api().errors(caseOf(record)));
        }
    }

    @Test
    void theLimitsOfARangeFollowTheLimitsOfItsResult() {
        assertEquals(List.of("VALUE_OUT_OF_LIMITS /partnerOne/inputs/0/referenceRange/low",
                "VALUE_OUT_OF_LIMITS /partnerOne/inputs/0/referenceRange/high"),
                api().errors(caseOf(lab("a", "1", "\"referenceRange\":{\"low\":-2,\"high\":-1}"))));
    }

    /** API-080. A description does not say that a result exists. */
    @Test
    void aReportedResultNeedsAValueOrAPerformedInvestigation() {
        String missing = "RESULT_NOT_SUPPLIED /partnerTwo/inputs/0/value";
        for (String concept : List.of(TSH, "context.bmi", "context.weight_change", "history.menstrual_pattern", SEMEN)) {
            assertEquals(List.of(missing), api().errors(caseOf(input("x", concept, "POSITIVE", TWO))), concept);
            assertEquals(List.of(missing),
                    api().errors(caseOf(input("x", concept, "POSITIVE", TWO, "\"description\":\"normal\""))), concept);
            returned(input("x", concept, "UNKNOWN", TWO));
        }
        returned(input("x", SEMEN, "POSITIVE", TWO, "\"investigationLifecycle\":{\"performance\":\"PERFORMED\"}"));
        assertEquals(List.of("INVALID_VALUE /partnerTwo/inputs/0/description"),
                api().errors(caseOf(input("x", "symptom.acne", "POSITIVE", TWO, "\"description\":\" \""))));
    }

    @Test
    void allErrorsAreReturnedTogether() {
        assertEquals(List.of("VALUE_OUT_OF_LIMITS /partnerOne/inputs/0/value",
                "CHOICE_NOT_RECOGNIZED /partnerOne/inputs/1/value/classification",
                "UNIT_NOT_ALLOWED /couple/inputs/0/unit"),
                api().errors(caseOf(age(101, ONE), menstrual("m", "OFTEN", ONE),
                        input("t", "couple.trying_duration", "POSITIVE", COUPLE, "\"value\":14"))));
    }

    /** The two earlier names are unknown properties (case files amendment, Section 3). */
    @Test
    void theEarlierNamesAreRejected() {
        for (String property : List.of("note", "originalWording")) {
            assertEquals(List.of("UNKNOWN_PROPERTY /partnerTwo/inputs/0/" + property),
                    api().errors(caseOf(input("x", "symptom.acne", "POSITIVE", TWO, "\"" + property + "\":\"x\""))));
        }
    }

    /** CFC-012: with and without it, the assessment is the same apart from the description itself. */
    @Test
    void aDescriptionNeverChangesAnAssessment() {
        for (JsonNode vignette : recordsBefore()) {
            ObjectNode plain = request(vignette.get("case").asString());
            records(plain).forEach(record -> record.remove("description"));
            ObjectNode annotated = plain.deepCopy();
            for (ObjectNode record : records(annotated)) {
                record.put("description", "raised, abnormal, low, normal, both sides blocked, no period");
            }
            JsonNode response = api().assess(annotated.toString());
            response.get("inputs").forEach(use -> assertEquals(
                    "raised, abnormal, low, normal, both sides blocked, no period",
                    use.at("/input/description").asString()));
            JsonNode before = withoutTexts(api().assess(plain.toString()));
            assertEquals(before, withoutTexts(response), vignette.get("case").asString());
        }
    }

    /**
     * CFC-031 and CFC-032: the vignettes keep the records and answers that they had, and gain only the listed
     * answers and descriptions. The earlier records are stored as they were before the guided input.
     */
    @Test
    void theVignettesGainOnlyTheApprovedAnswersAndDescriptions() {
        int total = 0;
        Set<String> gained = new HashSet<>();
        for (JsonNode vignette : recordsBefore()) {
            String name = vignette.get("case").asString();
            if (!name.startsWith("interface-")) continue;
            String number = name.substring(name.length() - 1);
            List<ObjectNode> now = new ArrayList<>(records(request(name)));
            assertEquals(vignette.get("records").size(), now.size());
            for (JsonNode before : vignette.get("records")) {
                String concept = before.get("concept").asString().replace("context.body_weight",
                        before.path("text").asString("").startsWith("BMI") ? "context.bmi" : "context.weight_change");
                ObjectNode record = now.stream().filter(item -> item.get("concept").asString().equals(concept)
                        && item.at("/attribution/subject").equals(before.get("subject"))
                        && (!concept.equals("other.information") || item.get("value").equals(before.get("text"))))
                        .findFirst().orElseThrow(() -> new AssertionError(name + " " + before));
                now.remove(record);
                total++;
                assertEquals(before.get("state"), record.get("state"));
                assertEquals(before.get("provenance"), record.get("provenance"));
                assertEquals(before.get("investigationLifecycle"), record.get("investigationLifecycle"));
                assertAnswer(number + " " + concept, before, record, gained);
            }
        }
        assertEquals(62, total);
        Set<String> approved = new HashSet<>();
        ADDED.forEach((key, choice) -> approved.add(key + " " + choice));
        DESCRIPTIONS.forEach((key, text) -> approved.add(key + " " + text));
        assertEquals(approved, gained);
    }

    private static void assertAnswer(String key, JsonNode before, ObjectNode record, Set<String> gained) {
        String text = before.path("text").asString("");
        if (record.has("description")) gained.add(key + " " + record.get("description").asString());
        if (ADDED.containsKey(key)) {
            gained.add(key + " " + record.at("/value/classification").asString());
            ((ObjectNode) record.get("value")).remove("classification");
            if (record.get("value").isEmpty()) record.remove("value");
        }
        if (Set.of("context.reported_diet_exercise_training", "other.information").contains(key.substring(2))) {
            assertEquals(text, record.get("value").asString());
        } else if (key.endsWith("couple.trying_duration")) {
            assertEquals(text, record.get("value") + " " + record.get("unit").asString());
        } else if (STATED.containsKey(text)) {
            assertEquals(ApiJson.MAPPER.readTree(STATED.get(text)), record.get("value"));
        } else if (before.has("classification")) {
            assertEquals("{\"classification\":" + before.get("classification") + "}", record.get("value").toString());
        } else {
            assertEquals(before.path("number"), record.path("value"), key);
        }
    }

    /** Criterion 10: recorded without a classification, or performed without a result, is not suggested again. */
    @Test
    void aReportedOrPerformedTestIsNotSuggestedAgain() {
        assertTrue(suggested(TRYING).contains("SEMEN_ANALYSIS"));
        JsonNode reported = assess(TRYING, input("s", SEMEN, "POSITIVE", TWO,
                "\"investigationLifecycle\":{\"performance\":\"PERFORMED\"}"));
        assertFalse(suggested(reported).contains("SEMEN_ANALYSIS"));
        assertEquals("s", reported.at("/missingClassifications/0/inputId").asString());
        assertFalse(suggested(TRYING, input("s", SEMEN, "MISSING_NOT_RECORDED", TWO,
                "\"investigationLifecycle\":{\"performance\":\"PERFORMED\"}")).contains("SEMEN_ANALYSIS"));
        // A description says nothing, so the question stays open.
        assertTrue(suggested(TRYING, input("s", SEMEN, "MISSING_NOT_RECORDED", TWO,
                "\"description\":\"was normal last year\"")).contains("SEMEN_ANALYSIS"));
    }

    /** Criterion 12 and decision R6. */
    @Test
    void theInterpretationOfProgesteroneChangesOnlyItsOwnDisplay() {
        String irregular = menstrual("m", "IRREGULAR", ONE);
        assertTrue(suggested(irregular).contains("OVULATION_ASSESSMENT"));
        List<JsonNode> responses = new ArrayList<>();
        for (String choice : List.of("CONFIRMS_OVULATION", "DOES_NOT_ESTABLISH_OVULATION", "UNCLEAR")) {
            responses.add(assess(irregular, input("p", "lab.progesterone_result", "POSITIVE", ONE,
                    "\"value\":{\"classification\":\"" + choice + "\"}")));
        }
        Set<JsonNode> different = new HashSet<>();
        for (JsonNode response : responses) {
            assertFalse(suggested(response).contains("OVULATION_ASSESSMENT"));
            assertFalse(response.get("missingClassifications").toString().contains("\"p\""));
            different.add(withoutValues(response));
        }
        assertEquals(1, different.size());
        // The number alone has notes of its own, for example about a missing range, and the same results.
        JsonNode number = assess(irregular, input("p", "lab.progesterone_result", "POSITIVE", ONE,
                "\"value\":12", "\"unit\":\"ng/mL\""));
        assertEquals(results(responses.getFirst()), results(number));
    }

    /** Criterion 11 and decision R5. */
    @Test
    void noWeightInputSupportsACause() {
        Map<String, String> weights = new HashMap<>();
        weights.put("bmi", input("w", "context.bmi", "POSITIVE", ONE, "\"value\":17.5"));
        weights.put("weight", input("w", "context.weight", "POSITIVE", ONE, "\"value\":45", "\"unit\":\"kg\""));
        for (String change : List.of("LOSS", "GAIN", "STABLE")) {
            weights.put(change, input("w", "context.weight_change", "POSITIVE", ONE,
                    "\"value\":{\"classification\":\"" + change + "\"}"));
        }
        weights.forEach((name, record) -> {
            JsonNode response = assess(record);
            List<String> listed = response.get("candidates").valueStream().map(candidate ->
                    candidate.at("/node/id").asString() + " " + candidate.get("category").asString() + " "
                            + candidate.get("support") + " " + candidate.get("toConsider")).toList();
            assertEquals(name.equals("weight") ? List.of()
                    : List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA CONTEXTUAL [] false"), listed, name);
            assertEquals(name.equals("weight") ? "UNMAPPED" : "MAPPED",
                    response.at("/inputs/0/mapping/status").asString());
            assertEquals(List.of(), suggested(response), name);
        });
    }

    /** Section 8: "for information only" is true only if the record changes nothing besides itself. */
    @ParameterizedTest
    @ValueSource(strings = {"symptom.acne", "test.pregnancy_result", "assessment.antral_follicle_count",
            "context.weight", "context.reported_diet_exercise_training"})
    void anInformationOnlyInputChangesNothingInAnyVignette(String concept) {
        Map<String, String> values = Map.of("assessment.antral_follicle_count", ",\"value\":4",
                "context.weight", ",\"value\":60,\"unit\":\"kg\"",
                "context.reported_diet_exercise_training", ",\"value\":\"runs\"");
        for (JsonNode vignette : recordsBefore()) {
            ObjectNode without = request(vignette.get("case").asString());
            for (String container : List.of("partnerOne", "partnerTwo", "couple")) {
                List<JsonNode> kept = without.at("/" + container + "/inputs").valueStream()
                        .filter(record -> !record.get("concept").asString().equals(concept)).toList();
                ((ObjectNode) without.get(container)).putArray("inputs").addAll(kept);
            }
            String before = results(api().assess(without.toString()));
            for (String[] partner : new String[][] {{"partnerOne", ONE}, {"partnerTwo", TWO}}) {
                ObjectNode with = without.deepCopy();
                ((tools.jackson.databind.node.ArrayNode) with.at("/" + partner[0] + "/inputs")).add(
                        ApiJson.MAPPER.readTree(input("only", concept, "POSITIVE", partner[1])
                                .replaceFirst("}$", values.getOrDefault(concept, "") + "}")));
                assertEquals(before, results(api().assess(with.toString())), concept + " " + partner[1]);
            }
        }
    }

    /** The same holds for each input whose relationships do not apply to the male partner. */
    @Test
    void aRecordThatDoesNotApplyToTheMalePartnerChangesNothing() {
        List<String> unused = new ArrayList<>();
        String[] others = {TRYING, menstrual("m", "IRREGULAR", ONE), dysmenorrhea("d", "POSITIVE", ONE)};
        String before = results(assess(others));
        for (var rule : rules.rules()) {
            if (rule.inputKey().startsWith("investigation.")) continue;
            JsonNode response = assess(others[0], others[1], others[2],
                    input("x", rule.inputKey(), "UNKNOWN", TWO));
            List<JsonNode> reached = response.at("/relationships/reached").valueStream()
                    .filter(item -> item.get("originalInputIds").toString().contains("\"x\"")).toList();
            if (reached.isEmpty()
                    || !reached.stream().allMatch(item -> item.get("outcome").asString().equals("NOT_EVALUABLE"))) {
                continue;
            }
            unused.add(rule.inputKey());
            String value = switch (rule.form()) {
                case NUMBER -> ",\"value\":30";
                case LABORATORY -> ",\"value\":{\"classification\":\"RAISED\"}";
                case CLASSIFICATION, CYCLE -> ",\"value\":{\"classification\":\"" + vocabulary
                        .definition(rule.inputKey(), "/classification").recognizedValues().iterator().next() + "\"}";
                case TEXT -> ",\"value\":\"runs\"";
                case STATE_ONLY -> "";
            };
            assertEquals(before, results(assess(others[0], others[1], others[2],
                    input("x", rule.inputKey(), "POSITIVE", TWO).replaceFirst("}$", value + "}"))), rule.inputKey());
        }
        assertTrue(unused.containsAll(List.of("context.bmi", "context.weight_change")), unused::toString);
    }

    /** Correcting or removing a structured answer evaluates the whole case again (criterion 9 of the approval). */
    @Test
    void aCorrectedOrRemovedAnswerLeavesNoTrace() {
        String pattern = menstrual("m", "AMENORRHEA", ONE);
        JsonNode first = assess(TRYING, pattern);
        JsonNode corrected = assess(TRYING, menstrual("m", "REGULAR", ONE));
        assertFalse(first.get("candidates").equals(corrected.get("candidates")));
        JsonNode removed = assess(TRYING);
        assertEquals(removed, assess(TRYING));
        assertEquals(first, assess(TRYING, pattern));
        assertFalse(removed.get("candidates").toString().contains("PCOS"));
    }

    /** Cycle lengths never classify the pattern, whatever they are. */
    @Test
    void cycleLengthsLeaveThePatternUnclassified() {
        for (String days : List.of("28,\"longestCycleDays\":28", "35,\"longestCycleDays\":60", "90")) {
            JsonNode response = assess(input("m", "history.menstrual_pattern", "POSITIVE", ONE,
                    "\"value\":{\"shortestCycleDays\":" + days + "}"));
            assertEquals("m", response.at("/missingClassifications/0/inputId").asString());
            assertFalse(response.toString().contains("\"SATISFIED\""));
        }
    }

    /** GDI-014: the approved adult limit is exact. */
    @ParameterizedTest
    @CsvSource({"17.9, false", "18, true", "18.0, true", "17.999999999999999999, false"})
    void theAdultLimitIsExact(String years, boolean adult) {
        JsonNode response = assess(input("a", "person.age", "POSITIVE", ONE, "\"value\":" + years),
                menstrual("m", "OLIGOMENORRHEA", ONE), input("pcom", "imaging.pcom_report", "POSITIVE", ONE));
        JsonNode pcos = response.get("candidates").valueStream()
                .filter(candidate -> candidate.at("/node/id").asString().equals("PCOS")).findFirst().orElseThrow();
        // Irregular cycles and the ovarian finding are two features for an adult, and one below the limit.
        assertEquals(adult, !pcos.get("support").isEmpty());
    }

    private static String choice(String concept, String choice) {
        return input("x", concept, "POSITIVE", TWO, "\"value\":{\"classification\":\"" + choice + "\"}");
    }

    private JsonNode returned(String record) {
        JsonNode response = assess(record);
        return response.get("inputs").valueStream().map(use -> use.get("input"))
                .filter(input -> List.of("x").contains(input.get("id").asString())).findFirst().orElseThrow();
    }

    private List<String> suggested(String... inputs) {
        return suggested(assess(inputs));
    }

    private static List<String> suggested(JsonNode response) {
        return response.get("investigations").valueStream()
                .filter(entry -> entry.get("targets").toString().contains("\"OUTSTANDING\""))
                .map(entry -> entry.at("/node/id").asString()).toList();
    }

    private static JsonNode recordsBefore() {
        return RegressionBaseline.read(RECORDS_BEFORE);
    }

    private static ObjectNode request(String name) {
        return (ObjectNode) RegressionBaseline.stored(name).get("request").deepCopy();
    }

    private static List<ObjectNode> records(ObjectNode request) {
        List<ObjectNode> records = new ArrayList<>();
        for (String container : List.of("partnerOne", "partnerTwo", "couple")) {
            request.at("/" + container + "/inputs").forEach(record -> records.add((ObjectNode) record));
        }
        return records;
    }

    private static JsonNode withoutTexts(JsonNode response) {
        response.get("inputs").forEach(use -> ((ObjectNode) use.get("input")).remove("description"));
        return response;
    }

    private static JsonNode withoutValues(JsonNode response) {
        ObjectNode copy = (ObjectNode) withoutTexts(response.deepCopy());
        copy.get("inputs").forEach(use -> ((ObjectNode) use.get("input")).remove("value"));
        return copy;
    }

    /** Everything a result says. The list of records is left out, and so are the running numbers of the traces. */
    private static String results(JsonNode response) {
        ObjectNode copy = (ObjectNode) response.deepCopy();
        copy.remove(List.of("inputs", "validationIssues", "relationships", "graphEdges", "limitations"));
        return copy.toString().replaceAll("\"T\\d+\"", "\"T\"");
    }

    private JsonNode assess(String... inputs) {
        return api().assess(caseOf(inputs));
    }

    private ApiClient api() {
        return new ApiClient(port);
    }
}
