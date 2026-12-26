package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.menstrual;
import static com.infertilitydebugger.backend.reasoning.EvaluationOutcome.INDETERMINATE;
import static com.infertilitydebugger.backend.reasoning.EvaluationOutcome.NOT_EVALUABLE;
import static com.infertilitydebugger.backend.reasoning.EvaluationOutcome.NOT_SATISFIED;
import static com.infertilitydebugger.backend.reasoning.EvaluationOutcome.SATISFIED;
import static com.infertilitydebugger.backend.reasoning.EvaluationOutcome.UNSUPPORTED;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.RangeComparison.Position;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/** Recorded classifications and range comparisons in the conditions of the graph. All results are synthetic. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class ClassificationConditionTests {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final String TUBES = "investigation.tubal_patency_assessment";
    private static final String SEMEN = "investigation.semen_analysis";
    private static final String UTERUS = "imaging.uterine_structural_report";

    @Autowired
    private AssessmentService service;
    @Autowired
    private RelationshipEvaluator relationships;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private VocabularyRegistry vocabulary;

    /** Every recognized value of the new classifications, and one unknown word for each. */
    @ParameterizedTest
    @CsvSource({
            "E064, lab.tsh_result, LOW, SATISFIED", "E064, lab.tsh_result, NORMAL, NOT_SATISFIED",
            "E064, lab.tsh_result, RAISED, SATISFIED", "E064, lab.tsh_result, raised, UNSUPPORTED",
            "E065, " + TUBES + ", OPEN, NOT_SATISFIED", "E065, " + TUBES + ", ONE_SIDE_BLOCKED, SATISFIED",
            "E065, " + TUBES + ", BOTH_SIDES_BLOCKED, SATISFIED", "E065, " + TUBES + ", UNCLEAR, INDETERMINATE",
            "E065, " + TUBES + ", BLOCKED, UNSUPPORTED",
            "E066, " + SEMEN + ", WITHIN_WHO_REFERENCE, NOT_SATISFIED",
            "E066, " + SEMEN + ", OUTSIDE_WHO_REFERENCE, SATISFIED", "E066, " + SEMEN + ", UNCLEAR, INDETERMINATE",
            "E066, " + SEMEN + ", ABNORMAL, UNSUPPORTED",
            "E067, " + UTERUS + ", AFFECTS_CAVITY, SATISFIED",
            "E067, " + UTERUS + ", DOES_NOT_AFFECT_CAVITY, NOT_SATISFIED", "E067, " + UTERUS + ", UNCLEAR, INDETERMINATE",
            "E067, " + UTERUS + ", FIBROID, UNSUPPORTED",
    })
    void everyValueOfANewClassificationHasItsApprovedResult(String edge, String concept, String value,
            EvaluationOutcome expected) {
        ClinicalCase clinicalCase = caseWith(classified("r", concept, value, subjectOf(edge)));
        assertEquals(expected, condition(edge, clinicalCase));

        // The finding of a tubal or semen result exists only for the value that shows it, so the other values
        // do not reach the relationship at all.
        String cause = target(edge);
        AssessmentResult result = service.evaluate(clinicalCase);
        assertEquals(expected == SATISFIED, pointedTo(result).contains(cause));
        assertEquals(expected == SATISFIED && !edge.equals("E064"), group1(result).contains(cause));
        for (EdgeEvaluationResult reached : edges(result, edge)) assertEquals(expected, reached.outcome());
        assertEquals(expected == SATISFIED || Set.of("E064", "E067").contains(edge), !edges(result, edge).isEmpty());
    }

    @Test
    void theTestedValuesAreAllValuesOfTheVocabulary() {
        assertEquals(Set.of("OPEN", "ONE_SIDE_BLOCKED", "BOTH_SIDES_BLOCKED", "UNCLEAR"), values(TUBES));
        assertEquals(Set.of("WITHIN_WHO_REFERENCE", "OUTSIDE_WHO_REFERENCE", "UNCLEAR"), values(SEMEN));
        assertEquals(Set.of("AFFECTS_CAVITY", "DOES_NOT_AFFECT_CAVITY", "UNCLEAR"), values(UTERUS));
        assertEquals(Set.of("LOW", "NORMAL", "RAISED"), values("lab.tsh_result"));
    }

    @ParameterizedTest
    @CsvSource({"E064, lab.tsh_result, RAISED, NORMAL", "E065, " + TUBES + ", BOTH_SIDES_BLOCKED, OPEN",
            "E066, " + SEMEN + ", OUTSIDE_WHO_REFERENCE, WITHIN_WHO_REFERENCE",
            "E067, " + UTERUS + ", AFFECTS_CAVITY, DOES_NOT_AFFECT_CAVITY"})
    void everyOtherRecordStaysOpenAndNothingIsAssumed(String edge, String concept, String qualifying, String opposite) {
        SubjectAttribution subject = subjectOf(edge);
        assertEquals(INDETERMINATE, condition(edge, caseWith()));
        for (InformationState state : InformationState.values()) {
            ClinicalInput withoutClassification = finding("r", concept, state, subject);
            assertEquals(state == InformationState.NOT_APPLICABLE ? NOT_EVALUABLE : INDETERMINATE,
                    condition(edge, caseWith(withoutClassification)), state.name());
            if (state == InformationState.POSITIVE) continue;
            // A classification never overrides the state of its record.
            assertEquals(INDETERMINATE, condition(edge,
                    caseWith(record("r", concept, state, classification(qualifying), subject, null, null))), state.name());
        }

        ClinicalInput supports = classified("supports", concept, qualifying, subject);
        ClinicalInput opposes = classified("opposes", concept, opposite, subject);
        ClinicalInput denied = finding("denied", concept, InformationState.NEGATIVE, subject);
        for (ClinicalInput other : List.of(opposes, denied)) {
            AssessmentResult result = service.evaluate(caseWith(supports, other));
            EdgeEvaluationResult conflict = edges(result, edge).getFirst();
            assertEquals(INDETERMINATE, conflict.outcome());
            assertEquals(Set.of("supports", other.id()), conflict.contributingInputs().stream()
                    .map(ClinicalInput::id).collect(Collectors.toSet()));
            assertFalse(pointedTo(result).contains(target(edge)));
        }

        // Correcting or removing the record leaves nothing of the earlier result.
        assertTrue(pointedTo(service.evaluate(caseWith(supports))).contains(target(edge)));
        assertFalse(pointedTo(service.evaluate(caseWith(classified("supports", concept, opposite, subject))))
                .contains(target(edge)));
        assertTrue(pointedTo(service.evaluate(caseWith())).isEmpty());
    }

    @Test
    void reportTextIsNeverInterpreted() {
        for (String text : List.of("normal", "tubes open", "both sides blocked", "BOTH_SIDES_BLOCKED",
                "OUTSIDE_WHO_REFERENCE", "AFFECTS_CAVITY", "raised", "RAISED")) {
            for (var edge : Map.of("E064", "lab.tsh_result", "E065", TUBES, "E066", SEMEN, "E067", UTERUS).entrySet()) {
                for (JsonNode value : List.of((JsonNode) JsonNodeFactory.instance.stringNode(text),
                        JSON.createObjectNode().put("reportedDetails", text))) {
                    ClinicalCase clinicalCase = caseWith(record("r", edge.getValue(), InformationState.POSITIVE, value,
                            subjectOf(edge.getKey()), null, null));
                    assertEquals(INDETERMINATE, condition(edge.getKey(), clinicalCase), edge + " " + text);
                    assertTrue(pointedTo(service.evaluate(clinicalCase)).isEmpty());
                }
            }
        }
    }

    @Test
    void anAbnormalSemenResultConcernsTheMalePartnerOnly() {
        AssessmentResult hers = service.evaluate(caseWith(classified("r", SEMEN, "OUTSIDE_WHO_REFERENCE", ONE)));
        assertFalse(group1(hers).contains(target("E066")));
        assertEquals(NOT_EVALUABLE, relationships.evaluateCondition("E066", Subject.PARTNER_ONE,
                caseWith(classified("r", SEMEN, "OUTSIDE_WHO_REFERENCE", ONE))).outcome());
    }

    @Test
    void irregularPeriodsDoNotEstablishOvulatoryDysfunction() {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m", "IRREGULAR", ONE)));
        assertEquals(INDETERMINATE, edges(result, "E001").getFirst().outcome());
        assertEquals(NOT_SATISFIED, edges(result, "E001").getFirst().conditionOutcome());
        assertNull(edges(result, "E001").getFirst().derivedConceptResult());
        assertTrue(edges(result, "E016").isEmpty());
        assertTrue(group1(result).isEmpty());
    }

    @Test
    void anAmbiguousPatternLeavesAConditionOpenInsteadOfFailingIt() {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m", "OTHER_OR_AMBIGUOUS", ONE),
                classified("lh", "lab.lh_result", "LOW", ONE)));
        assertEquals(INDETERMINATE, edges(result, "E001").getFirst().conditionOutcome());
        assertEquals(INDETERMINATE, edges(result, "E011").getFirst().outcome());
    }

    /**
     * The condition decides whether the investigation concerns the case. A record of it is still no result.
     * E058 accepts "Other or ambiguous" itself; E070 does not, so the same answer leaves E070 open.
     */
    @ParameterizedTest
    @CsvSource({"E058, IRREGULAR, SATISFIED", "E058, OTHER_OR_AMBIGUOUS, SATISFIED",
            "E058, OLIGOMENORRHEA, NOT_SATISFIED", "E058, AMENORRHEA, NOT_SATISFIED", "E058, REGULAR, NOT_SATISFIED",
            "E058, SOMETIMES, UNSUPPORTED", "E070, OLIGOMENORRHEA, SATISFIED", "E070, AMENORRHEA, SATISFIED",
            "E070, IRREGULAR, SATISFIED", "E070, REGULAR, NOT_SATISFIED", "E070, OTHER_OR_AMBIGUOUS, INDETERMINATE"})
    void theConditionOfAnInvestigationIsEvaluatedWithoutARecordOfIt(String edge, String pattern,
            EvaluationOutcome expected) {
        var result = relationships.evaluateCondition(edge, Subject.PARTNER_ONE,
                caseWith(menstrual("m", pattern, ONE), menstrual("other", "AMENORRHEA", TWO)));
        assertEquals(expected, result.outcome());
        assertEquals(List.of("m"), result.contributingInputs().stream().map(ClinicalInput::id).toList());

        AssessmentResult recorded = service.evaluate(caseWith(menstrual("m", pattern, ONE),
                finding("i", "investigation.ovulation_assessment", InformationState.POSITIVE, ONE)));
        assertEquals(UNSUPPORTED, edges(recorded, "E058").getFirst().outcome());
    }

    @Test
    void theConditionOfAnInvestigationMayUseTheComparison() {
        var raised = relationships.evaluateCondition("E069", Subject.PARTNER_ONE,
                caseWith(lab("t", "lab.testosterone_result", "2.6", "nmol/L", "0", "1.9")));
        assertEquals(SATISFIED, raised.outcome());
        assertEquals(Position.ABOVE, raised.rangeComparisons().getFirst().position());
        assertEquals(INDETERMINATE, relationships.evaluateCondition("E069", Subject.PARTNER_ONE, caseWith()).outcome());
    }

    /** Row 16 of the matrix, and that the comparison is named as the basis. */
    @Test
    void aProlactinNumberAboveItsRangeCountsOnlyWhileNothingIsClassified() {
        ClinicalInput number = lab("p", "lab.prolactin_result", "700", "mIU/L", "110", "560");
        AssessmentResult result = service.evaluate(caseWith(number));
        assertTrue(group1(result).contains("HYPERPROLACTINEMIA"));
        EdgeEvaluationResult edge = edges(result, "E068").getFirst();
        assertEquals(SATISFIED, edge.outcome());
        assertEquals(Position.ABOVE, edge.rangeComparisons().getFirst().position());
        assertComparison(result, Position.ABOVE, false, true);
        assertEquals(number, edge.contributingInputs().getFirst(), "nothing is added to the record");

        AssessmentResult classified = service.evaluate(caseWith(classifiedLab("p", "lab.prolactin_result", "NORMAL",
                "700", "mIU/L", "110", "560")));
        assertEquals(NOT_SATISFIED, edges(classified, "E068").getFirst().outcome());
        assertTrue(edges(classified, "E068").getFirst().rangeComparisons().isEmpty());
        assertComparison(classified, Position.ABOVE, true, false);
        assertEquals("NORMAL", classified.clinicalCase().allInputs().getFirst().value().path("classification").asString());

        // An unrecognized word is not replaced by the comparison.
        AssessmentResult unrecognized = service.evaluate(caseWith(classifiedLab("p", "lab.prolactin_result", "HIGHISH",
                "700", "mIU/L", "110", "560")));
        assertEquals(UNSUPPORTED, edges(unrecognized, "E068").getFirst().outcome());
        assertComparison(unrecognized, Position.ABOVE, false, false);
    }

    /** Row 17 of the matrix. The result only raises consideration, whichever side of the range it is on. */
    @Test
    void aTshNumberOutsideItsRangeSatisfiesItsRelationship() {
        for (var expected : Map.of("0.10", SATISFIED, "2.0", NOT_SATISFIED, "7.5", SATISFIED).entrySet()) {
            AssessmentResult result = service.evaluate(caseWith(
                    lab("t", "lab.tsh_result", expected.getKey(), "mIU/L", "0.35", "4.94")));
            assertEquals(expected.getValue(), edges(result, "E064").getFirst().outcome());
            assertTrue(result.rangeComparisons().getFirst().usedInEvaluation());
            assertTrue(group1(result).isEmpty());
            assertEquals(expected.getValue() == SATISFIED ? Set.of("THYROID_DYSFUNCTION") : Set.of(), pointedTo(result));
        }
    }

    /** Section 2.2: E011 accepts Low, E013 accepts Low or Normal, E068 accepts Raised. */
    @ParameterizedTest
    @CsvSource(nullValues = "-", value = {
            "2.0, 3.0, 8.1, SATISFIED, SATISFIED, NOT_SATISFIED", "5.5, 3.0, 8.1, NOT_SATISFIED, SATISFIED, NOT_SATISFIED",
            "12.0, 3.0, 8.1, NOT_SATISFIED, NOT_SATISFIED, SATISFIED",
            "5.5, -, 8.1, INDETERMINATE, SATISFIED, NOT_SATISFIED", "5.5, 3.0, -, NOT_SATISFIED, INDETERMINATE, INDETERMINATE",
            "5.5, -, -, INDETERMINATE, INDETERMINATE, INDETERMINATE"})
    void aConditionIsDecidedOnlyIfEveryPossibleValueAgrees(String number, String low, String high,
            EvaluationOutcome onlyLow, EvaluationOutcome lowOrNormal, EvaluationOutcome onlyRaised) {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m", "AMENORRHEA", ONE),
                classified("e2", "lab.estradiol_result", "LOW", ONE),
                lab("lh", "lab.lh_result", number, "IU/L", low, high),
                lab("fsh", "lab.fsh_result", number, "IU/L", low, high),
                lab("prolactin", "lab.prolactin_result", number, "IU/L", low, high)));
        assertEquals(onlyLow, edges(result, "E011").getFirst().outcome());
        assertEquals(lowOrNormal, edges(result, "E013").getFirst().outcome());
        assertEquals(onlyRaised, edges(result, "E068").getFirst().outcome());
    }

    @Test
    void aValueWithinItsRangeNeverCountsAgainstACause() {
        ClinicalInput galactorrhea = finding("g", "symptom.galactorrhea", InformationState.POSITIVE, ONE);
        AssessmentResult without = service.evaluate(caseWith(galactorrhea));
        AssessmentResult with = service.evaluate(caseWith(galactorrhea,
                lab("p", "lab.prolactin_result", "300", "mIU/L", "110", "560")));
        assertTrue(group1(without).contains("HYPERPROLACTINEMIA"));
        assertEquals(group1(without), group1(with));
    }

    @Test
    void twoResultsAreKeptAndDecideTogether() {
        ClinicalInput above = lab("above", "lab.prolactin_result", "700", "mIU/L", "110", "560");
        ClinicalInput within = lab("within", "lab.prolactin_result", "300", "mIU/L", "110", "560");
        ClinicalInput raised = classified("raised", "lab.prolactin_result", "RAISED", ONE);
        ClinicalInput notCompared = lab("no-range", "lab.prolactin_result", "700", "mIU/L", null, null);
        ClinicalInput notAbove = lab("one-limit", "lab.prolactin_result", "300", "mIU/L", null, "560");
        assertTogether(above, within, INDETERMINATE);
        assertTogether(raised, within, INDETERMINATE);
        assertTogether(raised, above, SATISFIED);
        assertTogether(raised, notCompared, INDETERMINATE);
        assertTogether(within, notAbove, NOT_SATISFIED);
    }

    @Test
    void progesteroneIsComparedButUsedByNoRelationship() {
        AssessmentResult result = service.evaluate(caseWith(lab("p", "lab.progesterone_result", "5.0", "nmol/L", null, "2"),
                finding("h", "symptom.hirsutism", InformationState.POSITIVE, ONE)));
        assertComparison(result, Position.ABOVE, false, false);
    }

    /** No published AMH range could be checked, so this range is invented for testing. */
    @Test
    void anAmhNumberBelowAnInventedRangeCountsAsLow() {
        AssessmentResult result = service.evaluate(caseWith(lab("amh", "lab.amh_result", "1", "invented", "10", "20")));
        assertEquals(SATISFIED, edges(result, "E055").getFirst().outcome());
    }

    private void assertTogether(ClinicalInput one, ClinicalInput other, EvaluationOutcome expected) {
        for (ClinicalCase clinicalCase : List.of(caseWith(one, other), caseWith(other, one))) {
            EdgeEvaluationResult edge = edges(service.evaluate(clinicalCase), "E068").getFirst();
            assertEquals(expected, edge.outcome(), one.id() + " " + other.id());
            assertEquals(2, edge.contributingInputs().size());
        }
    }

    private static void assertComparison(AssessmentResult result, Position position, boolean differs, boolean used) {
        assertEquals(1, result.rangeComparisons().size());
        var comparison = result.rangeComparisons().getFirst();
        assertEquals(position, comparison.comparison().position());
        assertEquals(differs, comparison.comparison().differsFromClassification());
        assertEquals(used, comparison.usedInEvaluation());
    }

    private EvaluationOutcome condition(String edge, ClinicalCase clinicalCase) {
        return relationships.evaluateCondition(edge, subjectOf(edge).subject(), clinicalCase).outcome();
    }

    private Set<String> values(String concept) {
        assertTrue(mapping.lookupConditionField(concept).isPresent());
        return vocabulary.definition(concept, "/classification").recognizedValues();
    }

    private String target(String edgeId) {
        return graph.edges().stream().filter(edge -> edge.id().equals(edgeId)).findFirst().orElseThrow().target();
    }

    private static SubjectAttribution subjectOf(String edge) {
        return edge.equals("E066") ? TWO : ONE;
    }

    private static List<EdgeEvaluationResult> edges(AssessmentResult result, String edgeId) {
        return result.traversal().evaluatedEdges().stream().filter(edge -> edge.edgeId().equals(edgeId)
                && edge.evaluatedSubject() == subjectOf(edgeId).subject()).toList();
    }

    private static Set<String> group1(AssessmentResult result) {
        return result.differential().group1().stream().map(candidate -> candidate.candidateNodeId())
                .collect(Collectors.toSet());
    }

    /** Causes that a satisfied result supports or lets the doctor consider. */
    private static Set<String> pointedTo(AssessmentResult result) {
        return java.util.stream.Stream.concat(result.differential().group1().stream(),
                result.differential().group2().stream().filter(candidate -> candidate.toConsider()))
                .map(candidate -> candidate.candidateNodeId()).collect(Collectors.toSet());
    }

    private static ObjectNode classification(String value) {
        return JSON.createObjectNode().put("classification", value);
    }

    private static ClinicalInput classified(String id, String concept, String value, SubjectAttribution subject) {
        return record(id, concept, InformationState.POSITIVE, classification(value), subject, null, null);
    }

    private static ClinicalInput lab(String id, String concept, String number, String unit, String low, String high) {
        return record(id, concept, InformationState.POSITIVE, ClinicalInput.decimalValue(new BigDecimal(number)), ONE,
                unit, range(low, high));
    }

    private static ClinicalInput classifiedLab(String id, String concept, String classification, String number,
            String unit, String low, String high) {
        ObjectNode value = classification(classification).put("reportedDetails", number)
                .put("reportedValue", new BigDecimal(number));
        return record(id, concept, InformationState.POSITIVE, value, ONE, unit, range(low, high));
    }

    private static ObjectNode range(String low, String high) {
        ObjectNode range = JSON.createObjectNode();
        if (low != null) range.put("low", new BigDecimal(low));
        if (high != null) range.put("high", new BigDecimal(high));
        return range;
    }

    private static ClinicalInput record(String id, String concept, InformationState state, JsonNode value,
            SubjectAttribution subject, String unit, JsonNode range) {
        return new ClinicalInput(id, concept, state, value, subject,
                finding(id, concept, state, subject).provenance(), unit, range);
    }
}
