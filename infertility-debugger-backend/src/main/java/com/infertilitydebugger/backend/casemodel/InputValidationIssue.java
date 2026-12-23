package com.infertilitydebugger.backend.casemodel;

import java.util.Objects;

/** A technical input-model issue, without clinical severity or interpretation. */
public record InputValidationIssue(String inputId, String field, Code code, String message) {

    public InputValidationIssue {
        Objects.requireNonNull(inputId, "inputId");
        Objects.requireNonNull(field, "field");
        Objects.requireNonNull(code, "code");
        Objects.requireNonNull(message, "message");
    }

    public enum Code {
        DUPLICATE_INPUT_ID,
        SUBJECT_ATTRIBUTION_MISMATCH,
        NUMERIC_VALUE_NOT_FINITE,
        NUMERIC_UNIT_NOT_SUPPLIED,
        NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED,
        REFERENCE_RANGE_UNIT_DIFFERS
    }
}
