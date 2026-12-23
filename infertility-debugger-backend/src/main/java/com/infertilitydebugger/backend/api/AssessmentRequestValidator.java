package com.infertilitydebugger.backend.api;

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

/** Validation stage 2: contradictions in a structurally valid request. Nothing is corrected. */
final class AssessmentRequestValidator {

    private final AssessmentService assessmentService;

    AssessmentRequestValidator(AssessmentService assessmentService) {
        this.assessmentService = Objects.requireNonNull(assessmentService);
    }

    void validate(AssessmentRequest request) {
        List<Entry> errors = new ArrayList<>();
        Set<String> identifiers = new HashSet<>();
        validate(request.partnerOne().inputs(), "/partnerOne/inputs/", Subject.PARTNER_ONE, identifiers, errors);
        validate(request.partnerTwo().inputs(), "/partnerTwo/inputs/", Subject.PARTNER_TWO, identifiers, errors);
        validate(request.couple().inputs(), "/couple/inputs/", Subject.COUPLE, identifiers, errors);
        validate(request.unresolvedInputs(), "/unresolvedInputs/", Subject.UNRESOLVED, identifiers, errors);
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
            validateValueAsRecorded(input, path, errors);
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
