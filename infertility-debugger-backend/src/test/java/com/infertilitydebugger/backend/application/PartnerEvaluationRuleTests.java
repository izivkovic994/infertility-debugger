package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.investigation;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.notPerformed;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget.Basis;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService.Discovered;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService.RecordClass;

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
        assertEquals(1, result.investigations().records().size());
        Discovered suggestion = result.investigations().records().getFirst();
        assertEquals("SEMEN_ANALYSIS", suggestion.mapping().investigationId());
        assertEquals(TWO.subject(), suggestion.subject());
        assertEquals(RecordClass.POTENTIAL_GRAPH_COVERAGE, suggestion.classification());
        assertEquals(Set.of(Basis.PARTNER_EVALUATION), result.unresolvedTargets().getFirst().bases());
        assertEquals(List.of("s", "t"), suggestion.target().upstreamInputIds());
    }

    @Test
    void aSemenAnalysisRecordedForTheFemalePartnerSuggestsNothing() {
        assertNone(TRYING, notPerformed("s", SEMEN, ONE));
    }

    @Test
    void itNeverPlacesMaleFactorInfertilityAmongTheCandidates() {
        AssessmentResult result = service.evaluate(caseWith(TRYING, notPerformed("s", SEMEN, TWO)));
        assertTrue(result.differential().group1().isEmpty());
        assertTrue(result.differential().group2().stream()
                .noneMatch(candidate -> candidate.candidateNodeId().equals("MALE_FACTOR_INFERTILITY")));
    }

    @Test
    void unknownApplicabilityAsksForClarification() {
        AssessmentResult result = service.evaluate(caseWith(TRYING, investigation("s", SEMEN, TWO,
                Applicability.UNKNOWN, Performance.NOT_PERFORMED, ResultAvailability.NO_RESULT_RECORD)));
        assertEquals(RecordClass.REQUIRES_CLARIFICATION,
                result.investigations().records().getFirst().classification());
    }

    @Test
    void nothingIsSuggestedWithoutANamedProviderOrTheCoupleContext() {
        assertNone(TRYING);
        assertNone(TRYING, finding("d", "symptom.acne", InformationState.POSITIVE, ONE));
        assertNone(notPerformed("s", SEMEN, TWO));
        assertNone(finding("t", "couple.trying_duration", InformationState.UNKNOWN, SubjectAttribution.couple()),
                notPerformed("s", SEMEN, TWO));
        assertNone(TRYING, notPerformed("s", SEMEN, SubjectAttribution.unresolved()));
    }

    @Test
    void nothingIsSuggestedWhenItWasDoneReportedOrDoesNotApply() {
        assertNone(TRYING, investigation("s", SEMEN, TWO, Applicability.APPLICABLE, Performance.PERFORMED,
                ResultAvailability.AVAILABLE));
        assertNone(TRYING, investigation("s", SEMEN, TWO, Applicability.APPLICABLE, Performance.PERFORMED,
                ResultAvailability.REPORT_UNAVAILABLE));
        assertNone(TRYING, investigation("s", SEMEN, TWO, Applicability.KNOWN_NOT_APPLICABLE,
                Performance.NOT_PERFORMED, ResultAvailability.NO_RESULT_RECORD));
        assertNone(TRYING, notPerformed("s", SEMEN, TWO), finding("r", SEMEN, InformationState.POSITIVE, TWO));
    }

    @Test
    void otherInvestigationsThatWereNotDoneStillNeedAnOpenQuestion() {
        assertNone(TRYING, notPerformed("p", "investigation.pelvic_ultrasound", ONE),
                notPerformed("a", "investigation.tubal_patency_assessment", ONE));
    }

    private void assertNone(ClinicalInput... inputs) {
        AssessmentResult result = service.evaluate(caseWith(inputs));
        assertTrue(result.investigations().records().isEmpty());
        assertTrue(result.unresolvedTargets().stream()
                .noneMatch(target -> target.bases().contains(Basis.PARTNER_EVALUATION)));
    }
}
