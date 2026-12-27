package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.ONE;
import static com.infertilitydebugger.backend.api.ApiFixtures.TWO;
import static com.infertilitydebugger.backend.api.ApiFixtures.age;
import static com.infertilitydebugger.backend.api.ApiFixtures.bytes;
import static com.infertilitydebugger.backend.api.ApiFixtures.caseOf;
import static com.infertilitydebugger.backend.api.ApiFixtures.input;
import static com.infertilitydebugger.backend.api.ApiFixtures.menstrual;
import static com.infertilitydebugger.backend.api.ApiFixtures.notPerformed;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.CandidateExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.PartnerCriterion;
import com.infertilitydebugger.backend.application.AssessmentResult;
import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.application.CandidateCardBuilder.PartnerCard;
import com.infertilitydebugger.backend.application.ExplanationBuilder;
import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphNode;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidateCategory;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.AgeGroup;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/** TASK-062: what the doctor needs to understand a result. None of it is part of a result. */
@SpringBootTest
class FurtherInformationTests {
    private static final Path CASES = Path.of("..", "app-specification", "vignette-assessments", "cases");
    private static final String FHA = "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA";
    private static final String MENSTRUAL = "history.menstrual_pattern";

    /** Frontend specification Section 44.4: the entries of each vignette that would lack a classification without the added answers. */
    private static final Map<Integer, List<String>> MISSING = Map.of(
            1, List.of("history.menstrual_pattern [PCOS] [OVULATORY_DYSFUNCTION]",
                    "investigation.semen_analysis [MALE_FACTOR_INFERTILITY] []"),
            2, List.of("history.menstrual_pattern [PCOS, " + FHA + "] [OVULATORY_DYSFUNCTION]",
                    "lab.tsh_result [THYROID_DYSFUNCTION] []",
                    "investigation.semen_analysis [MALE_FACTOR_INFERTILITY] []"),
            3, List.of("history.menstrual_pattern [PCOS] [OVULATORY_DYSFUNCTION]",
                    "investigation.semen_analysis [MALE_FACTOR_INFERTILITY] []"),
            4, List.of("history.menstrual_pattern [PCOS] [OVULATORY_DYSFUNCTION]"),
            5, List.of("history.menstrual_pattern [PCOS] [OVULATORY_DYSFUNCTION]",
                    "investigation.semen_analysis [MALE_FACTOR_INFERTILITY] []"),
            6, List.of("history.menstrual_pattern [PCOS] [OVULATORY_DYSFUNCTION]",
                    "investigation.tubal_patency_assessment [TUBAL_FACTOR_INFERTILITY] []",
                    "imaging.uterine_structural_report [UTERINE_FACTOR_INFERTILITY] []",
                    "investigation.semen_analysis [MALE_FACTOR_INFERTILITY] []"),
            7, List.of("history.menstrual_pattern [PCOS] [OVULATORY_DYSFUNCTION]",
                    "investigation.tubal_patency_assessment [TUBAL_FACTOR_INFERTILITY] []"));

    @Autowired
    private AssessmentService service;
    @Autowired
    private ExplanationBuilder builder;
    @Autowired
    private KnowledgeGraph graph;

    // Missing classifications (MCR-001 to MCR-006)

    @TestFactory
    Stream<DynamicTest> everyVignetteWithoutItsAddedAnswersNamesItsUnclassifiedEntries() {
        return MISSING.keySet().stream().sorted().map(number -> DynamicTest.dynamicTest("vignette " + number, () ->
                assertEquals(MISSING.get(number), missing(explain(vignetteUnclassified(number))))));
    }

