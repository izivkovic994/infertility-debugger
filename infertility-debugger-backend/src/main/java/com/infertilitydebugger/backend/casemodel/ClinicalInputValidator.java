package com.infertilitydebugger.backend.casemodel;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.InputValidationIssue.Code;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import tools.jackson.databind.JsonNode;

/** Performs deterministic, non-mutating technical validation of a case's clinical inputs. */
public final class ClinicalInputValidator {

    public InputValidationResult validate(ClinicalCase clinicalCase) {
        Objects.requireNonNull(clinicalCase, "clinicalCase");
        List<InputValidationIssue> issues = new ArrayList<>();
        Set<String> identifiers = new HashSet<>();

        validateInputs(clinicalCase.partnerOne().inputs(), Subject.PARTNER_ONE,
                identifiers, issues);
        validateInputs(clinicalCase.partnerTwo().inputs(), Subject.PARTNER_TWO,
                identifiers, issues);
        validateInputs(clinicalCase.coupleContext().inputs(), Subject.COUPLE,
                identifiers, issues);
        validateInputs(clinicalCase.unresolvedInputs(), Subject.UNRESOLVED,
                identifiers, issues);
        return new InputValidationResult(issues);
    }

    private void validateInputs(List<ClinicalInput> inputs, Subject expectedSubject,
            Set<String> identifiers, List<InputValidationIssue> issues) {
        for (ClinicalInput input : inputs) {
            if (!identifiers.add(input.id())) {
                issues.add(issue(input, "id", Code.DUPLICATE_INPUT_ID,
                        "Clinical input identifier is repeated in this case; records were retained."));
            }
            if (input.attribution().subject() != expectedSubject) {
                issues.add(issue(input, "attribution.subject", Code.SUBJECT_ATTRIBUTION_MISMATCH,
                        "Input attribution does not match its case subject container; attribution was not changed."));
            }
            validateNumericValue(input, issues);
            validateRangeUnit(input, issues);
        }
    }

    private void validateNumericValue(ClinicalInput input, List<InputValidationIssue> issues) {
        var value = input.value();
        if (value == null || !value.isNumber()) {
            return;
        }

        try {
            new BigDecimal(value.toString());
        } catch (NumberFormatException exception) {
            issues.add(issue(input, "value", Code.NUMERIC_VALUE_NOT_FINITE,
                    "Numeric JSON value is not a finite decimal; the supplied value was retained."));
            return;
        }

        if (isBlank(input.unit())) {
            issues.add(issue(input, "unit", Code.NUMERIC_UNIT_NOT_SUPPLIED,
                    "No unit was supplied. The generic input model does not determine whether this value requires one."));
        }
        if (!hasReferenceRange(input.referenceRange())) {
            issues.add(issue(input, "referenceRange", Code.NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED,
                    "No reference range was supplied; no normality or abnormality is inferred."));
        }
    }

    /** Compares text only; it does not decide whether the units are equivalent. */
    private void validateRangeUnit(ClinicalInput input, List<InputValidationIssue> issues) {
        JsonNode range = input.referenceRange();
        if (range == null || isBlank(input.unit())) {
            return;
        }
        String rangeUnit = range.path("unit").isString() ? range.path("unit").asString() : null;
        if (!isBlank(rangeUnit) && !rangeUnit.equals(input.unit())) {
            issues.add(issue(input, "referenceRange.unit", Code.REFERENCE_RANGE_UNIT_DIFFERS,
                    "The unit texts of the value and the reference range differ; "
                            + "their equivalence was not determined."));
        }
    }

    /** A structured range without a limit or text supplies no range. */
    private static boolean hasReferenceRange(JsonNode range) {
        if (range == null || range.isNull()) {
            return false;
        }
        if (!range.isObject()) {
            return true;
        }
        JsonNode text = range.path("text");
        return range.hasNonNull("low") || range.hasNonNull("high")
                || text.isString() && !text.asString().isBlank();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private InputValidationIssue issue(ClinicalInput input, String field, Code code, String message) {
        return new InputValidationIssue(input.id(), field, code, message);
    }
}
