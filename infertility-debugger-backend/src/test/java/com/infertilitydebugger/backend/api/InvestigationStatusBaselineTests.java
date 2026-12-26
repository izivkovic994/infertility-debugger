package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Reason;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;

import tools.jackson.databind.JsonNode;

/** Compares the calculated statuses with those approved in the regression baseline of TASK-041. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class InvestigationStatusBaselineTests {
    @Autowired
    private InvestigationTargetMappingCatalog catalog;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private ConditionEvaluator conditions;

    @Test
    void everyApprovedStatusOfTheStoredCasesIsCalculated() {
        int compared = 0;
        for (var approvedCase : RegressionBaseline.APPROVED.get("cases").properties()) {
            for (JsonNode expected : approvedCase.getValue().get("investigationsAfter")) {
                QuestionStatus actual = status(approvedCase.getKey(), expected.get("edgeId").asString(),
                        Subject.valueOf(expected.get("subject").asString()));
                List<String> reasons = new ArrayList<>();
                expected.get("reasons").forEach(reason -> reasons.add(reason.asString()));
                assertEquals(expected.get("status").asString(), actual.status().name(), approvedCase.getKey());
                assertEquals(reasons, actual.reasons().stream().map(Reason::name).toList(), approvedCase.getKey());
                assertEquals(expected.get("target").asString(), actual.link().targetId());
                compared++;
            }
        }
        // 57 before the age was required. With it, one stored case has two further questions about PCOS.
        assertEquals(59, compared);
    }

    /**
     * The four approved semen analysis situations. Performed closes the question and leaves no status in a
     * response, so situations 3 and 4 are checked here directly.
     */
    @ParameterizedTest
    @CsvSource({
            "1, semen-performed-and-not-performed,   RECORD_UNCLEAR, RECORDS_CONTRADICT NOT_PERFORMED APPLICABILITY_NOT_RECORDED",
            "1, semen-applicable-and-not-applicable, RECORD_UNCLEAR, RECORDS_CONTRADICT NOT_PERFORMED",
            "1, semen-performed-and-not-applicable,  RECORD_UNCLEAR, RECORDS_CONTRADICT",
            "2, semen-positive-performance-unknown,  OUTSTANDING, PERFORMANCE_UNKNOWN APPLICABILITY_NOT_RECORDED",
            "2, semen-negative-performance-unknown,  OUTSTANDING, PERFORMANCE_UNKNOWN APPLICABILITY_NOT_RECORDED",
            "3, semen-value-with-unknown-state,      PERFORMED,",
            "4, semen-performed-at-only,             PERFORMED,"})
    void theSemenAnalysisSituationsHaveTheApprovedStatus(int situation, String name, Status status, String reasons) {
        QuestionStatus actual = status(name, "E042", Subject.PARTNER_TWO);
        assertEquals(status, actual.status());
        assertEquals(reasons == null ? List.of() : List.of(reasons.split(" ")),
                actual.reasons().stream().map(Reason::name).toList());

        // Next-Step 3.0, condition 2: the question is open unless the status is Performed or Not applicable.
        JsonNode approved = RegressionBaseline.APPROVED.at("/cases/" + name);
        assertEquals(situation, approved.get("semenAnalysisSituation").asInt());
        boolean openAfter = false;
        for (JsonNode target : approved.get("unresolvedTargetsAfter")) {
            openAfter |= target.toString().contains("MALE_FACTOR_INFERTILITY");
        }
        assertEquals(openAfter, status != Status.PERFORMED && status != Status.NOT_APPLICABLE);
    }

    private QuestionStatus status(String name, String edgeId, Subject partner) {
        byte[] request = RegressionBaseline.stored(name).get("request").toString().getBytes(StandardCharsets.UTF_8);
        List<ClinicalInput> inputs = ClinicalCaseMapper.toCase(new AssessmentRequestReader().read(request)).allInputs();
        var link = catalog.entries().stream().filter(entry -> entry.edgeId().equals(edgeId)).findFirst().orElseThrow();
        return new InvestigationStatusCalculator(catalog, mapping, graph, conditions).status(link, partner, inputs);
    }
}
