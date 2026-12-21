package com.infertilitydebugger.backend.casemodel;

import java.util.List;
import java.util.Objects;

/** A neutral partner slot and the inputs explicitly attributed to it. */
public record Partner(PartnerSlot slot, String id, List<ClinicalInput> inputs) {

    public Partner {
        Objects.requireNonNull(slot, "slot");
        id = ClinicalCase.requireText(id, "id");
        inputs = List.copyOf(Objects.requireNonNull(inputs, "inputs"));
        for (ClinicalInput input : inputs) {
            if (input.attribution().subject() != SubjectAttribution.Subject.forSlot(slot)) {
                throw new IllegalArgumentException("input " + input.id() + " attribution does not match " + slot);
            }
        }
    }
}