    @Test
    void anyChoiceRemovesTheEntryAlsoUnclear() {
        assertEquals(1, missing(explain(input("m", MENSTRUAL, "POSITIVE", ONE,
                "\"value\":{\"reportedDetails\":\"it varies\"}"))).size());
        assertEquals(1, missing(explain(input("m", MENSTRUAL, "POSITIVE", ONE,
                "\"value\":{\"classification\":null}"))).size());
        for (String choice : List.of("REGULAR", "IRREGULAR", "OLIGOMENORRHEA", "AMENORRHEA",
                "OTHER_OR_AMBIGUOUS")) {
            assertEquals(List.of(), missing(explain(menstrual("m", choice, ONE))), choice);
        }
        // Something other than a recorded positive entry has nothing to classify.
        for (String state : List.of("NEGATIVE", "UNKNOWN", "NOT_ASSESSED", "MISSING_NOT_RECORDED")) {
            assertEquals(List.of(), missing(explain(input("m", MENSTRUAL, state, ONE))), state);
        }
    }

    @Test
    void theChoicesAreCompleteAndTheEntryKeepsItsPartner() {
        var entry = explain(input("m", MENSTRUAL, "POSITIVE", ONE)).furtherInformation().missingClassifications()
                .getFirst();
        assertEquals("m", entry.inputId());
        assertEquals(Subject.PARTNER_ONE, entry.subject());
        assertEquals(List.of("OLIGOMENORRHEA", "AMENORRHEA", "REGULAR", "IRREGULAR", "OTHER_OR_AMBIGUOUS"),
                entry.recognizedValues());
        // Thyroid dysfunction is evaluated only for the Female partner, so nothing could change for the other one.
        assertEquals(List.of(), missing(explain(input("t", "lab.tsh_result", "POSITIVE", TWO, "\"value\":9"))));
    }

    @Test
    void aRangeComparisonThatDecidesTheConditionNeedsNoClassification() {
        String range = "\"unit\":\"mIU/L\",\"referenceRange\":";
        assertEquals(1, missing(explain(tsh("9"))).size());
        for (String value : List.of("0.1", "2", "9")) {
            assertEquals(List.of(), missing(explain(tsh(value, range + "{\"low\":0.4,\"high\":4.0}"))), value);
        }
        // Limits in another unit decide nothing.
        assertEquals(1, missing(explain(tsh("9", range + "{\"low\":0.4,\"high\":4.0,\"unit\":\"other\"}")))
                .size());
        // The numbers of an at-most limit do not separate low from normal, so the classification still matters.
        assertEquals(List.of("lab.tsh_result [THYROID_DYSFUNCTION] []"),
                missing(explain(tsh("2", range + "{\"high\":4.0}"))));
    }

    @Test
    void onlyACauseThatTheOtherRecordsStillAllowIsNamed() {
        String cycle = input("m", MENSTRUAL, "POSITIVE", ONE);
        String lowLh = lab("lh", "lab.lh_result", "LOW");
        assertEquals(List.of("history.menstrual_pattern [PCOS, " + FHA + "] [OVULATORY_DYSFUNCTION]"),
                missing(explain(cycle, lowLh)));
        // A normal LH already fails the condition, whatever the menstrual pattern is.
        assertEquals(List.of("history.menstrual_pattern [PCOS] [OVULATORY_DYSFUNCTION]"),
                missing(explain(cycle, lab("lh", "lab.lh_result", "NORMAL"))));
        assertEquals(List.of(), missing(explain(input("lh", "lab.lh_result", "POSITIVE", ONE, "\"value\":1"),
                menstrual("m", "REGULAR", ONE))));
    }

    @Test
    void anUnclassifiedRecordBesideAContradictionChangesNothing() {
        String open = input("m1", MENSTRUAL, "POSITIVE", ONE);
        assertEquals(1, missing(explain(open, menstrual("m2", "AMENORRHEA", ONE))).size());
        // Two classified records already contradict each other. A third choice cannot resolve that.
        assertEquals(List.of(), missing(explain(open, menstrual("m2", "AMENORRHEA", ONE),
                menstrual("m3", "REGULAR", ONE))));
        // Two unclassified records of the same finding are both named.
        assertEquals(2, missing(explain(open, input("m2", MENSTRUAL, "POSITIVE", ONE))).size());
    }

