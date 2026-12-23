package com.infertilitydebugger.backend.casemodel;

import java.util.ArrayList;
import java.util.List;

/** Technical validation for investigation lifecycle facts; it does not interpret results. */
public final class InvestigationLifecycleValidator {
    public List<String> validate(ClinicalInput input) {
        List<String> errors = new ArrayList<>();
        InvestigationLifecycle lifecycle = input.investigationLifecycle();
        if (lifecycle == null) return errors;
        var applicability = lifecycle.applicability();
        var performance = lifecycle.performance();
        var availability = lifecycle.resultAvailability();
        if (performance == InvestigationLifecycle.Performance.NOT_PERFORMED
                && (availability == InvestigationLifecycle.ResultAvailability.AVAILABLE
                || availability == InvestigationLifecycle.ResultAvailability.REPORT_UNAVAILABLE
                || availability == InvestigationLifecycle.ResultAvailability.UNKNOWN)) {
            errors.add("NOT_PERFORMED conflicts with result availability " + availability);
        }
        if (performance == InvestigationLifecycle.Performance.NOT_PERFORMED && input.value() != null) {
            errors.add("NOT_PERFORMED cannot carry an investigation result record");
        }
        if (availability == InvestigationLifecycle.ResultAvailability.REPORT_UNAVAILABLE
                && performance != InvestigationLifecycle.Performance.PERFORMED) {
            errors.add("REPORT_UNAVAILABLE requires PERFORMED");
        }
        if (availability == InvestigationLifecycle.ResultAvailability.AVAILABLE && input.value() == null) {
            errors.add("AVAILABLE requires an associated result record");
        }
        if (availability == InvestigationLifecycle.ResultAvailability.NO_RESULT_RECORD && input.value() != null) {
            errors.add("NO_RESULT_RECORD cannot carry a result record");
        }
        if (applicability == InvestigationLifecycle.Applicability.KNOWN_NOT_APPLICABLE) {
            if (performance == InvestigationLifecycle.Performance.PERFORMED
                    || availability == InvestigationLifecycle.ResultAvailability.AVAILABLE
                    || availability == InvestigationLifecycle.ResultAvailability.REPORT_UNAVAILABLE) {
                errors.add("KNOWN_NOT_APPLICABLE conflicts with performed/available investigation data");
            }
            if (input.value() != null || input.state() == InformationState.POSITIVE
                    || input.state() == InformationState.NEGATIVE || input.state() == InformationState.UNKNOWN) {
                errors.add("KNOWN_NOT_APPLICABLE cannot carry a clinical result");
            }
        }
        if (input.state() == InformationState.NOT_APPLICABLE
                && applicability != InvestigationLifecycle.Applicability.KNOWN_NOT_APPLICABLE) {
            errors.add("NOT_APPLICABLE input state requires KNOWN_NOT_APPLICABLE lifecycle applicability");
        }
        return List.copyOf(errors);
    }
}
