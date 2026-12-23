package com.infertilitydebugger.backend.casemodel;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;

/**
 * Technical validation for investigation lifecycle facts; it does not interpret results.
 * The rules are defined in the REST API contract, section 5.7.2.
 */
public final class InvestigationLifecycleValidator {

    /** Each rule has a fixed description that contains nothing from the input. */
    public enum Rule {
        L1("NOT_PERFORMED conflicts with the result availability."),
        L2("NOT_PERFORMED cannot carry an investigation result record."),
        L3("REPORT_UNAVAILABLE requires PERFORMED."),
        L4("AVAILABLE requires an associated result record."),
        L5("NO_RESULT_RECORD cannot carry a result record."),
        L6("KNOWN_NOT_APPLICABLE conflicts with performed/available investigation data."),
        L7("KNOWN_NOT_APPLICABLE cannot carry a clinical result."),
        L8("NOT_APPLICABLE input state requires KNOWN_NOT_APPLICABLE lifecycle applicability."),
        L9("UNKNOWN performance cannot be combined with an available or unknown result."),
        L10("A value conflicts with the result availability."),
        L11("A positive or negative state conflicts with the result availability."),
        L12("NOT_PERFORMED cannot carry a clinical result state."),
        L13("A value conflicts with a state that reports no result."),
        L14("performedAt conflicts with the recorded applicability or performance.");

        private final String description;

        Rule(String description) {
            this.description = description;
        }

        public String description() {
            return description;
        }
    }

    public record Violation(Rule rule, String message) {

        public Violation {
            Objects.requireNonNull(rule);
            Objects.requireNonNull(message);
        }

        Violation(Rule rule) {
            this(rule, rule.description());
        }
    }

    /** Validates a record that is recognized as an investigation only if it has a lifecycle. */
    public List<Violation> validate(ClinicalInput input) {
        return validate(input, false);
    }

    /**
     * @param investigationConcept whether the input's concept is known to be an investigation, which
     *        makes it an investigation record even without a lifecycle
     */
    public List<Violation> validate(ClinicalInput input, boolean investigationConcept) {
        InvestigationLifecycle lifecycle = input.investigationLifecycle();
        if (lifecycle == null) {
            return investigationConcept && input.state() == InformationState.NOT_APPLICABLE
                    ? List.of(new Violation(Rule.L8)) : List.of();
        }
        Applicability applicability = lifecycle.applicability();
        Performance performance = lifecycle.performance();
        ResultAvailability availability = lifecycle.resultAvailability();
        InformationState state = input.state();
        boolean hasValue = input.value() != null;
        boolean notPerformed = performance == Performance.NOT_PERFORMED;
        boolean notApplicable = applicability == Applicability.KNOWN_NOT_APPLICABLE;
        boolean positiveOrNegative = state == InformationState.POSITIVE || state == InformationState.NEGATIVE;

        List<Violation> violations = new ArrayList<>();
        if (notPerformed && (availability == ResultAvailability.AVAILABLE
                || availability == ResultAvailability.REPORT_UNAVAILABLE
                || availability == ResultAvailability.UNKNOWN)) {
            violations.add(new Violation(Rule.L1,
                    "NOT_PERFORMED conflicts with result availability " + availability));
        }
        if (notPerformed && hasValue) {
            violations.add(new Violation(Rule.L2));
        }
        if (availability == ResultAvailability.REPORT_UNAVAILABLE && performance != Performance.PERFORMED) {
            violations.add(new Violation(Rule.L3));
        }
        if (availability == ResultAvailability.AVAILABLE && !hasValue) {
            violations.add(new Violation(Rule.L4));
        }
        if (availability == ResultAvailability.NO_RESULT_RECORD && hasValue) {
            violations.add(new Violation(Rule.L5));
        }
        if (notApplicable && (performance == Performance.PERFORMED
                || availability == ResultAvailability.AVAILABLE
                || availability == ResultAvailability.REPORT_UNAVAILABLE)) {
            violations.add(new Violation(Rule.L6));
        }
        if (notApplicable && (hasValue || positiveOrNegative || state == InformationState.UNKNOWN)) {
            violations.add(new Violation(Rule.L7));
        }
        if (state == InformationState.NOT_APPLICABLE && !notApplicable) {
            violations.add(new Violation(Rule.L8));
        }
        if (performance == Performance.UNKNOWN && (availability == ResultAvailability.AVAILABLE
                || availability == ResultAvailability.UNKNOWN)) {
            violations.add(new Violation(Rule.L9));
        }
        if (hasValue && (availability == ResultAvailability.REPORT_UNAVAILABLE
                || availability == ResultAvailability.UNKNOWN)) {
            violations.add(new Violation(Rule.L10));
        }
        if (positiveOrNegative && (availability == ResultAvailability.REPORT_UNAVAILABLE
                || availability == ResultAvailability.NO_RESULT_RECORD
                || availability == ResultAvailability.UNKNOWN)) {
            violations.add(new Violation(Rule.L11));
        }
        if (notPerformed && (positiveOrNegative || state == InformationState.UNKNOWN)) {
            violations.add(new Violation(Rule.L12));
        }
        if (hasValue && (state == InformationState.MISSING_NOT_RECORDED
                || state == InformationState.NOT_ASSESSED)) {
            violations.add(new Violation(Rule.L13));
        }
        if (lifecycle.performedAt() != null
                && (notPerformed || notApplicable || performance == Performance.UNKNOWN)) {
            violations.add(new Violation(Rule.L14));
        }
        return List.copyOf(violations);
    }
}
