package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.menstrual;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Structured conditions of graph 3.0.0, exercised through the complete generic pipeline. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class StructuredConditionReasoningTests {
    private static final String FHA = "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA";

    @Autowired
    private AssessmentService service;

    @Test
    void hypothalamicProfileNeedsTheWholeRecordedContext() {
        ClinicalInput lh = lab("lh", "lab.lh_result", "LOW", ONE);
        ClinicalInput fsh = lab("fsh", "lab.fsh_result", "NORMAL", ONE);
        ClinicalInput e2 = lab("e2", "lab.estradiol_result", "LOW", ONE);

        AssessmentResult full = service.evaluate(caseWith(lh, fsh, e2, menstrual("m", "AMENORRHEA", ONE)));
        assertTrue(group1(full).contains(FHA));
        assertEquals(Set.of("lh", "m"), contributors(full, "E011"));
        assertEquals(Set.of("fsh", "e2", "m"), contributors(full, "E013"));

        assertFalse(group1(service.evaluate(caseWith(lh, fsh, e2))).contains(FHA));
        assertFalse(group1(service.evaluate(caseWith(lh, fsh, e2, menstrual("m", "REGULAR", ONE)))).contains(FHA));
        assertFalse(group1(service.evaluate(caseWith(lh, fsh, e2, menstrual("m", "AMENORRHEA", TWO)))).contains(FHA));
    }

    @Test
    void oneKnownFailureDecidesAConjunctionWhateverTheOrder() {
        AssessmentResult raisedFsh = service.evaluate(caseWith(lab("fsh", "lab.fsh_result", "RAISED", ONE),
                lab("e2", "lab.estradiol_result", "LOW", ONE)));
        assertEquals(EvaluationOutcome.NOT_SATISFIED, outcome(raisedFsh, "E013"));

        AssessmentResult unknownContext = service.evaluate(caseWith(lab("lh", "lab.lh_result", "LOW", ONE)));
        assertEquals(EvaluationOutcome.INDETERMINATE, outcome(unknownContext, "E011"));
    }

    @Test
    void raisedTestosteroneReachesPcosOnlyThroughTheBiochemicalFinding() {
        AssessmentResult raised = service.evaluate(caseWith(lab("t", "lab.testosterone_result", "RAISED", ONE)));
        assertEquals(EvaluationOutcome.SATISFIED, outcome(raised, "E022"));
        assertEquals(EvaluationOutcome.SATISFIED, outcome(raised, "E015"));
        assertEquals(Set.of("t"), contributors(raised, "E015"));
        assertTrue(presentFeatures(raised).equals(List.of("LG001")));

        AssessmentResult normal = service.evaluate(caseWith(lab("t", "lab.testosterone_result", "NORMAL", ONE)));
        assertEquals(EvaluationOutcome.NOT_SATISFIED, outcome(normal, "E022"));
        assertTrue(edges(normal, "E015").isEmpty());
        assertFalse(group1(normal).contains("PCOS"));
    }

    @Test
    void lowOrNormalFshBelongsToTheApprovedProfileAndRaisedFshDoesNot() {
        for (String fsh : List.of("LOW", "NORMAL", "RAISED")) {
            AssessmentResult result = service.evaluate(caseWith(lab("fsh", "lab.fsh_result", fsh, ONE),
                    lab("e2", "lab.estradiol_result", "LOW", ONE), menstrual("m", "AMENORRHEA", ONE)));
            assertEquals(fsh.equals("RAISED") ? EvaluationOutcome.NOT_SATISFIED : EvaluationOutcome.SATISFIED,
                    outcome(result, "E013"), fsh);
        }
    }

    @Test
    void recordedHirsutismCountsThroughItsApprovedMappingAndAcneAloneDoesNot() {
        AssessmentResult hirsutism = service.evaluate(caseWith(
                finding("h", "symptom.hirsutism", InformationState.POSITIVE, ONE)));
        assertEquals(List.of("LG001"), presentFeatures(hirsutism));
        assertEquals(Set.of("h"), contributors(hirsutism, "E014"));
        for (InformationState state : List.of(InformationState.NEGATIVE, InformationState.UNKNOWN)) {
            assertEquals(List.of(), presentFeatures(service.evaluate(
                    caseWith(finding("h", "symptom.hirsutism", state, ONE)))));
        }
        assertTrue(service.evaluate(caseWith(finding("a", "symptom.acne", InformationState.POSITIVE, ONE)))
                .groupResults().isEmpty());
    }

    @Test
    void amhCountsForReserveOnlyWhenRecordedAsLow() {
        AssessmentResult low = service.evaluate(caseWith(lab("amh", "lab.amh_result", "LOW", ONE),
                lab("fsh", "lab.fsh_result", "RAISED", ONE)));
        assertEquals(Set.of("DIMINISHED_OVARIAN_RESERVE"), group1(low));
        assertEquals(Set.of("amh"), contributors(low, "E055"));

        assertFalse(group1(service.evaluate(caseWith(lab("amh", "lab.amh_result", "NORMAL", ONE))))
                .contains("DIMINISHED_OVARIAN_RESERVE"));
        AssessmentResult number = service.evaluate(caseWith(record("amh", "lab.amh_result",
                JsonMapper.builder().build().createObjectNode().put("measuredValue", 0.1), ONE)));
        assertEquals(EvaluationOutcome.INDETERMINATE, outcome(number, "E055"));
    }

    @Test
    void tubalRiskHistoriesStaySeparateAndNeverCrossPartners() {
        AssessmentResult both = service.evaluate(caseWith(
                finding("c", "history.chlamydia_treatment", InformationState.POSITIVE, ONE),
                finding("e", "history.ectopic_pregnancy", InformationState.POSITIVE, ONE)));
        assertEquals(Set.of("TUBAL_FACTOR_INFERTILITY"), group1(both));
        assertEquals(Set.of("c"), contributors(both, "E056"));
        assertEquals(Set.of("e"), contributors(both, "E057"));

        AssessmentResult unknown = service.evaluate(caseWith(
                finding("c", "history.chlamydia_treatment", InformationState.UNKNOWN, ONE)));
        assertEquals(EvaluationOutcome.INDETERMINATE, outcome(unknown, "E056"));
        assertTrue(group1(unknown).isEmpty());
        AssessmentResult absent = service.evaluate(caseWith(
                finding("c", "history.chlamydia_treatment", InformationState.NEGATIVE, ONE)));
        assertEquals(EvaluationOutcome.NOT_SATISFIED, outcome(absent, "E056"));

        AssessmentResult other = service.evaluate(caseWith(
                finding("c", "history.chlamydia_treatment", InformationState.POSITIVE, TWO)));
        assertTrue(edges(other, "E056").isEmpty());
    }

    @Test
    void aUterineReportWithoutARecordedEffectOnTheCavitySupportsNothingAndSuggestsNothing() {
        AssessmentResult result = service.evaluate(caseWith(
                finding("u", "imaging.uterine_structural_report", InformationState.POSITIVE, ONE)));
        assertTrue(group1(result).isEmpty());
        // E067 needs the doctor's classification. The report alone leaves it open.
        assertEquals(EvaluationOutcome.INDETERMINATE, outcome(result, "E067"));
        assertEquals(List.of("UTERINE_FACTOR_INFERTILITY"), result.differential().group2().stream()
                .map(candidate -> candidate.candidateNodeId()).toList());
        assertTrue(result.investigations().investigations().isEmpty());
    }

    @Test
    void prolactinCountsOnlyWhenRecordedAsRaised() {
        assertTrue(group1(prolactin("RAISED")).contains("HYPERPROLACTINEMIA"));
        assertFalse(group1(prolactin("NORMAL")).contains("HYPERPROLACTINEMIA"));

        ObjectNode number = JsonMapper.builder().build().createObjectNode().put("measuredValue", 999);
        AssessmentResult numberOnly = service.evaluate(caseWith(record("p", "lab.prolactin_result", number, ONE)));
        assertFalse(group1(numberOnly).contains("HYPERPROLACTINEMIA"));
        assertEquals(EvaluationOutcome.INDETERMINATE, outcome(numberOnly, "E068"));
        assertEquals(EvaluationOutcome.NOT_SATISFIED, outcome(prolactin("NORMAL"), "E068"));

        AssessmentResult conflicting = service.evaluate(caseWith(lab("raised", "lab.prolactin_result", "RAISED", ONE),
                lab("normal", "lab.prolactin_result", "NORMAL", ONE)));
        assertFalse(group1(conflicting).contains("HYPERPROLACTINEMIA"));
        assertEquals(EvaluationOutcome.INDETERMINATE, outcome(conflicting, "E068"));
    }

    @Test
    void valuesOutsideTheThreeApprovedClassificationsAreKeptButUnsupported() {
        AssessmentResult result = service.evaluate(caseWith(lab("lh", "lab.lh_result", "LOW_NORMAL", ONE),
                menstrual("m", "AMENORRHEA", ONE)));
        assertEquals(EvaluationOutcome.UNSUPPORTED, outcome(result, "E011"));
    }

    @Test
    void raisedFshAloneNeverSupportsOvarianInsufficiency() {
        AssessmentResult result = service.evaluate(caseWith(lab("fsh", "lab.fsh_result", "RAISED", ONE),
                menstrual("m", "OLIGOMENORRHEA", ONE)));
        assertEquals(EvaluationOutcome.UNSUPPORTED, outcome(result, "E036"));
        assertFalse(group1(result).contains("PREMATURE_OVARIAN_INSUFFICIENCY"));
    }

    /** The features of the counted PCOS criterion that these records establish. */
    private static List<String> presentFeatures(AssessmentResult result) {
        return result.groupResults().stream().filter(group -> group.result().criterion() != null)
                .findFirst().orElseThrow().result().criterion().present();
    }

    private AssessmentResult prolactin(String classification) {
        return service.evaluate(caseWith(lab("p", "lab.prolactin_result", classification, ONE)));
    }

    private static ClinicalInput lab(String id, String concept, String classification, SubjectAttribution subject) {
        return record(id, concept, JsonMapper.builder().build().createObjectNode()
                .put("classification", classification), subject);
    }

    private static ClinicalInput record(String id, String concept, ObjectNode value, SubjectAttribution subject) {
        ClinicalInput plain = finding(id, concept, InformationState.POSITIVE, subject);
        return new ClinicalInput(id, concept, plain.state(), value, subject, plain.provenance());
    }

    private static Set<String> group1(AssessmentResult result) {
        return result.differential().group1().stream().map(candidate -> candidate.candidateNodeId())
                .collect(Collectors.toSet());
    }

    private static List<EdgeEvaluationResult> edges(AssessmentResult result, String edgeId) {
        return result.traversal().evaluatedEdges().stream().filter(edge -> edge.edgeId().equals(edgeId)
                && edge.evaluatedSubject() == Subject.PARTNER_ONE).toList();
    }

    private static EvaluationOutcome outcome(AssessmentResult result, String edgeId) {
        return edges(result, edgeId).getFirst().outcome();
    }

    private static Set<String> contributors(AssessmentResult result, String edgeId) {
        return edges(result, edgeId).getFirst().contributingInputs().stream().map(ClinicalInput::id)
                .collect(Collectors.toSet());
    }
}
