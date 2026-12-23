package com.infertilitydebugger.backend.api;

import java.time.Instant;
import java.util.List;

/** The complete current case (contract section 5). */
record AssessmentRequest(
        String caseId,
        EvaluationContextDto evaluationContext,
        InputGroup partnerOne,
        InputGroup partnerTwo,
        InputGroup couple,
        List<ClinicalInputDto> unresolvedInputs) {

    record EvaluationContextDto(Instant evaluatedAt, String description) {
    }

    record InputGroup(List<ClinicalInputDto> inputs) {
    }
}
