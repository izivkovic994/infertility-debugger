package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentResult;
import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.application.CandidateCardBuilder;
import com.infertilitydebugger.backend.application.CandidateCardBuilder.CandidateCard;
import com.infertilitydebugger.backend.application.CandidateCardBuilder.PartnerCard;
import com.infertilitydebugger.backend.application.CauseCoverage;
import com.infertilitydebugger.backend.application.SourcePassageSelection;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidateSupportKind;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.traversal.TraversalResult;
import com.infertilitydebugger.backend.traversal.TraversedEdge;

import tools.jackson.databind.JsonNode;

/** Explainability Sections 3.6, 3.7 and 3.9, for the stored cases of TASK-041 and for small cases. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class CandidateCardTests {
    private static final String POI = "PREMATURE_OVARIAN_INSUFFICIENCY";
    private static final String FHA = "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA";

    /** Every stored card that names a connected cause. No other card names one. */
    private static final Map<String, List<String>> NAMED = Map.of(
            "interface-both-partners", List.of(FHA + " [E035]"),
            "interface-vignette-1", List.of("PCOS [E035]"),
            "interface-vignette-1-testosterone-unclassified", List.of("PCOS [E035]"),
            "prepared-vignette-1", List.of("PCOS [E035]"),
            "interface-vignette-2", List.of(FHA + " [E035, E036, E037]"),
            "prepared-vignette-2", List.of(FHA + " [E035, E036, E037]"));

    @Autowired
    private AssessmentService service;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private CauseCoverage coverage;
    @Autowired
    private SourcePassageSelection selection;

    @TestFactory
    Stream<DynamicTest> storedCases() {
        var cases = RegressionBaseline.APPROVED.get("cases");
        assertEquals(34, cases.size());
        return cases.propertyNames().stream().map(name -> DynamicTest.dynamicTest(name, () -> check(name)));
    }

    private void check(String name) {
        JsonNode stored = RegressionBaseline.stored(name);
        AssessmentResult assessment = assessRequest(stored.get("request").toString());
        AssessmentResult untouched = assessRequest(stored.get("request").toString());
        List<CandidateCard> cards = cards(assessment);
        assertEquals(untouched, assessment);

        // The cards are the stored Group 1 candidates in their order.
        List<JsonNode> group1 = stored.at("/response/candidates").valueStream()
                .filter(candidate -> candidate.get("category").asString().startsWith("GROUP_1")).toList();
        assertEquals(group1.stream().map(candidate -> candidate.at("/node/id").asString()).toList(),
                cards.stream().map(CandidateCard::candidateNodeId).toList());

        List<String> named = new ArrayList<>();
        for (int index = 0; index < cards.size(); index++) {
            // Each partner's records are exactly the records of the stored support.
            TreeSet<String> expected = new TreeSet<>();
            group1.get(index).get("support").forEach(support -> support.get("originalInputIds").forEach(input ->
                    expected.add(support.get("subject").asString() + " " + input.asString())));
            TreeSet<String> actual = new TreeSet<>();
            for (PartnerCard card : cards.get(index).partners()) {
                for (EdgeEvaluationResult result : card.basis()) {
                    for (ClinicalInput input : result.contributingInputs()) {
                        assertEquals(card.subject(), input.attribution().subject());
                        actual.add(card.subject() + " " + input.id());
                    }
                }
                assertTrue(!card.passages().isEmpty());
                for (var cause : card.connectedCauses()) {
                    assertEquals(POI, cause.cause().id());
                    assertEquals(Subject.PARTNER_ONE, card.subject());
                    named.add(cards.get(index).candidateNodeId() + " " + cause.edgeIds());
                }
            }
            assertEquals(expected, actual);
        }
        assertEquals(NAMED.getOrDefault(name, List.of()), named);
    }

    @Test
    void thePreparedPcosCardMatchesSection39() {
        AssessmentResult assessment = assessRequest(RegressionBaseline.stored("prepared-vignette-1").get("request").toString());
        PartnerCard card = card(assessment, "PCOS", Subject.PARTNER_ONE);
        assertEquals(List.of("E014 [v1-4]", "E015 [v1-8]", "E016 [v1-2]", "E017 [v1-7]"), basis(card));
        // One passage for all four, and the passage about hirsutism. Each relationship keeps its own evidence.
        assertEquals(List.of("E014/0", "E014/1"), passages(card));
        for (EdgeEvaluationResult result : card.basis()) {
            var edge = graph.edges().stream().filter(item -> item.id().equals(result.edgeId())).findFirst().orElseThrow();
            assertEquals(edge.evidence(), result.graphEdge().evidence());
        }
    }

    @Test
    void thePreparedFhaCardMatchesSection39() {
        PartnerCard card = card(assessRequest(RegressionBaseline.stored("prepared-vignette-2").get("request").toString()),
                FHA, Subject.PARTNER_ONE);
        assertEquals(List.of("E011", "E013"), card.basis().stream().map(EdgeEvaluationResult::edgeId).toList());
        // The passage that E011 and E013 share is shown once, and the second passage of E013 stays.
        assertEquals(List.of("E011/0", "E013/1"), passages(card));
        // The existing results hold the reason.
        card.connectedCauses().getFirst().relationships().forEach(result -> assertEquals(
                "No approved patient-state interpretation is defined for this unconditioned relationship.",
                result.explanation()));
    }

    @Test
    void supportThroughALogicalGroupIsKept() {
        AssessmentResult assessment = assess(ApiFixtures.age(30, ApiFixtures.ONE),
                input("t", "lab.testosterone_result", "RAISED"), input("u", "imaging.pcom_report", null));
        var support = assessment.differential().group1().getFirst().supportTraces();
        assertEquals(List.of(CandidateSupportKind.LOGICAL_GROUP_RESULT),
                support.stream().map(trace -> trace.kind()).toList());

        PartnerCard card = card(assessment, "PCOS", Subject.PARTNER_ONE);
        assertEquals(List.of("E015 [t]", "E017 [u]"), basis(card));
        assertEquals(List.of("E015/0"), passages(card));
        assertTrue(card.connectedCauses().isEmpty());
    }

    @Test
    void theApprovedSelectionDecidesWhichPassagesAreShown() {
        assertEquals(List.of("E055/0"), passages(card(assess(input("amh", "lab.amh_result", "LOW")),
                "DIMINISHED_OVARIAN_RESERVE", Subject.PARTNER_ONE)));
        assertEquals(List.of("E057/1"), passages(card(assess(input("ectopic", "history.ectopic_pregnancy", null)),
                "TUBAL_FACTOR_INFERTILITY", Subject.PARTNER_ONE)));
        // Different passages from the same place stay separate.
        assertEquals(List.of("E052/0", "E053/0"), passages(card(assess(input("pain", "symptom.dysmenorrhea", null),
                input("deep", "symptom.deep_dyspareunia", null)), "ENDOMETRIOSIS", Subject.PARTNER_ONE)));
    }

    @Test
    void onlyARecordThatSupportsTheCardConnectsACause() {
        // The menstrual record is connected to POI but does not support hyperprolactinemia.
        AssessmentResult assessment = assess(input("prolactin", "lab.prolactin_result", "RAISED"),
                input("cycle", "history.menstrual_pattern", "AMENORRHEA"), input("h", "symptom.hirsutism", null),
                ApiFixtures.age(30, ApiFixtures.ONE));
        assertTrue(card(assessment, "HYPERPROLACTINEMIA", Subject.PARTNER_ONE).connectedCauses().isEmpty());
        assertEquals(List.of(POI), card(assessment, "PCOS", Subject.PARTNER_ONE).connectedCauses().stream()
                .map(connected -> connected.cause().id()).toList());
    }

    /** Changes the reached POI relationship in ways that the real artifacts cannot produce. */
    @Test
    void onlyAnUnsupportedRelationshipOfTheSamePartnerConnectsACause() {
        AssessmentResult real = assess(input("cycle", "history.menstrual_pattern", "AMENORRHEA"),
                input("h", "symptom.hirsutism", null), ApiFixtures.age(30, ApiFixtures.ONE));
        assertEquals(1, card(real, "PCOS", Subject.PARTNER_ONE).connectedCauses().size());
        for (EvaluationOutcome outcome : EvaluationOutcome.values()) {
            for (Subject subject : List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO)) {
                boolean connected = outcome == EvaluationOutcome.UNSUPPORTED && subject == Subject.PARTNER_ONE;
                assertEquals(connected ? 1 : 0, card(withPoiResult(real, outcome, subject), "PCOS",
                        Subject.PARTNER_ONE).connectedCauses().size(), outcome + " " + subject);
            }
        }
    }

    private static AssessmentResult withPoiResult(AssessmentResult real, EvaluationOutcome outcome, Subject subject) {
        var traversal = real.traversal();
        List<TraversedEdge> edges = traversal.traversedEdges().stream().map(traversed -> {
            EdgeEvaluationResult result = traversed.result();
            return !result.graphEdge().target().equals(POI) ? traversed : new TraversedEdge(traversed.workItem(),
                    new EdgeEvaluationResult(result.edgeId(), subject, result.eligibilityDisposition(), outcome,
                            result.conditionOutcome(), result.contributingInputs(), result.excludedInputs(),
                            result.explanation(), result.graphEdge(), result.edgeDirection(),
                            result.processingStatus(), result.inputTraces(), result.derivedConceptResult(),
                            result.rangeComparisons()));
        }).toList();
        return new AssessmentResult(real.clinicalCase(), real.validation(), new TraversalResult(traversal.paths(),
                traversal.evaluatedEdges(), traversal.cycleBoundaries(), traversal.processingStatusByEdge(),
                traversal.workItems(), edges), real.groupResults(), real.differential(), real.unresolvedTargets(),
                real.investigations(), real.recordConflicts(), real.notFitting(), real.rangeComparisons());
    }

    @Test
    void partnersStaySeparate() {
        String hers = input("p1-prolactin", "lab.prolactin_result", "RAISED");
        String cycle = input("p1-cycle", "history.menstrual_pattern", "AMENORRHEA");
        String hirsutism = input("p1-hirsutism", "symptom.hirsutism", null);
        String age = ApiFixtures.age(30, ApiFixtures.ONE);
        String his = input("p2-prolactin", "lab.prolactin_result", "RAISED", ApiFixtures.TWO);
        String hisFsh = input("p2-fsh", "lab.fsh_result", "LOW", ApiFixtures.TWO);
        AssessmentResult both = assess(hers, cycle, hirsutism, age, his, hisFsh);

        assertEquals(List.of("E068 [p1-prolactin]"), basis(card(both, "HYPERPROLACTINEMIA", Subject.PARTNER_ONE)));
        PartnerCard hisCard = card(both, "HYPERPROLACTINEMIA", Subject.PARTNER_TWO);
        assertEquals(List.of("E068 [p2-prolactin]"), basis(hisCard));
        assertTrue(hisCard.connectedCauses().isEmpty());
        assertEquals(List.of(Subject.PARTNER_ONE), cards(both).stream()
                .filter(card -> card.candidateNodeId().equals("PCOS")).findFirst().orElseThrow()
                .partners().stream().map(PartnerCard::subject).toList());

        // Her cards are the same without his records, and his without hers.
        assertEquals(describe(both, Subject.PARTNER_ONE),
                describe(assess(hers, cycle, hirsutism, age), Subject.PARTNER_ONE));
        assertEquals(describe(both, Subject.PARTNER_TWO),
                describe(assess(his, hisFsh), Subject.PARTNER_TWO));
    }

    private List<String> describe(AssessmentResult assessment, Subject partner) {
        List<String> lines = new ArrayList<>();
        for (CandidateCard card : cards(assessment)) {
            card.partners().stream().filter(own -> own.subject() == partner).forEach(own -> lines.add(
                    card.candidateNodeId() + basis(own) + passages(own) + own.connectedCauses().stream()
                            .map(connected -> connected.cause().id() + connected.edgeIds()).toList()));
        }
        return lines;
    }

    private List<CandidateCard> cards(AssessmentResult assessment) {
        return new CandidateCardBuilder(graph, coverage, selection).build(assessment);
    }

    private PartnerCard card(AssessmentResult assessment, String candidate, Subject partner) {
        return cards(assessment).stream().filter(card -> card.candidateNodeId().equals(candidate))
                .flatMap(card -> card.partners().stream()).filter(card -> card.subject() == partner)
                .findFirst().orElseThrow();
    }

    private static List<String> basis(PartnerCard card) {
        return card.basis().stream().map(result -> result.edgeId() + " "
                + result.contributingInputs().stream().map(ClinicalInput::id).toList()).toList();
    }

    private static List<String> passages(PartnerCard card) {
        return card.passages().stream().map(passage -> passage.edgeId() + "/" + passage.evidenceIndex()).toList();
    }

    private AssessmentResult assess(String... inputs) {
        return assessRequest(ApiFixtures.caseOf(inputs));
    }

    private AssessmentResult assessRequest(String request) {
        return service.evaluate(ClinicalCaseMapper.toCase(
                new AssessmentRequestReader().read(request.getBytes(StandardCharsets.UTF_8))));
    }

    /** A positive record of the Female partner. */
    private static String input(String id, String concept, String classification) {
        return input(id, concept, classification, ApiFixtures.ONE);
    }

    private static String input(String id, String concept, String classification, String subject) {
        return classification == null ? ApiFixtures.input(id, concept, "POSITIVE", subject)
                : ApiFixtures.input(id, concept, "POSITIVE", subject,
                        "\"value\":{\"classification\":\"" + classification + "\"}");
    }
}
