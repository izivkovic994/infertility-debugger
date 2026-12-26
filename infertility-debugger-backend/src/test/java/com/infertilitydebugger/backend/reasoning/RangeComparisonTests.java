package com.infertilitydebugger.backend.reasoning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.reasoning.RangeComparison.Position;
import com.infertilitydebugger.backend.reasoning.RangeComparison.Reason;

import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The matrix of the amendment of 2026-12-26, Section 8.3. The results are synthetic, not from a patient. The
 * file names the laboratory that published the ranges.
 */
class RangeComparisonTests {
    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS).build();
    private static final String RANGE = "{\"low\": 3.0, \"high\": 8.1}";

    static Stream<Arguments> matrix() throws IOException {
        try (InputStream file = RangeComparisonTests.class
                .getResourceAsStream("/range-comparison/oxford-synthetic-results.json")) {
            return JSON.readTree(file).path("results").valueStream().toList().stream()
                    .map(row -> Arguments.of(row.path("row").asInt() + " " + row.path("case").asString(), row));
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("matrix")
    void everyRowOfTheMatrixGivesTheExpectedComparison(String name, JsonNode row) {
        JsonNode value = row.path("value").isNull() ? null : row.get("value");
        if (row.has("classification")) {
            value = JSON.createObjectNode().put("reportedDetails", row.path("value").asString())
                    .put("classification", row.path("classification").asString()).set("reportedValue", row.get("value"));
        }
        ClinicalInput input = input(row.path("concept").asString(),
                InformationState.valueOf(row.path("state").asString()), value,
                row.has("unit") ? row.path("unit").asString() : null, row.get("range"));

        RangeComparison comparison = RangeComparison.of(input);

        assertEquals(Position.valueOf(row.path("position").asString()), comparison.position());
        assertEquals(row.has("reason") ? Reason.valueOf(row.path("reason").asString()) : null, comparison.reason());
        assertEquals(row.path("differsFromClassification").asBoolean(), comparison.differsFromClassification());
        assertEquals(value, input.value(), "the record is unchanged");
    }

    @Test
    void theMatrixHasAllEighteenRows() throws IOException {
        Set<Integer> rows = new TreeSet<>();
        matrix().forEach(row -> rows.add(((JsonNode) row.get()[1]).path("row").asInt()));
        assertEquals(18, rows.size());
    }

    @Test
    void decimalsStayExact() {
        String range = "{\"low\": 0, \"high\": 0.3000000000000000000000000000000000001}";
        assertEquals(Position.WITHIN, position("0.3000000000000000000000000000000000001", "x", range));
        assertEquals(Position.ABOVE, position("0.3000000000000000000000000000000000002", "x", range));
    }

    @Test
    void oneLimitSettlesOnlyItsOwnSide() {
        assertEquals(Position.NOT_ABOVE_UPPER, position("8.1", "IU/L", "{\"high\": 8.1}"));
        assertEquals(Position.ABOVE, position("8.2", "IU/L", "{\"high\": 8.1}"));
        assertEquals(Position.NOT_BELOW_LOWER, position("3.0", "IU/L", "{\"low\": 3.0}"));
        assertEquals(Position.BELOW, position("2.9", "IU/L", "{\"low\": 3.0}"));
    }

    @Test
    void unitsAreComparedAsTextAndNeverConverted() {
        assertEquals(Position.WITHIN, position("5", " IU/L ", unit("IU/L")));
        assertEquals(Position.WITHIN, position("5", "IU/L", unit("  ")));
        for (String other : new String[] {"mIU/mL", "iu/l", "IU / L"}) {
            assertEquals(Reason.UNITS_DIFFER, compare("5", other, unit("IU/L")).reason());
        }
        assertEquals(Reason.NO_UNIT, compare("5", " ", unit("IU/L")).reason());
    }

    @Test
    void aRangeWrittenAsTextOrWithoutNumbersIsNoRange() {
        for (String range : new String[] {"{\"text\": \"3.0 to 8.1\"}", "{\"low\": \"3.0\"}", "{\"unit\": \"IU/L\"}",
                "\"3.0 to 8.1\""}) {
            assertEquals(Reason.NO_RANGE, compare("5", "IU/L", range).reason());
        }
    }

    @Test
    void onlyANumberIsComparedNotTheReportedText() {
        for (String value : new String[] {"\"5.5\"", "{\"reportedDetails\": \"5.5\"}", "{\"reportedValue\": \"5.5\"}",
                "{\"measuredValue\": 5.5}", "[5.5]", "true"}) {
            assertEquals(Reason.NOT_A_SINGLE_NUMBER, compare(value, "IU/L", RANGE).reason(), value);
        }
        assertEquals(Reason.NOT_A_SINGLE_NUMBER, RangeComparison.of(input("lab.fsh_result", InformationState.POSITIVE,
                null, "IU/L", JSON.readTree(RANGE))).reason());
    }

    @Test
    void onlyAPositiveRecordIsCompared() {
        for (InformationState state : InformationState.values()) {
            RangeComparison comparison = RangeComparison.of(
                    input("lab.fsh_result", state, JSON.readTree("12"), "IU/L", JSON.readTree(RANGE)));
            assertEquals(state == InformationState.POSITIVE ? Position.ABOVE : Position.NOT_COMPARED,
                    comparison.position());
            assertEquals(state == InformationState.POSITIVE ? null : Reason.NOT_POSITIVE, comparison.reason());
        }
    }

    /** With one limit only, a classification differs only if the position rules it out. */
    @Test
    void aClassificationDiffersOnlyIfThePositionRulesItOut() {
        assertDiffers("RAISED", "2.0", RANGE, true);
        assertDiffers("LOW", "2.0", RANGE, false);
        assertDiffers("LOW", "5.5", RANGE, true);
        assertDiffers("NORMAL", "5.5", RANGE, false);
        assertDiffers("RAISED", "5.5", "{\"high\": 8.1}", true);
        assertDiffers("LOW", "5.5", "{\"high\": 8.1}", false);
        assertDiffers("LOW", "5.5", "{\"low\": 3.0}", true);
        assertDiffers("NORMAL", "12", "{\"text\": \"to 8.1\"}", false);
        assertDiffers("LOW_NORMAL", "12", RANGE, false);
    }

    @Test
    void aReasonBelongsOnlyToAResultThatWasNotCompared() {
        assertThrows(IllegalArgumentException.class, () -> new RangeComparison("x", Position.WITHIN, Reason.NO_RANGE, false));
        assertThrows(IllegalArgumentException.class, () -> new RangeComparison("x", Position.NOT_COMPARED, null, false));
        assertTrue(Position.NOT_COMPARED.possibleClassifications().isEmpty());
        assertFalse(compare("5", "IU/L", RANGE).differsFromClassification());
    }

    private static void assertDiffers(String classification, String number, String range, boolean expected) {
        JsonNode value = JSON.createObjectNode().put("classification", classification)
                .put("reportedValue", new BigDecimal(number));
        assertEquals(expected, RangeComparison.of(input("lab.fsh_result", InformationState.POSITIVE, value, "IU/L",
                JSON.readTree(range))).differsFromClassification(), classification + " " + number + " " + range);
    }

    private static String unit(String unit) {
        return "{\"low\": 3.0, \"high\": 8.1, \"unit\": \"" + unit + "\"}";
    }

    private static Position position(String value, String unit, String range) {
        return compare(value, unit, range).position();
    }

    private static RangeComparison compare(String value, String unit, String range) {
        return RangeComparison.of(input("lab.fsh_result", InformationState.POSITIVE, JSON.readTree(value), unit,
                JSON.readTree(range)));
    }

    private static ClinicalInput input(String concept, InformationState state, JsonNode value, String unit,
            JsonNode range) {
        return new ClinicalInput("synthetic", concept, state, value, SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.CLINICIAN_OBSERVED, "synthetic result, not a patient", "test",
                        Instant.parse("2026-12-26T10:00:00Z"), null), unit, range);
    }
}
