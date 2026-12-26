package com.infertilitydebugger.backend.casemodel;

import java.util.Objects;
import java.math.BigDecimal;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.DecimalNode;

/**
 * A recorded input with explicit state, subject, value, and provenance.
 *
 * @param originalWording the text of a source that reported this input. It is never evaluated.
 * @param note the doctor's own note. It is never evaluated.
 */
public record ClinicalInput(
        String id,
        String concept,
        InformationState state,
        JsonNode value,
        SubjectAttribution attribution,
        InputProvenance provenance,
        String unit,
        JsonNode referenceRange,
        InputProvenance classificationProvenance,
        InvestigationLifecycle investigationLifecycle,
        String valueAsRecorded,
        String originalWording,
        String note) {

    public ClinicalInput {
        id = ClinicalCase.requireText(id, "id");
        concept = ClinicalCase.requireText(concept, "concept");
        Objects.requireNonNull(state, "state");
        value = value == null ? null : value.deepCopy();
        Objects.requireNonNull(attribution, "attribution");
        Objects.requireNonNull(provenance, "provenance");
        referenceRange = referenceRange == null ? null : referenceRange.deepCopy();
    }

    public ClinicalInput(String id, String concept, InformationState state, JsonNode value,
            SubjectAttribution attribution, InputProvenance provenance, String unit,
            JsonNode referenceRange, InputProvenance classificationProvenance,
            InvestigationLifecycle investigationLifecycle, String valueAsRecorded) {
        this(id, concept, state, value, attribution, provenance, unit, referenceRange,
                classificationProvenance, investigationLifecycle, valueAsRecorded, null, null);
    }

    public ClinicalInput(String id, String concept, InformationState state, JsonNode value,
            SubjectAttribution attribution, InputProvenance provenance) {
        this(id, concept, state, value, attribution, provenance, null, null, null, null);
    }

    public ClinicalInput(String id, String concept, InformationState state, JsonNode value,
            SubjectAttribution attribution, InputProvenance provenance, String unit,
            JsonNode referenceRange, InputProvenance classificationProvenance) {
        this(id, concept, state, value, attribution, provenance, unit, referenceRange,
                classificationProvenance, null);
    }

    public ClinicalInput(String id, String concept, InformationState state, JsonNode value,
            SubjectAttribution attribution, InputProvenance provenance, String unit,
            JsonNode referenceRange) {
        this(id, concept, state, value, attribution, provenance, unit, referenceRange, null, null);
    }

    public ClinicalInput(String id, String concept, InformationState state, JsonNode value,
            SubjectAttribution attribution, InputProvenance provenance, String unit,
            JsonNode referenceRange, InputProvenance classificationProvenance,
            InvestigationLifecycle investigationLifecycle) {
        this(id, concept, state, value, attribution, provenance, unit, referenceRange,
                classificationProvenance, investigationLifecycle, null);
    }

    /** The same record with another value. */
    public ClinicalInput withValue(JsonNode changed) {
        return new ClinicalInput(id, concept, state, changed, attribution, provenance, unit, referenceRange,
                classificationProvenance, investigationLifecycle, valueAsRecorded, originalWording, note);
    }

    /** Constructs a JSON number from an arbitrary-precision decimal without a float/double conversion. */
    public static JsonNode decimalValue(BigDecimal value) {
        return DecimalNode.valueOf(Objects.requireNonNull(value, "value"));
    }

    @Override
    public JsonNode value() {
        return value == null ? null : value.deepCopy();
    }

    @Override
    public JsonNode referenceRange() {
        return referenceRange == null ? null : referenceRange.deepCopy();
    }
}
