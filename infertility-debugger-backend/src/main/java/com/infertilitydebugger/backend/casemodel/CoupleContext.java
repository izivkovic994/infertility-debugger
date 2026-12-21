package com.infertilitydebugger.backend.casemodel;

import java.util.List;
import java.util.Objects;

/** Clinical inputs explicitly attributed to the couple collectively. */
public record CoupleContext(List<ClinicalInput> inputs) {

    public CoupleContext {
        inputs = List.copyOf(Objects.requireNonNull(inputs, "inputs"));
        for (ClinicalInput input : inputs) {
            if (input.attribution().subject() != SubjectAttribution.Subject.COUPLE) {
                throw new IllegalArgumentException("input " + input.id() + " is not attributed to the couple");
            }
        }
    }
}
