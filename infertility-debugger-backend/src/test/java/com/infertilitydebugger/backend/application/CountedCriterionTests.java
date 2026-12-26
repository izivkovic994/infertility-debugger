package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.age;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.menstrual;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentResult.NotFittingResult;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidatePresentation;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.AgeGroup;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.Criterion;

import tools.jackson.databind.json.JsonMapper;

/** The PCOS criterion, causes to consider and results that do not fit, through the complete engine. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class CountedCriterionTests {
    private static final ClinicalInput TESTOSTERONE = classified("t", "lab.testosterone_result", "RAISED", ONE);
    private static final ClinicalInput PERIODS = menstrual("m", "OLIGOMENORRHEA", ONE);
    private static final ClinicalInput OVARIES = finding("u", "imaging.pcom_report", InformationState.POSITIVE, ONE);

    @Autowired
    private AssessmentService service;

    /** T raised testosterone, M infrequent periods, U polycystic ovaries. */
    @ParameterizedTest
    @CsvSource(nullValues = "-", value = {
            "TM, 17, SUPPORTED", "TM, 17.9, SUPPORTED", "TM, 18, SUPPORTED", "TM, 24, SUPPORTED", "TM, -, CONSIDER",
            "TU, 17, CONSIDER", "TU, 17.9, CONSIDER", "TU, 18, SUPPORTED", "TU, 24, SUPPORTED", "TU, -, CONSIDER",
            "MU, 17, CONSIDER", "MU, 17.9, CONSIDER", "MU, 18, SUPPORTED", "MU, 24, SUPPORTED", "MU, -, CONSIDER",
            "TMU, 17, SUPPORTED", "TMU, 18, SUPPORTED", "TMU, -, CONSIDER",
            "T, 17, CONSIDER", "T, 18, CONSIDER", "M, 17, CONSIDER", "M, 18, CONSIDER",
            "U, 17, OPEN", "U, 18, CONSIDER"})
    void theFeaturesAndTheAgeDecideTogether(String features, String years, String expected) {
        List<ClinicalInput> inputs = new ArrayList<>();
        if (features.contains("T")) inputs.add(TESTOSTERONE);
        if (features.contains("M")) inputs.add(PERIODS);
        if (features.contains("U")) inputs.add(OVARIES);
        // The age of the other partner never counts.
        inputs.add(age("40", TWO));
        if (years != null) inputs.add(age(years, ONE));
        AssessmentResult result = assess(inputs);
        assertEquals(expected, standing(result));

        Criterion criterion = criterion(result);
        boolean adolescent = "17".equals(years) || "17.9".equals(years);
        assertEquals(years == null ? AgeGroup.NOT_ESTABLISHED : adolescent ? AgeGroup.ADOLESCENT : AgeGroup.ADULT,
                criterion.ageGroup());
        assertEquals(years == null ? List.of() : List.of("age-PARTNER_ONE"), criterion.ageInputIds());
        assertEquals(adolescent ? List.of("E017") : List.of(), criterion.notCounted());
        if (expected.equals("SUPPORTED")) {
            // What does not count is not named as support, and its record stays in the case.
            var support = pcos(result).supportTraces();
            assertEquals(1, support.size());
            assertEquals(features.contains("U") && !adolescent, support.getFirst().originalInputIds().contains("u"));
            assertEquals("LG006", support.getFirst().logicalGroupId());
        }
        // The question stays open, also if its only record does not count at this age.
        var question = result.unresolvedTargets().stream().filter(target -> target.targetId().equals("PCOS")
                && target.subject() == Subject.PARTNER_ONE).findFirst().orElseThrow();
        assertEquals(features.equals("U") || features.contains("U") && !adolescent,
                question.upstreamInputIds().contains("u"));
        assertEquals(inputs.size(), result.clinicalCase().allInputs().size());
    }

    @Test
    void theAgeOfTheOtherPartnerIsNeverUsed() {
        for (String years : List.of("17", "40")) {
            AssessmentResult result = service.evaluate(caseWith(TESTOSTERONE, PERIODS, OVARIES, age(years, TWO)));
            assertEquals("CONSIDER", standing(result));
            assertEquals(AgeGroup.NOT_ESTABLISHED, criterion(result).ageGroup());
        }
    }

    @Test
    void anUnknownContradictoryOrUnclearFeatureIsOpenLikeAnUnrecordedOne() {
        AssessmentResult unrecorded = service.evaluate(caseWith(TESTOSTERONE, age("30", ONE)));
        assertEquals(List.of("E016", "E017"), criterion(unrecorded).open());
        for (List<ClinicalInput> others : List.of(
                List.of(finding("m", "history.menstrual_pattern", InformationState.UNKNOWN, ONE),
                        finding("u", "imaging.pcom_report", InformationState.UNKNOWN, ONE)),
                List.of(finding("m", "history.menstrual_pattern", InformationState.NOT_ASSESSED, ONE),
                        finding("u", "imaging.pcom_report", InformationState.MISSING_NOT_RECORDED, ONE)),
                List.of(menstrual("m1", "REGULAR", ONE), menstrual("m2", "AMENORRHEA", ONE), OVARIES,
                        finding("u2", "imaging.pcom_report", InformationState.NEGATIVE, ONE)),
                // A regular pattern does not exclude ovulatory dysfunction.
                List.of(menstrual("m", "REGULAR", ONE)), List.of(menstrual("m", "OTHER_OR_AMBIGUOUS", ONE)),
                List.of(menstrual("m", "SOMETIMES", ONE)))) {
            List<ClinicalInput> inputs = new ArrayList<>(others);
            inputs.add(TESTOSTERONE);
            inputs.add(age("30", ONE));
            AssessmentResult result = assess(inputs);
            assertEquals("CONSIDER", standing(result));
            assertEquals(criterion(unrecorded).present(), criterion(result).present());
            assertEquals(criterion(unrecorded).open(), criterion(result).open());
            assertEquals(List.of(), criterion(result).absent());
        }
    }

    @Test
    void androgenExcessIsAbsentOnlyIfBothOfItsWaysAreEvaluatedAsAbsent() {
        ClinicalInput normal = classified("t", "lab.testosterone_result", "NORMAL", ONE);
        ClinicalInput noHirsutism = finding("h", "symptom.hirsutism", InformationState.NEGATIVE, ONE);
        assertEquals(List.of("LG001"), androgen(PERIODS, normal, noHirsutism).absent());
        assertEquals(List.of("LG001", "E017"), androgen(PERIODS, normal).open());
        assertEquals(List.of("LG001", "E017"), androgen(PERIODS, noHirsutism).open());
        assertEquals(List.of("LG001", "E017"), androgen(PERIODS, normal, noHirsutism, classified("t2",
                "lab.testosterone_result", "RAISED", ONE)).open());
        assertEquals(List.of("LG001", "E017"), androgen(PERIODS, normal,
                finding("h", "symptom.hirsutism", InformationState.UNKNOWN, ONE)).open());
        assertEquals(List.of("LG001", "E016"), androgen(PERIODS, normal,
                finding("h", "symptom.hirsutism", InformationState.POSITIVE, ONE)).present());
    }

    @Test
    void aCriterionThatCanNoLongerBeMetIsNotAnExclusion() {
        ClinicalInput[] absent = {classified("t", "lab.testosterone_result", "NORMAL", ONE),
                finding("h", "symptom.hirsutism", InformationState.NEGATIVE, ONE),
                finding("u", "imaging.pcom_report", InformationState.NEGATIVE, ONE), PERIODS, age("30", ONE)};
        AssessmentResult result = service.evaluate(caseWith(absent));
        assertEquals("NO_CURRENT_GRAPH_SUPPORTED_SUPPORT", standing(result));
        assertEquals(List.of("E016"), criterion(result).present());
        assertEquals(List.of("LG001", "E017"), criterion(result).absent());
    }

    @Test
    void withoutAPresentFeatureTheQuestionIsOpenAndNoSupportIsStated() {
        AssessmentResult result = service.evaluate(caseWith(age("30", ONE),
                finding("u", "imaging.pcom_report", InformationState.NEGATIVE, ONE)));
        assertEquals("OPEN", standing(result));
        assertTrue(pcos(result).supportTraces().isEmpty() && pcos(result).considerationTraces().isEmpty());
        assertTrue(service.evaluate(caseWith(age("30", ONE))).differential().group2().isEmpty());
    }

    @Test
    void absentPeriodsSupportFhaAndLeavePcosToConsider() {
        AssessmentResult result = service.evaluate(caseWith(age("24", ONE), menstrual("m", "AMENORRHEA", ONE),
                classified("lh", "lab.lh_result", "LOW", ONE)));
        assertEquals(List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA"), result.differential().group1().stream()
                .map(CandidatePresentation::candidateNodeId).toList());
        assertEquals("CONSIDER", standing(result));
    }

    @Test
    void tshOnlyRaisesConsiderationAndNeverCountsForPcos() {
        for (String value : List.of("LOW", "RAISED", "NORMAL")) {
            AssessmentResult result = service.evaluate(caseWith(classified("tsh", "lab.tsh_result", value, ONE)));
            assertTrue(result.differential().group1().isEmpty());
            assertTrue(result.groupResults().isEmpty());
            if (value.equals("NORMAL")) {
                assertTrue(result.differential().group2().isEmpty());
                continue;
            }
            CandidatePresentation thyroid = result.differential().group2().getFirst();
            assertEquals("THYROID_DYSFUNCTION", thyroid.candidateNodeId());
            assertTrue(thyroid.toConsider());
            assertTrue(thyroid.supportTraces().isEmpty());
            assertEquals("E064", thyroid.considerationTraces().getFirst().edgeId());
            // The cause stays an open question, with the record that raised it.
            var question = result.unresolvedTargets().getFirst();
            assertEquals("THYROID_DYSFUNCTION", question.targetId());
            assertEquals(List.of("tsh"), question.upstreamInputIds());
        }
    }

    @Test
    void aResultThatDoesNotFitStandsBesideTheCauseAndChangesNothing() {
        ClinicalInput history = finding("c", "history.chlamydia_treatment", InformationState.POSITIVE, ONE);
        ClinicalInput open = classified("p", "investigation.tubal_patency_assessment", "OPEN", ONE);
        AssessmentResult without = service.evaluate(caseWith(history));
        AssessmentResult with = service.evaluate(caseWith(history, open));
        assertEquals(List.of(new NotFittingResult("TUBAL_FACTOR_INFERTILITY", Subject.PARTNER_ONE, "E065", List.of("p"))),
                with.notFitting());
        // The placement and the support are the same as without the result.
        assertEquals(1, with.differential().group1().size());
        assertEquals(without.differential().group1().getFirst().supportTraces(),
                with.differential().group1().getFirst().supportTraces());
        assertEquals(without.differential().group1().getFirst().limitation(),
                with.differential().group1().getFirst().limitation());
        assertTrue(with.differential().group2().stream()
                .noneMatch(candidate -> candidate.candidateNodeId().equals("TUBAL_FACTOR_INFERTILITY")));
        assertTrue(without.notFitting().isEmpty());

        // Not without a supported cause, not for an unclear, blocked or unknown result, and not across partners.
        assertTrue(service.evaluate(caseWith(open)).notFitting().isEmpty());
        for (String value : List.of("UNCLEAR", "BOTH_SIDES_BLOCKED", "SOMETHING")) {
            assertTrue(service.evaluate(caseWith(history, classified("p", "investigation.tubal_patency_assessment",
                    value, ONE))).notFitting().isEmpty(), value);
        }
        assertTrue(service.evaluate(caseWith(finding("g", "symptom.galactorrhea", InformationState.POSITIVE, ONE),
                classified("p", "lab.prolactin_result", "NORMAL", TWO))).notFitting().isEmpty());
    }

    /** Only the record whose own condition fails is named, not the other records of the relationship. */
    @Test
    void onlyTheResultWhoseConditionFailsIsNamed() {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m", "AMENORRHEA", ONE),
                classified("fsh", "lab.fsh_result", "LOW", ONE), classified("e2", "lab.estradiol_result", "LOW", ONE),
                classified("lh", "lab.lh_result", "NORMAL", ONE)));
        assertEquals(List.of(new NotFittingResult("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", Subject.PARTNER_ONE, "E011",
                List.of("lh"))), result.notFitting());
    }

    @Test
    void anExplicitlyAbsentSymptomIsNotShownAsAResultThatDoesNotFit() {
        AssessmentResult result = service.evaluate(caseWith(
                finding("d", "symptom.dysmenorrhea", InformationState.POSITIVE, ONE),
                finding("p", "symptom.deep_dyspareunia", InformationState.NEGATIVE, ONE)));
        assertFalse(result.differential().group1().isEmpty());
        assertTrue(result.notFitting().isEmpty());
    }

    private Criterion androgen(ClinicalInput... inputs) {
        return criterion(service.evaluate(caseWith(inputs)));
    }

    private AssessmentResult assess(List<ClinicalInput> inputs) {
        return service.evaluate(caseWith(inputs.toArray(ClinicalInput[]::new)));
    }

    private static Criterion criterion(AssessmentResult result) {
        return result.groupResults().stream().filter(group -> group.result().groupId().equals("LG006"))
                .findFirst().orElseThrow().result().criterion();
    }

    private static CandidatePresentation pcos(AssessmentResult result) {
        var differential = result.differential();
        return java.util.stream.Stream.of(differential.group1(), differential.group2(), differential.contextual())
                .flatMap(List::stream).filter(candidate -> candidate.candidateNodeId().equals("PCOS"))
                .findFirst().orElseThrow();
    }

    private static String standing(AssessmentResult result) {
        CandidatePresentation pcos = pcos(result);
        return switch (pcos.category()) {
            case GROUP_1_GRAPH_SUPPORTED_PROVISIONAL -> "SUPPORTED";
            case GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION -> pcos.toConsider() ? "CONSIDER" : "OPEN";
            case CONTEXTUAL -> pcos.contextCategory().name();
        };
    }

    private static ClinicalInput classified(String id, String concept, String value, SubjectAttribution subject) {
        ClinicalInput plain = finding(id, concept, InformationState.POSITIVE, subject);
        return new ClinicalInput(id, concept, plain.state(), JsonMapper.builder().build().createObjectNode()
                .put("classification", value), subject, plain.provenance());
    }
}
