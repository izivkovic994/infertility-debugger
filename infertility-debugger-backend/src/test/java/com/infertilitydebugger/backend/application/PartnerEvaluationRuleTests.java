package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.investigation;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.notPerformed;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget.Basis;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Investigation;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Reason;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;

import tools.jackson.databind.node.StringNode;

/** The approved narrow rule for a partner whose semen analysis has not been done. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class PartnerEvaluationRuleTests {
    private static final String SEMEN = "investigation.semen_analysis";
    private static final ClinicalInput TRYING = finding("t", "couple.trying_duration", InformationState.POSITIVE,
            SubjectAttribution.couple());

    @Autowired
    private AssessmentService service;

    @Test
    void theSuggestionNamesTheMalePartner() {
        AssessmentResult result = service.evaluate(caseWith(TRYING, notPerformed("s", SEMEN, TWO)));
        assertEquals(1, result.investigations().investigations().size());
        Investigation suggestion = result.investigations().investigations().getFirst();
        assertEquals("SEMEN_ANALYSIS", suggestion.investigationId());
        assertEquals(TWO.subject(), suggestion.subject());
        assertEquals(Status.OUTSTANDING, suggestion.questions().getFirst().status());
        assertEquals(Set.of(Basis.PARTNER_EVALUATION), result.unresolvedTargets().getFirst().bases());
        assertEquals(List.of("s", "t"), result.unresolvedTargets().getFirst().upstreamInputIds());
    }

    @Test
    void itNeverPlacesMaleFactorInfertilityAmongTheCandidates() {
        AssessmentResult result = service.evaluate(caseWith(TRYING, notPerformed("s", SEMEN, TWO)));
        assertTrue(result.differential().group1().isEmpty());
        assertTrue(result.differential().group2().stream()
                .noneMatch(candidate -> candidate.candidateNodeId().equals("MALE_FACTOR_INFERTILITY")));
    }

    @Test
    void unknownAnswersNeverHideTheSuggestion() {
        assertOpen(Status.OUTSTANDING, List.of(Reason.NO_RECORD));
        assertOpen(Status.OUTSTANDING, List.of(Reason.NOT_PERFORMED, Reason.APPLICABILITY_UNKNOWN), investigation("s", SEMEN, TWO,
                Applicability.UNKNOWN, Performance.NOT_PERFORMED, ResultAvailability.NO_RESULT_RECORD));
    }

    /** The four situations of the amended rule. Only an unknown performance leaves a suggestion. */
    @Test
    void theRecordsTakenTogetherDecideWhetherTheQuestionIsOpen() {
        ClinicalInput notPerformed = notPerformed("s", SEMEN, TWO);
        ClinicalInput performed = record("r", InformationState.MISSING_NOT_RECORDED, false,
                Performance.PERFORMED, null);
        ClinicalInput notApplicable = investigation("n", SEMEN, TWO, Applicability.KNOWN_NOT_APPLICABLE, null, null);
        ClinicalInput result = finding("r", SEMEN, InformationState.POSITIVE, TWO);
        for (List<ClinicalInput> contradiction : List.of(List.of(notPerformed, performed), List.of(notPerformed, result),
                List.of(notPerformed, notApplicable), List.of(performed, notApplicable))) {
            assertContradiction(
                    contradiction.toArray(ClinicalInput[]::new));
            assertContradiction(
                    contradiction.reversed().toArray(ClinicalInput[]::new));
        }
        for (InformationState finding : List.of(InformationState.POSITIVE, InformationState.NEGATIVE)) {
            assertOpen(Status.OUTSTANDING, List.of(Reason.PERFORMANCE_UNKNOWN, Reason.APPLICABILITY_NOT_RECORDED),
                    record("s", finding, false, Performance.UNKNOWN, null));
        }
        assertNone(TRYING, record("s", InformationState.UNKNOWN, true, null, null));
        assertNone(TRYING, record("s", InformationState.NOT_ASSESSED, false, null,
                Instant.parse("2026-12-01T00:00:00Z")));
    }

    private void assertContradiction(ClinicalInput... records) {
        QuestionStatus question = assertOpen(Status.RECORD_UNCLEAR, records);
        assertEquals(Reason.RECORDS_CONTRADICT, question.reasons().getFirst());
    }

    private void assertOpen(Status status, List<Reason> reasons, ClinicalInput... records) {
        assertEquals(reasons, assertOpen(status, records).reasons());
    }

    private QuestionStatus assertOpen(Status status, ClinicalInput... records) {
        List<ClinicalInput> inputs = new ArrayList<>(List.of(records));
        inputs.add(TRYING);
        AssessmentResult result = service.evaluate(caseWith(inputs.toArray(ClinicalInput[]::new)));
        assertEquals(1, result.unresolvedTargets().size());
        assertEquals(Set.of(Basis.PARTNER_EVALUATION), result.unresolvedTargets().getFirst().bases());
        QuestionStatus question = result.investigations().investigations().getFirst().questions().getFirst();
        assertEquals(status, question.status());
        assertEquals(status != Status.OUTSTANDING, result.investigations().alternatives().isEmpty());
        return question;
    }

    private static ClinicalInput record(String id, InformationState state, boolean withValue,
            Performance performance, Instant performedAt) {
        ClinicalInput plain = finding(id, SEMEN, state, TWO);
        return new ClinicalInput(id, SEMEN, state, withValue ? StringNode.valueOf("reported") : null, TWO,
                plain.provenance(), null, null, null,
                new InvestigationLifecycle(null, performance, null, performedAt));
    }

    @Test
    void theCoupleContextIsEnoughAndNothingElseReplacesIt() {
        assertNone(finding("d", "symptom.acne", InformationState.POSITIVE, ONE));
        assertNone(notPerformed("s", SEMEN, TWO));
        assertNone(finding("t", "couple.trying_duration", InformationState.UNKNOWN, SubjectAttribution.couple()),
                notPerformed("s", SEMEN, TWO));
        // A record that belongs to nobody known, or to her, changes nothing for him.
        for (SubjectAttribution other : List.of(SubjectAttribution.unresolved(), ONE)) {
            AssessmentResult result = service.evaluate(caseWith(TRYING, notPerformed("s", SEMEN, other)));
            Investigation suggestion = result.investigations().investigations().getFirst();
            assertEquals(TWO.subject(), suggestion.subject());
            assertEquals(List.of(Reason.NO_RECORD), suggestion.questions().getFirst().reasons());
            assertEquals(List.of("t"), result.unresolvedTargets().getFirst().upstreamInputIds());
        }
    }

    @Test
    void nothingIsSuggestedWhenItWasDoneReportedOrDoesNotApply() {
        assertNone(TRYING, investigation("s", SEMEN, TWO, Applicability.APPLICABLE, Performance.PERFORMED,
                ResultAvailability.AVAILABLE));
        assertNone(TRYING, investigation("s", SEMEN, TWO, Applicability.APPLICABLE, Performance.PERFORMED,
                ResultAvailability.REPORT_UNAVAILABLE));
        assertNone(TRYING, investigation("s", SEMEN, TWO, Applicability.KNOWN_NOT_APPLICABLE,
                Performance.NOT_PERFORMED, ResultAvailability.NO_RESULT_RECORD));
    }

    @Test
    void otherInvestigationsThatWereNotDoneStillNeedAnOpenQuestion() {
        assertNone(notPerformed("p", "investigation.pelvic_ultrasound", ONE),
                notPerformed("a", "investigation.tubal_patency_assessment", ONE));
    }

    private void assertNone(ClinicalInput... inputs) {
        AssessmentResult result = service.evaluate(caseWith(inputs));
        assertTrue(result.investigations().investigations().isEmpty());
        assertTrue(result.unresolvedTargets().stream()
                .noneMatch(target -> target.bases().contains(Basis.PARTNER_EVALUATION)));
    }
}
