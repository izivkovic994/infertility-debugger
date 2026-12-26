package com.infertilitydebugger.backend.api;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.api.ApiError.Entry;
import com.infertilitydebugger.backend.api.ApiError.EntryCode;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules;
import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules.Form;
import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules.Rule;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;

import org.springframework.stereotype.Component;

import tools.jackson.databind.JsonNode;

/**
 * Checks the value of a catalog input against its structured form (API-078 to API-081). What an input
 * accepts is stated by the value rules and the vocabulary, so nothing here names a single input. Original
 * wording and notes are not read. An input outside the catalog has no rule and is not checked.
 */
@Component
final class StructuredValueValidator {

    private static final Set<String> COMPARATORS = Set.of("LESS_THAN", "MORE_THAN");

    private final ClinicalInputValueRules rules;
    private final VocabularyRegistry vocabulary;

    StructuredValueValidator(ClinicalInputValueRules rules, VocabularyRegistry vocabulary) {
        this.rules = Objects.requireNonNull(rules);
        this.vocabulary = Objects.requireNonNull(vocabulary);
    }

    List<Entry> validate(ClinicalInputDto input, String path) {
        Rule rule = rules.rule(input.concept());
        if (rule == null) return new ArrayList<>();
        var check = new Check(rule, input, path, new ArrayList<>());
        if (input.value() == null) {
            if (rule.form() != Form.STATE_ONLY && input.state() == InformationState.POSITIVE
                    && input.originalWording() == null && !isPerformed(input)) {
                check.error(EntryCode.RESULT_NOT_SUPPLIED, "/value");
            }
        } else {
            check.value(input.value());
        }
        check.unit();
        return check.errors();
    }

    private static boolean isPerformed(ClinicalInputDto input) {
        return input.investigationLifecycle() != null
                && input.investigationLifecycle().performance() == Performance.PERFORMED;
    }

    private final class Check {
        private final Rule rule;
        private final ClinicalInputDto input;
        private final String path;
        private final List<Entry> errors;

        Check(Rule rule, ClinicalInputDto input, String path, List<Entry> errors) {
            this.rule = rule;
            this.input = input;
            this.path = path;
            this.errors = errors;
        }

        List<Entry> errors() {
            return errors;
        }

        void value(JsonNode value) {
            switch (rule.form()) {
                case NUMBER -> number(value, "/value");
                case TEXT -> {
                    if (!value.isString() || value.asString().isBlank()) notAllowed("/value");
                }
                case STATE_ONLY -> notAllowed("/value");
                case CLASSIFICATION -> {
                    if (hasOnly(value, "classification")) classification(value);
                }
                case CYCLE -> {
                    if (hasOnly(value, "classification", "shortestCycleDays", "longestCycleDays")) {
                        classification(value);
                        cycleLengths(value);
                    }
                }
                case LABORATORY -> {
                    if (value.isNumber()) {
                        number(value, "/value");
                    } else if (hasOnly(value, "classification", "reportedValue", "reportedDetails",
                            "comparator")) {
                        classification(value);
                        laboratoryNumber(value);
                    }
                }
            }
        }

        /** The value is an object that says something, and says nothing outside its structured form. */
        private boolean hasOnly(JsonNode value, String... names) {
            List<String> allowed = Arrays.asList(names);
            boolean structured = value.isObject() && allowed.containsAll(value.propertyNames())
                    && allowed.stream().anyMatch(value::hasNonNull);
            if (!structured) notAllowed("/value");
            return structured;
        }

        private void classification(JsonNode value) {
            JsonNode choice = value.get("classification");
            if (choice == null || choice.isNull()) return;
            var definition = vocabulary.definition(rule.inputKey(), ClinicalInputValueRules.CLASSIFICATION_PATH);
            if (!choice.isString()) {
                notAllowed("/value/classification");
            } else if (!definition.recognizedValues().contains(choice.asString())) {
                error(EntryCode.CHOICE_NOT_RECOGNIZED, "/value/classification");
            }
        }

        private void cycleLengths(JsonNode value) {
            BigDecimal shortest = optionalNumber(value, "shortestCycleDays");
            BigDecimal longest = optionalNumber(value, "longestCycleDays");
            if (shortest != null && longest != null && shortest.compareTo(longest) > 0) {
                error(EntryCode.VALUE_OUT_OF_LIMITS, "/value/shortestCycleDays");
            }
        }

        /** The text holds the number as entered. A comparator needs a number to compare with. */
        private void laboratoryNumber(JsonNode value) {
            BigDecimal number = optionalNumber(value, "reportedValue");
            JsonNode details = value.get("reportedDetails");
            if (details != null && !details.isNull()) {
                BigDecimal entered = details.isString() ? DecimalText.parse(details.asString().strip()) : null;
                if (entered == null) {
                    notAllowed("/value/reportedDetails");
                } else if (number == null) {
                    number = entered;
                    if (!rule.accepts(entered, null)) {
                        error(EntryCode.VALUE_OUT_OF_LIMITS, "/value/reportedDetails");
                    }
                }
            }
            JsonNode comparator = value.get("comparator");
            if (comparator == null || comparator.isNull()) return;
            if (number == null || !comparator.isString()) {
                notAllowed("/value/comparator");
            } else if (!COMPARATORS.contains(comparator.asString())) {
                error(EntryCode.CHOICE_NOT_RECOGNIZED, "/value/comparator");
            }
        }

        private BigDecimal optionalNumber(JsonNode value, String name) {
            return value.hasNonNull(name) ? number(value.get(name), "/value/" + name) : null;
        }

        private BigDecimal number(JsonNode value, String location) {
            if (!value.isNumber()) {
                notAllowed(location);
                return null;
            }
            String unit = input.unit() == null ? null : input.unit().strip();
            if (!rule.accepts(value.decimalValue(), unit)) error(EntryCode.VALUE_OUT_OF_LIMITS, location);
            return value.decimalValue();
        }

        /** A required unit belongs to a number. Limits of a laboratory range follow the same limits. */
        void unit() {
            boolean unitStated = input.unit() != null && !input.unit().isBlank();
            if ((input.value() != null || unitStated) && !rule.acceptsUnit(input.unit())) {
                error(EntryCode.UNIT_NOT_ALLOWED, "/unit");
            }
            var range = input.referenceRange();
            if (rule.form() != Form.LABORATORY || range == null) return;
            if (range.low() != null && !rule.accepts(range.low(), null)) {
                error(EntryCode.VALUE_OUT_OF_LIMITS, "/referenceRange/low");
            }
            if (range.high() != null && !rule.accepts(range.high(), null)) {
                error(EntryCode.VALUE_OUT_OF_LIMITS, "/referenceRange/high");
            }
        }

        private void notAllowed(String location) {
            error(EntryCode.VALUE_FORM_NOT_ALLOWED, location);
        }

        private void error(EntryCode code, String location) {
            errors.add(Entry.of(code, path + location, input.id()));
        }
    }
}
