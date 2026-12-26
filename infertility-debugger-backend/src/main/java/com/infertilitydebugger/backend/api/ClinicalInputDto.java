package com.infertilitydebugger.backend.api;

import java.math.BigDecimal;
import java.time.Instant;

import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import tools.jackson.databind.JsonNode;

/** One clinical input as submitted, and as returned unchanged in the assessment (contract 5.2). */
record ClinicalInputDto(
        String id,
        String concept,
        InformationState state,
        JsonNode value,
        String valueAsRecorded,
        Attribution attribution,
        Provenance provenance,
        String unit,
        ReferenceRange referenceRange,
        Provenance classificationProvenance,
        Lifecycle investigationLifecycle,
        String originalWording,
        String note) {

    record Attribution(SubjectAttribution.Subject subject, ReportedPartnerLabel reportedPartnerLabel) {
    }

    record ReportedPartnerLabel(SubjectAttribution.ReportedPartnerLabel label, String sourceText) {
    }

    record Provenance(InputProvenance.Origin origin, String sourceDescription, String sourceReference,
            Instant recordedAt, String methodOrContext) {
    }

    record ReferenceRange(BigDecimal low, BigDecimal high, String unit, String text) {
    }

    record Lifecycle(InvestigationLifecycle.Applicability applicability,
            InvestigationLifecycle.Performance performance,
            InvestigationLifecycle.ResultAvailability resultAvailability, Instant performedAt) {
    }
}
