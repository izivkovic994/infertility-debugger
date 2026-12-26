package com.infertilitydebugger.backend.reasoning;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.NumericNode;

/**
 * Where a recorded number lies in the reference range entered with it (amendment of 2026-12-26, Section 2).
 * It stands beside the record. It is never a classification and never changes the record.
 *
 * @param reason why nothing was compared, otherwise {@code null}
 * @param differsFromClassification whether the recorded classification cannot be true for this position
 */
public record RangeComparison(String inputId, Position position, Reason reason,
        boolean differsFromClassification) {
    /** The values with which a laboratory result is classified. */
    public static final Set<String> CLASSIFICATIONS = Set.of("LOW", "NORMAL", "RAISED");

    public enum Position {
        BELOW("LOW"),
        WITHIN("NORMAL"),
        ABOVE("RAISED"),
        NOT_ABOVE_UPPER("LOW", "NORMAL"),
        NOT_BELOW_LOWER("NORMAL", "RAISED"),
        NOT_COMPARED;

        private final Set<String> possibleClassifications;

        Position(String... possibleClassifications) {
            this.possibleClassifications = Set.of(possibleClassifications);
        }

        /** The classifications this position can stand for in a condition. Empty if nothing was compared. */
        public Set<String> possibleClassifications() {
            return possibleClassifications;
        }
    }

    public enum Reason { NOT_POSITIVE, NOT_A_SINGLE_NUMBER, NO_RANGE, LIMITS_REVERSED, NO_UNIT, UNITS_DIFFER }

    public RangeComparison {
        Objects.requireNonNull(inputId);
        Objects.requireNonNull(position);
        if ((position == Position.NOT_COMPARED) == (reason == null)) {
            throw new IllegalArgumentException("a reason belongs to a result that was not compared, and only to it");
        }
    }

    public static RangeComparison of(ClinicalInput input) {
        if (input.state() != InformationState.POSITIVE) return notCompared(input, Reason.NOT_POSITIVE);
        BigDecimal number = number(input.value());
        if (number == null) return notCompared(input, Reason.NOT_A_SINGLE_NUMBER);

        JsonNode range = input.referenceRange();
        BigDecimal low = range == null ? null : decimal(range.get("low"));
        BigDecimal high = range == null ? null : decimal(range.get("high"));
        if (low == null && high == null) return notCompared(input, Reason.NO_RANGE);
        if (low != null && high != null && low.compareTo(high) > 0) {
            return notCompared(input, Reason.LIMITS_REVERSED);
        }

        if (input.unit() == null || input.unit().isBlank()) return notCompared(input, Reason.NO_UNIT);
        String rangeUnit = range.path("unit").isString() ? range.path("unit").asString().strip() : "";
        if (!rangeUnit.isEmpty() && !rangeUnit.equals(input.unit().strip())) {
            return notCompared(input, Reason.UNITS_DIFFER);
        }

        Position position;
        if (low != null && number.compareTo(low) < 0) position = Position.BELOW;
        else if (high != null && number.compareTo(high) > 0) position = Position.ABOVE;
        else if (low == null) position = Position.NOT_ABOVE_UPPER;
        else if (high == null) position = Position.NOT_BELOW_LOWER;
        else position = Position.WITHIN;
        return new RangeComparison(input.id(), position, null, differs(input, position));
    }

    private static RangeComparison notCompared(ClinicalInput input, Reason reason) {
        return new RangeComparison(input.id(), Position.NOT_COMPARED, reason, false);
    }

    private static boolean differs(ClinicalInput input, Position position) {
        JsonNode recorded = input.value().path("classification");
        return recorded.isString() && CLASSIFICATIONS.contains(recorded.asString())
                && !position.possibleClassifications().contains(recorded.asString());
    }

    /**
     * The result as a plain number, or the number given beside a classified result. Text is never read. "Less
     * than" and "more than" a number is not a single number.
     */
    private static BigDecimal number(JsonNode value) {
        if (value == null) return null;
        if (value.isObject()) return value.hasNonNull("comparator") ? null : decimal(value.get("reportedValue"));
        return decimal(value);
    }

    static BigDecimal decimal(JsonNode value) {
        return value instanceof NumericNode number && !number.isNaN() ? number.decimalValue() : null;
    }
}