    @Test
    void anEntryThatCouldWithholdASuggestedTestNamesTheFindingOfThatTest() {
        String hirsutism = input("h", "symptom.hirsutism", "POSITIVE", ONE);
        String fsh = input("fsh", "lab.fsh_result", "POSITIVE", ONE, "\"value\":2");
        var information = missing(explain(age(30, ONE), hirsutism, fsh));
        assertEquals(List.of("lab.fsh_result [] [POLYCYSTIC_OVARIAN_MORPHOLOGY]"), information);
        assertEquals(List.of(), missing(explain(age(30, ONE), fsh)));
    }

    // Counted criterion

    @Test
    void theCriterionNamesPresentOpenAbsentAndNotCountedFeatures() {
        PartnerCriterion adult = criterion(explain(age(18, ONE), raisedTestosterone(),
                menstrual("m", "REGULAR", ONE), input("u", "imaging.pcom_report", "NEGATIVE", ONE)), "PCOS");
        assertEquals("LG006", adult.groupId());
        assertEquals(2, adult.criterion().requiredCount());
        assertEquals(List.of("LG001"), adult.criterion().present());
        // A regular pattern does not exclude ovulatory dysfunction. Only an explicit negative result is absent.
        assertEquals(List.of("E016"), adult.criterion().open());
        assertEquals(List.of("E017"), adult.criterion().absent());
        assertEquals(List.of(), adult.criterion().notCounted());
        assertEquals(AgeGroup.ADULT, adult.criterion().ageGroup());

        PartnerCriterion young = criterion(explain(age(17, ONE), pcom(), raisedTestosterone()), "PCOS");
        assertEquals(2, young.criterion().requiredCount());
        assertEquals(List.of("LG001"), young.criterion().present());
        assertEquals(List.of("E016"), young.criterion().open());
        assertEquals(List.of("E017"), young.criterion().notCounted());
        assertEquals(AgeGroup.ADOLESCENT, young.criterion().ageGroup());

        PartnerCriterion unknown = criterion(explain(ApiFixtures.caseExactly("c", pcom(), raisedTestosterone())),
                "PCOS");
        assertNull(unknown.criterion().requiredCount());
        assertEquals(AgeGroup.NOT_ESTABLISHED, unknown.criterion().ageGroup());

        assertEquals(List.of(), candidate(explain(lab("p", "lab.prolactin_result", "RAISED")),
                "HYPERPROLACTINEMIA").criteria());
    }

    @Test
    void aFindingThatDoesNotCountIsNeverABasisOfTheCard() {
        String[] supported = { pcom(), raisedTestosterone(), menstrual("m", "AMENORRHEA", ONE) };
        AssessmentExplanation young = explain(with(age(17, ONE), supported));
        assertEquals(CandidateCategory.GROUP_1_GRAPH_SUPPORTED_PROVISIONAL, category(young, "PCOS"));
        assertEquals(List.of("E015", "E016"), basis(young, "PCOS"));
        assertEquals(List.of("E015", "E016", "E017"), basis(explain(with(age(18, ONE), supported)), "PCOS"));
        assertEquals(List.of("E017"), criterion(young, "PCOS").criterion().notCounted());
    }

    // Causes to consider and results that do not fit

    @Test
    void aCauseToConsiderNamesItsFeatureButIsNotSupported() {
        AssessmentExplanation explanation = explain(age(30, ONE), raisedTestosterone());
        CandidateExplanation pcos = candidate(explanation, "PCOS");
        assertTrue(pcos.presentation().toConsider());
        assertEquals(CandidateCategory.GROUP_2_CANDIDATES_REQUIRING_CLARIFICATION, pcos.presentation().category());
        assertEquals(List.of(), pcos.presentation().supportTraces());
        assertEquals(List.of("E015"), basis(explanation, "PCOS"));
        assertEquals(List.of("E016", "E017"), pcos.criteria().getFirst().criterion().open());
    }

