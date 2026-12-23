package com.infertilitydebugger.backend.casemodel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import com.infertilitydebugger.backend.casemodel.InputValidationIssue.Code;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

class ReferenceRangeIssueTests {

    @Test
    void blankUnitsAndRangesWithoutLimitOrTextAreReportedAsMissing() {
        assertEquals(List.of(Code.NUMERIC_UNIT_NOT_SUPPLIED, Code.NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED),
                codes(null, null));
        assertEquals(List.of(Code.NUMERIC_UNIT_NOT_SUPPLIED), codes("  ", "{\"low\":1}"));
        for (String range : List.of("{}", "{\"unit\":\"u\"}", "{\"low\":null,\"text\":\" \"}")) {
            assertEquals(List.of(Code.NUMERIC_REFERENCE_RANGE_NOT_SUPPLIED), codes("u", range), range);
        }
        for (String range : List.of("{\"low\":1}", "{\"high\":0}", "{\"text\":\"below 4\"}",
                "{\"low\":9,\"high\":1}")) {
            assertEquals(List.of(), codes("u", range), range);
        }
    }

    @Test
    void differingUnitTextIsReportedOnlyWhenBothUnitsAreSupplied() {
        assertEquals(List.of(Code.REFERENCE_RANGE_UNIT_DIFFERS), codes("mIU/L", "{\"low\":1,\"unit\":\"mIU/l\"}"));
        assertEquals(List.of(), codes("mIU/L", "{\"low\":1,\"unit\":\"mIU/L\"}"));
        assertEquals(List.of(), codes("mIU/L", "{\"low\":1,\"unit\":\" \"}"));
        assertEquals(List.of(Code.NUMERIC_UNIT_NOT_SUPPLIED), codes(null, "{\"low\":1,\"unit\":\"mIU/L\"}"));
    }

    private static List<Code> codes(String unit, String range) {
        var input = new ClinicalInput("i", "lab.tsh_result", InformationState.POSITIVE,
                ClinicalInput.decimalValue(BigDecimal.ONE), SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.LABORATORY_REPORTED, null, null, null, null), unit,
                range == null ? null : JsonMapper.builder().build().readTree(range));
        var clinicalCase = new ClinicalCase("case", new Partner(PartnerSlot.PARTNER_ONE, "p1", List.of(input)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", List.of()), new CoupleContext(List.of()), List.of(),
                new EvaluationContext(null, null));
        return new ClinicalInputValidator().validate(clinicalCase).issues().stream()
                .map(InputValidationIssue::code).toList();
    }
}
