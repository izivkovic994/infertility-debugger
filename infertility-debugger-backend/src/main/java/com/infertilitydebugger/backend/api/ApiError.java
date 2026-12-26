package com.infertilitydebugger.backend.api;

import java.util.List;

import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleValidator.Rule;

/** Error body (contract section 9). Messages are fixed texts and never contain submitted values. */
record ApiError(Code code, String message, List<Entry> errors) {

    enum Code {
        MALFORMED_REQUEST(400, "The request body is missing or is not acceptable JSON."),
        VALIDATION_FAILED(400, "The request contains invalid or contradictory data."),
        NOT_FOUND(404, "The requested path does not exist."),
        METHOD_NOT_ALLOWED(405, "The method is not supported for this path."),
        NOT_ACCEPTABLE(406, "The response is only available as application/json."),
        UNSUPPORTED_MEDIA_TYPE(415, "The request body must be application/json."),
        INTERNAL_ERROR(500, "The request could not be processed.");

        final int status;
        final String message;

        Code(int status, String message) {
            this.status = status;
            this.message = message;
        }
    }

    enum EntryCode {
        REQUIRED("A required value is missing or blank."),
        INVALID_TYPE("The value has the wrong JSON type."),
        INVALID_VALUE("The value is not in the accepted format or vocabulary."),
        UNKNOWN_PROPERTY("The property is not part of the request."),
        DUPLICATE_INPUT_ID("Input identifier is already used in this case."),
        SUBJECT_ATTRIBUTION_MISMATCH("Subject does not match the container of the record."),
        PARTNER_LABEL_ON_COUPLE_INPUT("A partner label cannot be attached to a couple input."),
        PARTNER_LABEL_ROLE_MISMATCH("The partner label contradicts the fixed role of the partner."),
        CONTRADICTORY_INVESTIGATION_LIFECYCLE("The investigation facts contradict each other."),
        VALUE_AS_RECORDED_WITHOUT_NUMERIC_VALUE("valueAsRecorded requires a numeric value."),
        VALUE_AS_RECORDED_MISMATCH("valueAsRecorded and value are different quantities."),
        REPORTED_VALUE_MISMATCH("reportedValue and reportedDetails are different quantities."),
        AGE_REQUIRED("Partner one needs one age: a number of years from 10 to 100, recorded as known."),
        AGE_NOT_UNIQUE("Partner one has more than one age record."),
        VALUE_FORM_NOT_ALLOWED("The value does not have the structured form of this input."),
        VALUE_OUT_OF_LIMITS("The number is outside the accepted limits of this input."),
        UNIT_NOT_ALLOWED("The unit is missing or is not accepted for this input."),
        CHOICE_NOT_RECOGNIZED("The choice is not part of the vocabulary of this input."),
        RESULT_NOT_SUPPLIED("The record reports a result, but contains neither a value nor an original wording.");

        final String message;

        EntryCode(String message) {
            this.message = message;
        }
    }

    /** @param path JSON Pointer to the property */
    record Entry(EntryCode code, String path, String inputId, Rule rule, String message) {

        static Entry of(EntryCode code, String path, String inputId) {
            return new Entry(code, path, inputId, null, code.message);
        }
    }

    static ApiError of(Code code) {
        return new ApiError(code, code.message, List.of());
    }
}
