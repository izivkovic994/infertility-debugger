package com.infertilitydebugger.backend.api;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.api.ApiError.Entry;
import com.infertilitydebugger.backend.api.ApiError.EntryCode;
import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleValidator.Violation;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.reasoning.AgeInYears;

import tools.jackson.databind.JsonNode;

/** Validation stage 2: contradictions in a structurally valid request. Nothing is corrected. */
final class AssessmentRequestValidator {

    private final AssessmentService assessmentService;
    private final StructuredValueValidator structuredValues;

    AssessmentRequestValidator(AssessmentService assessmentService, StructuredValueValidator structuredValues) {
        this.assessmentService = Objects.requireNonNull(assessmentService);
        this.structuredValues = Objects.requireNonNull(structuredValues);
    }

    void validate(AssessmentRequest request) {
        List<Entry> errors = new ArrayList<>();
        Set<String> identifiers = new HashSet<>();
        validate(request.partnerOne().inputs(), "/partnerOne/inputs/", Subject.PARTNER_ONE, identifiers, errors);
        validate(request.partnerTwo().inputs(), "/partnerTwo/inputs/", Subject.PARTNER_TWO, identifiers, errors);
        validate(request.couple().inputs(), "/couple/inputs/", Subject.COUPLE, identifiers, errors);
        validate(request.unresolvedInputs(), "/unresolvedInputs/", Subject.UNRESOLVED, identifiers, errors);
        validateAge(request.partnerOne().inputs(), errors);
        if (!errors.isEmpty()) {
            throw InvalidRequestException.invalid(errors);
        }
    }

    private void validate(List<ClinicalInputDto> inputs, String container, Subject expected,
            Set<String> identifiers, List<Entry> errors) {
        for (int index = 0; index < inputs.size(); index++) {
            ClinicalInputDto input = inputs.get(index);
            String path = container + index;
            if (!identifiers.add(input.id())) {
                errors.add(Entry.of(EntryCode.DUPLICATE_INPUT_ID, path + "/id", input.id()));
            }
            if (input.attribution().subject() != expected) {
                errors.add(Entry.of(EntryCode.SUBJECT_ATTRIBUTION_MISMATCH, path + "/attribution/subject",
                        input.id()));
            }
            if (input.attribution().reportedPartnerLabel() != null
                    && (expected == Subject.PARTNER_ONE || expected == Subject.PARTNER_TWO)
                    && input.attribution().reportedPartnerLabel().label().subject() != expected) {
                errors.add(Entry.of(EntryCode.PARTNER_LABEL_ROLE_MISMATCH,
                        path + "/attribution/reportedPartnerLabel/label", input.id()));
            }
            if (input.attribution().reportedPartnerLabel() != null
                    && (expected == Subject.COUPLE || input.attribution().subject() == Subject.COUPLE)) {
                errors.add(Entry.of(EntryCode.PARTNER_LABEL_ON_COUPLE_INPUT,
                        path + "/attribution/reportedPartnerLabel", input.id()));
            }
            List<Entry> structure = structuredValues.validate(input, path);
            // AGE_REQUIRED says what the one required record needs, so only its limits are reported here.
            if (expected == Subject.PARTNER_ONE && input.concept().equals(AgeInYears.INPUT_KEY)) {
                structure.removeIf(error -> error.code() != EntryCode.VALUE_OUT_OF_LIMITS);
            }
            errors.addAll(structure);
            validateValueAsRecorded(input, path, errors);
            validateReportedValue(input, path, errors);
            validateLifecycle(input, path, expected, errors);
        }
    }

    private static void validateValueAsRecorded(ClinicalInputDto input, String path, List<Entry> errors) {
        if (input.valueAsRecorded() == null) {
            return;
        }
        if (input.value() == null || !input.value().isNumber()) {
            errors.add(Entry.of(EntryCode.VALUE_AS_RECORDED_WITHOUT_NUMERIC_VALUE, path + "/valueAsRecorded",
                    input.id()));
        } else if (DecimalText.parse(input.valueAsRecorded()).compareTo(input.value().decimalValue()) != 0) {
            errors.add(Entry.of(EntryCode.VALUE_AS_RECORDED_MISMATCH, path + "/valueAsRecorded", input.id()));
        }
    }

    /** API-074. Only a contradiction is an error: a text that is no unambiguous number is kept as it is. */
    private static void validateReportedValue(ClinicalInputDto input, String path, List<Entry> errors) {
        if (input.value() == null || !input.value().isObject()) return;
        JsonNode reported = input.value().get("reportedValue");
        BigDecimal details = number(input.value().get("reportedDetails"));
        if (reported != null && reported.isNumber() && details != null
                && details.compareTo(reported.decimalValue()) != 0) {
            errors.add(Entry.of(EntryCode.REPORTED_VALUE_MISMATCH, path + "/value/reportedValue", input.id()));
        }
    }

    private static BigDecimal number(JsonNode value) {
        if (value == null) return null;
        return value.isNumber() ? value.decimalValue()
                : value.isString() ? DecimalText.parse(value.asString().strip()) : null;
    }

    /** API-077. The age of anyone else is never used, and none is assumed. */
    private static void validateAge(List<ClinicalInputDto> inputs, List<Entry> errors) {
        boolean found = false;
        for (int index = 0; index < inputs.size(); index++) {
            ClinicalInputDto input = inputs.get(index);
            if (!input.concept().equals(AgeInYears.INPUT_KEY)) continue;
            String path = "/partnerOne/inputs/" + index;
            if (found) {
                errors.add(Entry.of(EntryCode.AGE_NOT_UNIQUE, path, input.id()));
            } else if (AgeInYears.of(ClinicalCaseMapper.toInput(input,
                    new SubjectAttribution(Subject.PARTNER_ONE, null)), AgeInYears.UNIT) == null
                    && errors.stream().noneMatch(error -> error.path().equals(path + "/value")
                            && error.code() == EntryCode.VALUE_OUT_OF_LIMITS)) {
                errors.add(Entry.of(EntryCode.AGE_REQUIRED, path, input.id()));
            }
            found = true;
        }
        if (!found) errors.add(Entry.of(EntryCode.AGE_REQUIRED, "/partnerOne/inputs", null));
    }

    /** The rules belong to the case model; they do not depend on the subject. */
    private void validateLifecycle(ClinicalInputDto input, String path, Subject subject, List<Entry> errors) {
        String location = input.investigationLifecycle() == null ? path : path + "/investigationLifecycle";
        for (Violation violation : assessmentService.lifecycleViolations(
                ClinicalCaseMapper.toInput(input, new SubjectAttribution(subject, null)))) {
            errors.add(new Entry(EntryCode.CONTRADICTORY_INVESTIGATION_LIFECYCLE, location, input.id(),
                    violation.rule(), violation.rule().description()));
        }
    }
}