    @Test
    void thyroidDysfunctionCanOnlyBeConsidered() {
        AssessmentExplanation explanation = explain(lab("t", "lab.tsh_result", "RAISED"));
        CandidateExplanation thyroid = candidate(explanation, "THYROID_DYSFUNCTION");
        assertTrue(thyroid.presentation().toConsider());
        assertEquals(List.of(), thyroid.presentation().supportTraces());
        assertEquals(1, thyroid.presentation().considerationTraces().size());
        assertEquals(List.of("E064"), basis(explanation, "THYROID_DYSFUNCTION"));

        var female = explanation.causeCoverage().supportable().getFirst();
        assertEquals(List.of("THYROID_DYSFUNCTION"), ids(female.considerOnly()));
        assertFalse(ids(female.causes()).contains("THYROID_DYSFUNCTION"));
        assertFalse(ids(explanation.causeCoverage().notEvaluated()).contains("THYROID_DYSFUNCTION"));
    }

    @Test
    void aResultThatDoesNotFitIsNamedBesideTheCause() {
        CandidateExplanation tubal = candidate(explain(input("e", "history.ectopic_pregnancy", "POSITIVE", ONE),
                report("open", "investigation.tubal_patency_assessment", "OPEN", ONE)),
                "TUBAL_FACTOR_INFERTILITY");
        assertEquals(CandidateCategory.GROUP_1_GRAPH_SUPPORTED_PROVISIONAL, tubal.presentation().category());
        assertEquals(List.of("E065 [open]"), tubal.notFitting().stream()
                .map(result -> result.edgeId() + " " + result.inputIds()).toList());
        assertEquals(List.of(), candidate(explain(input("e", "history.ectopic_pregnancy", "POSITIVE", ONE)),
                "TUBAL_FACTOR_INFERTILITY").notFitting());
    }

    // Parts of the basic work-up without a record

    @Test
    void theWorkupListsOnlyPartsWithoutARecord() {
        assertEquals(List.of("OVULATION_ASSESSMENT PARTNER_ONE", "TUBAL_PATENCY_ASSESSMENT PARTNER_ONE",
                "PELVIC_ULTRASOUND PARTNER_ONE", "SEMEN_ANALYSIS PARTNER_TWO"), workup(explain(age(30, ONE))));
        // A related result counts. The entry of the other partner does not.
        assertEquals(List.of("TUBAL_PATENCY_ASSESSMENT PARTNER_ONE", "SEMEN_ANALYSIS PARTNER_TWO"),
                workup(explain(input("p", "lab.progesterone_result", "POSITIVE", ONE, "\"value\":\"confirmed\""),
                        report("u", "imaging.uterine_structural_report", "DOES_NOT_AFFECT_CAVITY", ONE),
                        notPerformed("s", "investigation.semen_analysis", ONE))));
        // "Not performed" and "unknown" are records too. The overview calls no test due.
        assertEquals(List.of("OVULATION_ASSESSMENT PARTNER_ONE", "PELVIC_ULTRASOUND PARTNER_ONE"),
                workup(explain(notPerformed("s", "investigation.semen_analysis", TWO),
                        input("t", "investigation.tubal_patency_assessment", "UNKNOWN", ONE))));
        assertEquals(List.of(), workup(explain(vignetteUnclassified(6))));
    }

    // Notes about differing guidelines

    @Test
    void noteG1NeedsRegularCyclesWithoutAnOvulationRecord() {
        assertNote("G1", true, menstrual("m", "REGULAR", ONE));
        assertNote("G1", false, menstrual("m", "IRREGULAR", ONE));
        assertNote("G1", false, menstrual("m", "REGULAR", TWO));
        assertNote("G1", false, menstrual("m", "REGULAR", ONE), menstrual("m2", "AMENORRHEA", ONE));
        assertNote("G1", false, menstrual("m", "REGULAR", ONE),
                input("p", "lab.progesterone_result", "POSITIVE", ONE, "\"value\":\"confirmed\""));
        assertNote("G1", false, menstrual("m", "REGULAR", ONE),
                notPerformed("o", "investigation.ovulation_assessment", ONE));
    }

