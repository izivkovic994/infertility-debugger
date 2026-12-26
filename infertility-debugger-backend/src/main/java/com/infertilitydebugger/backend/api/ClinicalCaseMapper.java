package com.infertilitydebugger.backend.api;

import java.util.List;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.CoupleContext;
import com.infertilitydebugger.backend.casemodel.EvaluationContext;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.Partner;
import com.infertilitydebugger.backend.casemodel.PartnerSlot;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/** Converts between the request inputs and the case model without interpreting them. */
final class ClinicalCaseMapper {

    private ClinicalCaseMapper() {
    }

    static ClinicalCase toCase(AssessmentRequest request) {
        AssessmentRequest.EvaluationContextDto context = request.evaluationContext();
        // Partners are identified by position only, so the slot name serves as the model's identifier.
        return new ClinicalCase(request.caseId(),
                new Partner(PartnerSlot.PARTNER_ONE, PartnerSlot.PARTNER_ONE.name(),
                        toInputs(request.partnerOne().inputs())),
                new Partner(PartnerSlot.PARTNER_TWO, PartnerSlot.PARTNER_TWO.name(),
                        toInputs(request.partnerTwo().inputs())),
                new CoupleContext(toInputs(request.couple().inputs())),
                toInputs(request.unresolvedInputs()),
                context == null ? new EvaluationContext(null, null)
                        : new EvaluationContext(context.evaluatedAt(), context.description()));
    }

    private static List<ClinicalInput> toInputs(List<ClinicalInputDto> inputs) {
        return inputs.stream().map(input -> toInput(input, attribution(input.attribution()))).toList();
    }

    static ClinicalInput toInput(ClinicalInputDto input, SubjectAttribution attribution) {
        ClinicalInputDto.Lifecycle lifecycle = input.investigationLifecycle();
        return new ClinicalInput(input.id(), input.concept(), input.state(), input.value(), attribution,
                provenance(input.provenance()), input.unit(), referenceRange(input.referenceRange()),
                provenance(input.classificationProvenance()),
                lifecycle == null ? null : new InvestigationLifecycle(lifecycle.applicability(),
                        lifecycle.performance(), lifecycle.resultAvailability(), lifecycle.performedAt()),
                input.valueAsRecorded(), input.originalWording(), input.note());
    }

    static ClinicalInputDto toDto(ClinicalInput input) {
        InvestigationLifecycle lifecycle = input.investigationLifecycle();
        var label = input.attribution().reportedPartnerLabel();
        return new ClinicalInputDto(input.id(), input.concept(), input.state(), input.value(),
                input.valueAsRecorded(),
                new ClinicalInputDto.Attribution(input.attribution().subject(), label == null ? null
                        : new ClinicalInputDto.ReportedPartnerLabel(label.label(), label.sourceText())),
                provenance(input.provenance()), input.unit(), referenceRange(input.referenceRange()),
                provenance(input.classificationProvenance()),
                lifecycle == null ? null : new ClinicalInputDto.Lifecycle(lifecycle.applicability(),
                        lifecycle.performance(), lifecycle.resultAvailability(), lifecycle.performedAt()),
                input.originalWording(), input.note());
    }

    private static SubjectAttribution attribution(ClinicalInputDto.Attribution attribution) {
        var label = attribution.reportedPartnerLabel();
        return new SubjectAttribution(attribution.subject(), label == null ? null
                : new SubjectAttribution.ExplicitlyReportedPartnerLabel(label.label(), label.sourceText()));
    }

    private static InputProvenance provenance(ClinicalInputDto.Provenance provenance) {
        return provenance == null ? null : new InputProvenance(provenance.origin(),
                provenance.sourceDescription(), provenance.sourceReference(), provenance.recordedAt(),
                provenance.methodOrContext());
    }

    private static ClinicalInputDto.Provenance provenance(InputProvenance provenance) {
        return provenance == null ? null : new ClinicalInputDto.Provenance(provenance.origin(),
                provenance.sourceDescription(), provenance.sourceReference(), provenance.recordedAt(),
                provenance.methodOrContext());
    }

    /** Holds only the supplied properties, so that nothing is added to the reported range. */
    private static JsonNode referenceRange(ClinicalInputDto.ReferenceRange range) {
        if (range == null) {
            return null;
        }
        ObjectNode node = ApiJson.MAPPER.createObjectNode();
        if (range.low() != null) node.set("low", ClinicalInput.decimalValue(range.low()));
        if (range.high() != null) node.set("high", ClinicalInput.decimalValue(range.high()));
        if (range.unit() != null) node.put("unit", range.unit());
        if (range.text() != null) node.put("text", range.text());
        return node;
    }

    private static ClinicalInputDto.ReferenceRange referenceRange(JsonNode range) {
        return range == null ? null : new ClinicalInputDto.ReferenceRange(
                range.has("low") ? range.get("low").decimalValue() : null,
                range.has("high") ? range.get("high").decimalValue() : null,
                range.has("unit") ? range.get("unit").asString() : null,
                range.has("text") ? range.get("text").asString() : null);
    }
}
