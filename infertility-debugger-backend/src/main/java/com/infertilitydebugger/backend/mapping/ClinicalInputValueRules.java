package com.infertilitydebugger.backend.mapping;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The structured form of each input's value (Guided Doctor Input amendment, Sections 4 to 6). The limits
 * detect typing errors and are not medical rules. The choices are in the {@link VocabularyRegistry}.
 */
public final class ClinicalInputValueRules {

    public static final String CLASSIFICATION_PATH = "/classification";

    public enum Form {
        /** One number. */
        NUMBER(false),
        /** A number, a classification, or both. */
        LABORATORY(true),
        /** A classification, cycle lengths in days, or both. */
        CYCLE(true),
        /** One choice. */
        CLASSIFICATION(true),
        TEXT(false),
        /** The state and the answers about an investigation say everything, so there is no value. */
        STATE_ONLY(false);

        private final boolean hasClassification;

        Form(boolean hasClassification) {
            this.hasClassification = hasClassification;
        }

        public boolean hasClassification() {
            return hasClassification;
        }
    }

    /** @param maximum the limit for a number in this unit, or {@code null} */
    public record Unit(String unit, BigDecimal maximum) {
        public Unit {
            Objects.requireNonNull(unit);
        }
    }

    /**
     * @param minimum the smallest accepted number, or {@code null}
     * @param above accepted numbers are greater than this one, or {@code null}
     * @param maximum the greatest accepted number, or {@code null}
     * @param otherUnit whether another unit may be entered as text
     */
    public record Rule(String inputKey, Form form, BigDecimal minimum, BigDecimal above, BigDecimal maximum,
            boolean wholeNumber, List<Unit> units, boolean unitRequired, boolean otherUnit) {
        public Rule {
            Objects.requireNonNull(inputKey);
            Objects.requireNonNull(form);
            units = List.copyOf(units);
        }

        /** Whether the number is within the limits. A limit of the unit applies as well. */
        public boolean accepts(BigDecimal number, String unit) {
            return (minimum == null || number.compareTo(minimum) >= 0)
                    && (above == null || number.compareTo(above) > 0)
                    && (maximum == null || number.compareTo(maximum) <= 0)
                    && (!wholeNumber || number.stripTrailingZeros().scale() <= 0)
                    && units.stream().allMatch(offered -> offered.maximum() == null
                            || !offered.unit().equals(unit) || number.compareTo(offered.maximum()) <= 0);
        }

        /** Whether the unit, or its absence, is accepted for a number. */
        public boolean acceptsUnit(String unit) {
            if (unit == null || unit.isBlank()) return !unitRequired;
            return otherUnit || units.stream().anyMatch(offered -> offered.unit().equals(unit.strip()));
        }
    }

    private final Map<String, Rule> rules = new LinkedHashMap<>();

    public ClinicalInputValueRules(List<Rule> rules) {
        for (Rule rule : rules) {
            if (this.rules.put(rule.inputKey(), rule) != null) {
                throw new IllegalArgumentException("duplicate value rule for " + rule.inputKey());
            }
        }
    }

    /** The rule of an input, or {@code null} for an input outside the mapping catalog. */
    public Rule rule(String inputKey) {
        return rules.get(inputKey);
    }

    public Collection<Rule> rules() {
        return List.copyOf(rules.values());
    }
}