    @Test
    void noteG2NeedsAbsentOrInfrequentPeriodsWithoutAnAndrogenRecord() {
        assertNote("G2", true, menstrual("m", "AMENORRHEA", ONE));
        assertNote("G2", true, menstrual("m", "OLIGOMENORRHEA", ONE));
        assertNote("G2", false, menstrual("m", "IRREGULAR", ONE));
        for (String record : List.of(raisedTestosterone(), input("h", "symptom.hirsutism", "NEGATIVE", ONE),
                notPerformed("o", "investigation.hydroxyprogesterone_measurement", ONE))) {
            assertNote("G2", false, menstrual("m", "AMENORRHEA", ONE), record);
        }
    }

    @Test
    void noteG3NeedsASuggestedOvulationAssessmentForIrregularPeriods() {
        assertNote("G3", true, menstrual("m", "IRREGULAR", ONE));
        assertNote("G3", false, menstrual("m", "OTHER_OR_AMBIGUOUS", ONE));
        assertNote("G3", false, menstrual("m", "REGULAR", ONE));
        assertNote("G3", false, menstrual("m", "IRREGULAR", ONE), input("o",
                "investigation.ovulation_assessment", "NOT_ASSESSED", ONE, ApiFixtures.lifecycle("APPLICABLE",
                        "PERFORMED", "NO_RESULT_RECORD")));
    }

    @Test
    void noteG4NeedsAThyroidSuggestionBecauseOfOvulatoryDysfunction() {
        assertNote("G4", true, menstrual("m", "OLIGOMENORRHEA", ONE));
        // Suggested because of hyperprolactinemia instead.
        AssessmentExplanation prolactin = explain(lab("p", "lab.prolactin_result", "RAISED"));
        assertTrue(prolactin.investigations().stream().anyMatch(investigation ->
                investigation.investigationId().equals("THYROID_FUNCTION_ASSESSMENT")));
        assertNote("G4", false, lab("p", "lab.prolactin_result", "RAISED"));
        assertNote("G4", false, menstrual("m", "OLIGOMENORRHEA", ONE), lab("t", "lab.tsh_result", "NORMAL"));
    }

    // Nothing here is part of a result

    @Test
    void theExplanationChangesNoResult() {
        for (int number = 1; number <= 7; number++) {
            ClinicalCase clinicalCase = clinicalCase(vignetteUnclassified(number));
            AssessmentResult result = service.evaluate(clinicalCase);
            AssessmentExplanation explanation = builder.build(result);
            assertEquals(service.evaluate(clinicalCase), result);
            assertEquals(clinicalCase(vignetteUnclassified(number)), clinicalCase);
            assertEquals(Stream.of(result.differential().group1(), result.differential().group2(),
                    result.differential().contextual()).flatMap(List::stream).toList(),
                    explanation.candidates().stream().map(CandidateExplanation::presentation).toList());
        }
    }

    @Test
    void everyPassageBelongsToARelationshipOfItsOwnCard() {
        List<String[]> cases = List.of(new String[] { lab("t", "lab.tsh_result", "LOW") },
                new String[] { report("s", "investigation.semen_analysis", "OUTSIDE_WHO_REFERENCE", TWO) },
                new String[] { report("t", "investigation.tubal_patency_assessment", "BOTH_SIDES_BLOCKED", ONE) },
                new String[] { report("u", "imaging.uterine_structural_report", "AFFECTS_CAVITY", ONE) },
                new String[] { lab("p", "lab.prolactin_result", "RAISED") },
                new String[] { age(30, ONE), raisedTestosterone(), pcom() });
        List<String> cited = List.of("E064", "E066", "E065", "E067", "E068", "E015");
        for (int index = 0; index < cases.size(); index++) {
            PartnerCard card = explain(cases.get(index)).candidates().stream()
                    .flatMap(candidate -> candidate.cards().stream()).findFirst().orElseThrow();
            assertEquals(cited.get(index), card.passages().getFirst().edgeId());
            for (var passage : card.passages()) {
                var edge = graph.edges().stream().filter(item -> item.id().equals(passage.edgeId())).findFirst()
                        .orElseThrow();
                assertTrue(card.basis().stream().anyMatch(result -> result.edgeId().equals(edge.id())));
                assertNotNull(edge.evidence().get(passage.evidenceIndex()));
            }
        }
    }

