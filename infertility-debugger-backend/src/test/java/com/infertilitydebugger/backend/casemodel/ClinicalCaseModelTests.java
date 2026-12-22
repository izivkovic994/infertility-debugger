package com.infertilitydebugger.backend.casemodel;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution.ExplicitlyReportedPartnerLabel;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.ReportedPartnerLabel;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;

import tools.jackson.databind.node.JsonNodeFactory;

class ClinicalCaseModelTests {

    @Test
    void keepsPartnerOnePartnerTwoAndCoupleAttributionDistinct() {
        ClinicalInput firstInput = input("i1", InformationState.POSITIVE, "positive", SubjectAttribution.partnerOne());
        ClinicalInput secondInput = input("i2", InformationState.NEGATIVE, "negative", SubjectAttribution.partnerTwo());
        ClinicalInput sharedInput = input("i3", InformationState.UNKNOWN, "unknown", SubjectAttribution.couple());
        ClinicalCase clinicalCase = clinicalCase(
                new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(firstInput)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of(secondInput)),
                new CoupleContext(List.of(sharedInput)), List.of());

        assertEquals(Subject.PARTNER_ONE, clinicalCase.partnerOne().inputs().getFirst().attribution().subject());
        assertEquals(Subject.PARTNER_TWO, clinicalCase.partnerTwo().inputs().getFirst().attribution().subject());
        assertEquals(Subject.COUPLE, clinicalCase.coupleContext().inputs().getFirst().attribution().subject());
        assertEquals("positive", clinicalCase.partnerOne().inputs().getFirst().value().asString());
        assertEquals("negative", clinicalCase.partnerTwo().inputs().getFirst().value().asString());
        assertEquals("unknown", clinicalCase.coupleContext().inputs().getFirst().value().asString());
    }

    @Test
    void preservesAllSixInformationStatesAndDoesNotInferFromAnAbsentInput() {
        assertEquals(6, InformationState.values().length);
        assertEquals(List.of(
                InformationState.POSITIVE,
                InformationState.NEGATIVE,
                InformationState.UNKNOWN,
                InformationState.MISSING_NOT_RECORDED,
                InformationState.NOT_ASSESSED,
                InformationState.NOT_APPLICABLE), List.of(InformationState.values()));

        ClinicalInput missing = input("missing", InformationState.MISSING_NOT_RECORDED,
                (tools.jackson.databind.JsonNode) null,
                SubjectAttribution.partnerOne());
        ClinicalCase clinicalCase = clinicalCase(
                new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(missing)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of());

        assertEquals(InformationState.MISSING_NOT_RECORDED,
                clinicalCase.partnerOne().inputs().getFirst().state());
        assertNull(clinicalCase.partnerOne().inputs().getFirst().value());
        assertEquals(List.of(), clinicalCase.partnerTwo().inputs(), "no record stays absent, not negative");
    }

    @Test
    void preservesUnresolvedAttributionAndExplicitSourceLabelWithoutInferringSlot() {
        var label = new ExplicitlyReportedPartnerLabel(ReportedPartnerLabel.FEMALE_PARTNER, "female partner");
        var attribution = new SubjectAttribution(Subject.UNRESOLVED, label);
        ClinicalInput unresolved = input("unresolved", InformationState.UNKNOWN, "unclear", attribution);
        ClinicalCase clinicalCase = clinicalCase(
                new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of()),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()),
                List.of(unresolved));

        var preserved = clinicalCase.unresolvedInputs().getFirst().attribution();
        assertEquals(Subject.UNRESOLVED, preserved.subject());
        assertEquals(ReportedPartnerLabel.FEMALE_PARTNER, preserved.reportedPartnerLabel().label());
        assertEquals("female partner", preserved.reportedPartnerLabel().sourceText());
        assertTrue(new ClinicalInputValidator().validate(clinicalCase).issues().isEmpty(),
                "unresolved attribution is valid and must not be assigned to a partner");
    }

    @Test
    void preservesProvenanceAndEvaluationContext() {
        Instant recordedAt = Instant.parse("2026-12-22T10:15:30Z");
        ClinicalInput input = new ClinicalInput("i1", "reported concept", InformationState.POSITIVE,
                JsonNodeFactory.instance.textNode("retained value"), SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.LABORATORY_REPORTED,
                        "clinic report", "source-1", recordedAt, "assay and cycle context"));
        Instant evaluatedAt = Instant.parse("2026-12-22T11:00:00Z");
        ClinicalCase clinicalCase = new ClinicalCase("case-1",
                new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(input)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of(),
                new EvaluationContext(evaluatedAt, "current review"));

        assertEquals("clinic report", clinicalCase.partnerOne().inputs().getFirst().provenance().sourceDescription());
        assertEquals("source-1", clinicalCase.partnerOne().inputs().getFirst().provenance().sourceReference());
        assertEquals(recordedAt, clinicalCase.partnerOne().inputs().getFirst().provenance().recordedAt());
        assertEquals("assay and cycle context", clinicalCase.partnerOne().inputs().getFirst().provenance().methodOrContext());
        assertEquals(new EvaluationContext(evaluatedAt, "current review"), clinicalCase.evaluationContext());
    }

    @Test
    void retainsCrossSubjectAndDuplicateIdentityIssuesForValidation() {
        ClinicalInput partnerTwoInput = input("i1", InformationState.POSITIVE, "value",
                SubjectAttribution.partnerTwo());
        ClinicalInput partnerOneInput = input("duplicate", InformationState.POSITIVE, "one",
                SubjectAttribution.partnerOne());
        ClinicalInput duplicateCoupleInput = input("duplicate", InformationState.NEGATIVE, "two",
                SubjectAttribution.couple());
        ClinicalCase clinicalCase = clinicalCase(
                new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(partnerTwoInput, partnerOneInput)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()),
                new CoupleContext(List.of(duplicateCoupleInput)), List.of());

        var result = new ClinicalInputValidator().validate(clinicalCase);
        assertTrue(result.issues().stream().anyMatch(issue -> issue.code()
                == InputValidationIssue.Code.SUBJECT_ATTRIBUTION_MISMATCH));
        assertTrue(result.issues().stream().anyMatch(issue -> issue.code()
                == InputValidationIssue.Code.DUPLICATE_INPUT_ID));
        assertEquals(2, clinicalCase.partnerOne().inputs().size());
        assertEquals(1, clinicalCase.coupleContext().inputs().size());
    }

    @Test
    void preservesArbitraryPrecisionNumericValueUnitAndGenericReferenceRange() {
        BigDecimal precise = new BigDecimal("12345678901234567890.12345678901234567890");
        var referenceRange = JsonNodeFactory.instance.objectNode()
                .put("text", "clinic supplied representation");
        var input = new ClinicalInput("numeric", "measurement", InformationState.POSITIVE,
                ClinicalInput.decimalValue(precise), SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.LABORATORY_REPORTED, "report", null, null, null),
                "clinic-unit", referenceRange);
        referenceRange.put("text", "changed after construction");
        var clinicalCase = clinicalCase(new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(input)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of());

        var preserved = clinicalCase.partnerOne().inputs().getFirst();
        assertEquals(0, precise.compareTo(preserved.value().decimalValue()));
        assertEquals(precise.scale(), preserved.value().decimalValue().scale());
        assertEquals("clinic-unit", preserved.unit());
        assertEquals("clinic supplied representation", preserved.referenceRange().get("text").asString());
        var exposedRange = (tools.jackson.databind.node.ObjectNode) preserved.referenceRange();
        exposedRange.put("text", "changed through accessor");
        assertEquals("clinic supplied representation", preserved.referenceRange().get("text").asString());
        var issues = new ClinicalInputValidator().validate(clinicalCase).issues();
        assertTrue(issues.isEmpty());
    }

    @Test
    void reportsMissingNumericUnitAndRangeWithoutDroppingOrInterpretingValue() {
        BigDecimal precise = new BigDecimal("9876543210.000000000123456789");
        var input = new ClinicalInput("incomplete-number", "untyped supplied label", InformationState.UNKNOWN,
                ClinicalInput.decimalValue(precise), SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.OTHER, null, null, null, null), null, null);
        var clinicalCase = clinicalCase(new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(input)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of());

        var result = new ClinicalInputValidator().validate(clinicalCase);
        assertEquals(List.of(InputValidationIssue.Code.NUMERIC_UNIT_NOT_SUPPLIED,
                InputValidationIssue.Code.NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED),
                result.issues().stream().map(InputValidationIssue::code).toList());
        assertEquals(0, precise.compareTo(clinicalCase.partnerOne().inputs().getFirst().value().decimalValue()));
        assertEquals(InformationState.UNKNOWN, clinicalCase.partnerOne().inputs().getFirst().state());
        assertNull(clinicalCase.partnerOne().inputs().getFirst().unit());
        assertNull(clinicalCase.partnerOne().inputs().getFirst().referenceRange());
    }

    @Test
    void keepsRepeatedAndConflictingRecordsWithoutDeduplicatingOrChoosingAValue() {
        ClinicalInput first = input("record-1", InformationState.POSITIVE, "reported value A",
                SubjectAttribution.partnerOne());
        ClinicalInput second = input("record-2", InformationState.NEGATIVE, "reported value B",
                SubjectAttribution.partnerOne());
        var clinicalCase = clinicalCase(new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(first, second)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of());

        var result = new ClinicalInputValidator().validate(clinicalCase);
        assertTrue(result.issues().isEmpty());
        assertEquals(List.of("record-1", "record-2"),
                clinicalCase.partnerOne().inputs().stream().map(ClinicalInput::id).toList());
        assertEquals(List.of("reported value A", "reported value B"), clinicalCase.partnerOne().inputs().stream()
                .map(item -> item.value().asString()).toList());
        assertEquals(List.of(InformationState.POSITIVE, InformationState.NEGATIVE), clinicalCase.partnerOne().inputs()
                .stream().map(ClinicalInput::state).toList());
    }

    @Test
    void doesNotParseTextValuesAsMeasurementsAndReportsNonFiniteNumericNodes() {
        ClinicalInput text = input("text", InformationState.UNKNOWN, "123.45", SubjectAttribution.partnerOne());
        ClinicalInput nonFinite = input("non-finite", InformationState.POSITIVE,
                tools.jackson.databind.node.DoubleNode.valueOf(Double.NaN), SubjectAttribution.partnerOne());
        var clinicalCase = clinicalCase(new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(text, nonFinite)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of());

        var issues = new ClinicalInputValidator().validate(clinicalCase).issues();
        assertEquals(1, issues.size());
        assertEquals("non-finite", issues.getFirst().inputId());
        assertEquals(InputValidationIssue.Code.NUMERIC_VALUE_NOT_FINITE, issues.getFirst().code());
        assertEquals("123.45", clinicalCase.partnerOne().inputs().getFirst().value().asString());
    }

    @Test
    void modelCollectionsAndJsonValuesCannotBeMutatedThroughCallers() {
        var originalValue = JsonNodeFactory.instance.objectNode().put("result", "original");
        ClinicalInput input = input("i1", InformationState.POSITIVE, originalValue, SubjectAttribution.partnerOne());
        originalValue.put("result", "changed outside");

        List<ClinicalInput> sourceInputs = new ArrayList<>(List.of(input));
        Partner partner = new Partner(PartnerSlot.PARTNER_ONE, "p1", sourceInputs);
        sourceInputs.clear();
        ClinicalCase clinicalCase = clinicalCase(partner,
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of());

        assertEquals("original", clinicalCase.partnerOne().inputs().getFirst().value().get("result").asString());
        var returnedValue = clinicalCase.partnerOne().inputs().getFirst().value();
        ((tools.jackson.databind.node.ObjectNode) returnedValue).put("result", "changed through accessor");
        assertNotSame(returnedValue, clinicalCase.partnerOne().inputs().getFirst().value());
        assertEquals("original", clinicalCase.partnerOne().inputs().getFirst().value().get("result").asString());
        assertThrows(UnsupportedOperationException.class,
                () -> clinicalCase.partnerOne().inputs().add(input));
        assertThrows(UnsupportedOperationException.class,
                () -> clinicalCase.unresolvedInputs().add(input));
    }

    private ClinicalCase clinicalCase(Partner partnerOne, Partner partnerTwo,
            CoupleContext coupleContext, List<ClinicalInput> unresolved) {
        return new ClinicalCase("case-1", partnerOne, partnerTwo, coupleContext, unresolved,
                new EvaluationContext(Instant.parse("2026-12-22T11:00:00Z"), "evaluation"));
    }

    private ClinicalInput input(String id, InformationState state, String value, SubjectAttribution attribution) {
        return input(id, state, value == null ? null : JsonNodeFactory.instance.textNode(value), attribution);
    }

    private ClinicalInput input(String id, InformationState state,
            tools.jackson.databind.JsonNode value, SubjectAttribution attribution) {
        return new ClinicalInput(id, "reported concept", state, value, attribution,
                new InputProvenance(InputProvenance.Origin.PATIENT_REPORTED, null, null, null, null));
    }
}
