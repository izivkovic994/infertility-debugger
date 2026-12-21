package com.infertilitydebugger.backend.casemodel;

import java.util.Objects;

import tools.jackson.databind.JsonNode;

/** A recorded input with explicit state, subject, value, and provenance. */
public record ClinicalInput(
        String id,
        String concept,
        InformationState state,
        JsonNode value,
        SubjectAttribution attribution,
        InputProvenance provenance) {

    public ClinicalInput {
        id = ClinicalCase.requireText(id, "id");
        concept = ClinicalCase.requireText(concept, "concept");
        Objects.requireNonNull(state, "state");
        value = value == null ? null : value.deepCopy();
        Objects.requireNonNull(attribution, "attribution");
        Objects.requireNonNull(provenance, "provenance");
    }

    @Override
    public JsonNode value() {
        return value == null ? null : value.deepCopy();
    }
}