    private void assertNote(String id, boolean shown, String... inputs) {
        assertEquals(shown ? List.of(Subject.PARTNER_ONE) : List.of(), explain(inputs).furtherInformation()
                .guidelineNotes().stream().filter(note -> note.id().equals(id)).map(note -> note.subject()).toList());
    }

    private static List<String> missing(AssessmentExplanation explanation) {
        return explanation.furtherInformation().missingClassifications().stream().map(entry -> explanation.inputs()
                .stream().filter(trace -> trace.input().id().equals(entry.inputId())).findFirst().orElseThrow()
                .input().concept() + " " + ids(entry.causes()) + " " + ids(entry.findings())).toList();
    }

    private static List<String> workup(AssessmentExplanation explanation) {
        return explanation.furtherInformation().workupWithoutRecord().stream()
                .map(part -> part.investigationId() + " " + part.subject()).toList();
    }

    private static List<String> ids(List<GraphNode> nodes) {
        return nodes.stream().map(GraphNode::id).toList();
    }

    private static CandidateExplanation candidate(AssessmentExplanation explanation, String id) {
        return explanation.candidates().stream().filter(candidate ->
                candidate.presentation().candidateNodeId().equals(id)).findFirst().orElseThrow();
    }

    private static CandidateCategory category(AssessmentExplanation explanation, String id) {
        return candidate(explanation, id).presentation().category();
    }

    private static PartnerCriterion criterion(AssessmentExplanation explanation, String id) {
        return candidate(explanation, id).criteria().getFirst();
    }

    private static List<String> basis(AssessmentExplanation explanation, String id) {
        return candidate(explanation, id).cards().getFirst().basis().stream().map(EdgeEvaluationResult::edgeId)
                .toList();
    }

    private static String[] with(String first, String... others) {
        return Stream.concat(Stream.of(first), Stream.of(others)).toArray(String[]::new);
    }

    private static String pcom() {
        return input("u", "imaging.pcom_report", "POSITIVE", ONE);
    }

    private static String raisedTestosterone() {
        return lab("a", "lab.testosterone_result", "RAISED");
    }

    private static String lab(String id, String concept, String classification) {
        return report(id, concept, classification, ONE);
    }

    private static String report(String id, String concept, String classification, String subject) {
        return input(id, concept, "POSITIVE", subject, "\"value\":{\"classification\":\"" + classification + "\"}");
    }

    private static String tsh(String value, String... extra) {
        return ApiFixtures.lab("t", value, extra);
    }

    /** The prepared case without the classification that a doctor chooses. */
    private static String vignetteUnclassified(int number) {
        try {
            JsonNode prepared = ApiJson.MAPPER.readTree(Files.readString(CASES.resolve("vignette-" + number + ".json")));
            Set<String> added = Set.of(MENSTRUAL, "lab.tsh_result", "investigation.semen_analysis",
                    "investigation.tubal_patency_assessment", "imaging.uterine_structural_report");
            for (String partner : List.of("partnerOne", "partnerTwo")) {
                prepared.at("/" + partner + "/inputs").valueStream()
                        .filter(record -> added.contains(record.get("concept").asString()) && record.has("value"))
                        .forEach(record -> ((ObjectNode) record.get("value")).remove("classification"));
            }
            return prepared.toString();
        } catch (IOException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private AssessmentExplanation explain(String... inputs) {
        return service.assess(clinicalCase(inputs.length == 1 && inputs[0].contains("\"partnerOne\"")
                ? inputs[0] : caseOf(inputs)));
    }

    private static ClinicalCase clinicalCase(String request) {
        return ClinicalCaseMapper.toCase(new AssessmentRequestReader().read(bytes(request)));
    }
}
