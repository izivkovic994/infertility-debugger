package com.infertilitydebugger.backend.casemodel;

import java.time.Instant;
import java.util.Objects;

/** Available origin and timing information for an input, without a reliability judgment. */
public record InputProvenance(
        Origin origin,
        String sourceDescription,
        String sourceReference,
        Instant recordedAt,
        String methodOrContext) {

    public InputProvenance {
        Objects.requireNonNull(origin, "origin");
    }

    public enum Origin {
        PATIENT_REPORTED,
        CLINICIAN_OBSERVED,
        LABORATORY_REPORTED,
        IMAGING_REPORTED,
        INVESTIGATION_REPORTED,
        OTHER,
        UNRESOLVED
    }
}
