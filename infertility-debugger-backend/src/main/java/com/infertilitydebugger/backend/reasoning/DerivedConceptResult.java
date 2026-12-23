package com.infertilitydebugger.backend.reasoning;

import java.util.List;
import java.util.Objects;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;

/** A traceable derived concept emitted only by an approved graph-edge derivation declaration. */
public record DerivedConceptResult(
        String edgeId,
        String targetConcept,
        EdgeEvaluationResult sourceEvaluation,
        List<ClinicalInput> originalInputs) {
    public DerivedConceptResult {
        Objects.requireNonNull(edgeId);
        Objects.requireNonNull(targetConcept);
        Objects.requireNonNull(sourceEvaluation);
        originalInputs = List.copyOf(Objects.requireNonNull(originalInputs));
    }
}
