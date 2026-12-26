package com.infertilitydebugger.backend.reasoning;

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
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.EdgeMemberReference;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GroupOperator;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.LogicalGroup;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.LogicalGroupMemberReference;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.MemberReference;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.AgeGroup;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.LogicalGroupEvaluationResult;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.CountRule;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.EdgePolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.GroupAgeRule;

import tools.jackson.databind.json.JsonMapper;

/** Counted groups for LG006 and for a synthetic group with other members, count, age and target. */
class CountedGroupTests {
    /** P present, O open, A absent, C cannot count. Written by hand from Graph Evaluation Semantics Section 7.2. */
    private static final Map<String, EvaluationOutcome> TWO_OF_THREE = Map.ofEntries(
            Map.entry("PPP", SATISFIED), Map.entry("PPO", SATISFIED), Map.entry("PPA", SATISFIED),
            Map.entry("PPC", SATISFIED), Map.entry("POO", INDETERMINATE), Map.entry("POA", INDETERMINATE),
            Map.entry("POC", INDETERMINATE), Map.entry("PAA", NOT_SATISFIED), Map.entry("PAC", NOT_EVALUABLE),
            Map.entry("PCC", NOT_EVALUABLE), Map.entry("OOO", INDETERMINATE), Map.entry("OOA", INDETERMINATE),
            Map.entry("OOC", INDETERMINATE), Map.entry("OAA", NOT_SATISFIED), Map.entry("OAC", NOT_EVALUABLE),
            Map.entry("OCC", NOT_EVALUABLE), Map.entry("AAA", NOT_SATISFIED), Map.entry("AAC", NOT_SATISFIED),
            Map.entry("ACC", NOT_EVALUABLE), Map.entry("CCC", NOT_EVALUABLE));
    private static final Map<String, EvaluationOutcome> BOTH = Map.of("PP", SATISFIED, "PO", INDETERMINATE,
            "PA", NOT_SATISFIED, "PC", NOT_EVALUABLE, "OO", INDETERMINATE, "OA", NOT_SATISFIED,
            "OC", NOT_EVALUABLE, "AA", NOT_SATISFIED, "AC", NOT_SATISFIED, "CC", NOT_EVALUABLE);

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final LogicalGroupEvaluator evaluator = new LogicalGroupEvaluator();
    private KnowledgeGraph graph;
    private RelationshipEligibilityPolicy policy;

    @BeforeEach
    void setUp() {
        graph = new GraphLoader(mapper).load(Path.of(
                "..", "fertility-knowledge-graph", "fertility-knowledge-graph.json"));
        policy = new RelationshipEligibilityPolicyLoader(mapper).load(
                Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.json"),
                Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.schema.json"), graph);
    }

    @Test
    void everyCombinationOfTheCriterionFollowsTheTableAtBothAges() {
        int combinations = 0;
        for (EvaluationOutcome androgen : EvaluationOutcome.values()) {
            for (EvaluationOutcome ovulation : EvaluationOutcome.values()) {
                for (EvaluationOutcome ovaries : EvaluationOutcome.values()) {
                    String all = letters(androgen, ovulation, ovaries);
                    var results = Map.of("E014", androgen, "E015", androgen, "E016", ovulation, "E017", ovaries);

                    var adult = evaluate(results, age("18"));
                    assertEquals(TWO_OF_THREE.get(all), adult.outcome(), all);
                    assertEquals(2, adult.criterion().requiredCount());
                    assertEquals(List.of(), adult.criterion().notCounted());
                    assertEquals(count(all, 'P'), adult.criterion().present().size());
                    assertEquals(count(all, 'O'), adult.criterion().open().size());
                    assertEquals(count(all, 'A'), adult.criterion().absent().size());
                    assertEquals(count(all, 'C'), adult.criterion().cannotCount().size());

                    var adolescent = evaluate(results, age("17"));
                    String counted = letters(androgen, ovulation);
                    assertEquals(BOTH.get(counted), adolescent.outcome(), counted);
                    assertEquals(List.of("E017"), adolescent.criterion().notCounted());
                    assertTrue(adolescent.countedEdgeResults().stream().noneMatch(edge -> edge.edgeId().equals("E017")));

                    // Without an age the criterion is never met, and a known failure needs both rules.
                    EvaluationOutcome unknown = evaluate(results).outcome();
                    assertEquals(TWO_OF_THREE.get(all) == BOTH.get(counted) && BOTH.get(counted) != SATISFIED
                            ? BOTH.get(counted) : INDETERMINATE, unknown, all);
                    combinations++;
                }
            }
        }
        assertEquals(125, combinations);
    }

    @Test
    void theAgeLimitIsExactAndNeverRounded() {
        for (String years : List.of("17", "17.9", "17.99999999999999999999", "0.5")) {
            assertEquals(AgeGroup.ADOLESCENT, ageGroup(age(years)), years);
        }
        for (String years : List.of("18", "18.0", "18.1", "24", "130")) {
            assertEquals(AgeGroup.ADULT, ageGroup(age(years)), years);
        }
    }

    @Test
    void anAgeThatIsNotUsableIsNamedAndNeverTreatedAsAdult() {
        var years = ClinicalInput.decimalValue(new BigDecimal("24"));
        List<List<ClinicalInput>> unusable = List.of(List.of(), List.of(age("0")), List.of(age("-24")),
                List.of(record("x", InformationState.UNKNOWN, null, null)),
                List.of(record("x", InformationState.UNKNOWN, years, "years")),
                List.of(record("x", InformationState.POSITIVE, null, "years")),
                List.of(record("x", InformationState.POSITIVE, mapper.getNodeFactory().stringNode("24"), "years")),
                List.of(record("x", InformationState.POSITIVE, mapper.readTree("[24, 26]"), "years")),
                List.of(record("x", InformationState.POSITIVE, years, "months")),
                List.of(age("24"), record("second", InformationState.POSITIVE, years, null)));
        var everything = Map.of("E014", SATISFIED, "E016", SATISFIED, "E017", SATISFIED);
        for (List<ClinicalInput> ages : unusable) {
            var result = evaluate(everything, ages.toArray(ClinicalInput[]::new));
            assertEquals(INDETERMINATE, result.outcome(), ages.toString());
            assertEquals(AgeGroup.NOT_ESTABLISHED, result.criterion().ageGroup());
            assertNull(result.criterion().requiredCount());
            assertEquals(List.of("LG001", "E016", "E017"), result.criterion().present());
            assertEquals(ages.stream().map(ClinicalInput::id).toList(), result.criterion().ageInputIds());
        }
        for (String unit : List.of("years", " years ", " ")) {
            assertEquals(SATISFIED, evaluate(everything, record("x", InformationState.POSITIVE, years, unit)).outcome());
        }
    }

    @Test
    void theNestedFeatureCountsOnceAndKeepsItsRelationships() {
        var result = evaluate(Map.of("E014", SATISFIED, "E015", SATISFIED), age("30"));
        assertEquals(INDETERMINATE, result.outcome());
        assertEquals(List.of("LG001"), result.criterion().present());
        assertEquals(List.of("E016", "E017"), result.criterion().open());
        assertEquals(List.of("E014", "E015"), result.memberEvaluations().getFirst().groupResult().countedEdgeResults()
                .stream().map(EdgeEvaluationResult::edgeId).toList());
    }

    @Test
    void theOrderOfTheMembersChangesOnlyTheOrderInWhichTheyAreNamed() {
        LogicalGroup group = group("LG006");
        LogicalGroup reversed = new LogicalGroup(group.id(), group.targetNode(), group.operator(),
                group.requiredCount(), group.members().reversed(), group.description(), group.evidence());
        var context = context(List.of(reversed, group("LG001")), Map.of(), age("30"));
        for (var ovaries : EvaluationOutcome.values()) {
            var results = results(Map.of("E014", SATISFIED, "E016", SATISFIED, "E017", ovaries));
            var changed = evaluator.evaluateWithProvenance(reversed, results, context);
            assertEquals(SATISFIED, changed.outcome());
            assertEquals(ovaries == SATISFIED ? List.of("E017", "E016", "LG001") : List.of("E016", "LG001"),
                    changed.criterion().present());
        }
    }

    /** Three of four, with a limit of 40.5, for another cause, and with a counted group inside. */
    @Test
    void anotherGroupIsEvaluatedByTheSameCode() {
        LogicalGroup inner = counted("INNER", 2, edge("E055"), edge("E056"));
        LogicalGroup outer = counted("OUTER", 3, edge("E052"), new LogicalGroupMemberReference("INNER"), edge("E053"),
                edge("E068"));
        var rule = new GroupAgeRule("OUTER", "person.age", "years", new BigDecimal("40.5"),
                new CountRule(List.of("E052", "INNER", "E053", "E068"), 3),
                new CountRule(List.of("E068", "INNER"), 1));
        String letters = "POAC";
        for (char a : letters.toCharArray()) for (char b : letters.toCharArray()) {
            for (char c : letters.toCharArray()) for (char d : letters.toCharArray()) {
                var results = results(Map.of("E052", outcome(a), "E055", outcome(b), "E056", outcome(b),
                        "E053", outcome(c), "E068", outcome(d)));
                String all = "" + a + b + c + d;
                assertEquals(expected(all, 3), evaluator.evaluateWithProvenance(outer, results,
                        context(List.of(inner, outer), Map.of(), Map.of(), List.of())).outcome(), all);
                var ages = Map.of("OUTER", rule);
                assertEquals(expected(all, 3), evaluator.evaluateWithProvenance(outer, results,
                        context(List.of(inner, outer), Map.of(), ages, List.of(age("40.5")))).outcome(), all);
                var younger = evaluator.evaluateWithProvenance(outer, results,
                        context(List.of(inner, outer), Map.of(), ages, List.of(age("40.4"))));
                assertEquals(expected("" + b + d, 1), younger.outcome(), all);
                assertEquals(List.of("E052", "E053"), younger.criterion().notCounted());
            }
        }
        assertNull(evaluator.evaluateWithProvenance(outer, Map.of(),
                context(List.of(inner, outer), Map.of(), Map.of(), List.of())).criterion().ageGroup());
    }

    /** A satisfied relationship inside a member group that is not met is not a present feature. */
    @Test
    void onlyPresentMembersAreNamedAsPresent() {
        LogicalGroup inner = counted("INNER", 2, edge("E055"), edge("E056"));
        LogicalGroup outer = counted("OUTER", 1, edge("E068"), new LogicalGroupMemberReference("INNER"));
        var context = context(List.of(inner, outer), Map.of(), Map.of(), List.of());
        for (EvaluationOutcome second : List.of(SATISFIED, NOT_SATISFIED, INDETERMINATE)) {
            var result = evaluator.evaluateWithProvenance(outer,
                    results(Map.of("E068", SATISFIED, "E055", SATISFIED, "E056", second)), context);
            assertEquals(second == SATISFIED ? List.of("E068", "E055", "E056") : List.of("E068"),
                    result.presentEdgeResults().stream().map(EdgeEvaluationResult::edgeId).toList());
        }
    }

    @Test
    void anImpossibleCountOrAnUnknownMemberGroupIsNeverSatisfied() {
        var results = results(Map.of("E052", SATISFIED, "E053", SATISFIED));
        var context = context(List.of(), Map.of(), Map.of(), List.of());
        for (Integer count : java.util.Arrays.asList(null, 0, -1, 3)) {
            assertEquals(UNSUPPORTED, evaluator.evaluateWithProvenance(
                    counted("X", count, edge("E052"), edge("E053")), results, context).outcome());
        }
        assertEquals(UNSUPPORTED, evaluator.evaluateWithProvenance(counted("X", 1), results, context).outcome());
        var unknown = evaluator.evaluateWithProvenance(counted("X", 2, edge("E052"),
                new LogicalGroupMemberReference("MISSING")), results, context);
        assertEquals(INDETERMINATE, unknown.outcome());
        assertEquals(List.of("MISSING"), unknown.criterion().open());
    }

    /** The marker names no cause: any relationship can carry it. */
    @Test
    void aMarkedRelationshipOnlyRaisesConsiderationForAnyCause() {
        var marked = new CandidateAggregator(graph, markedPolicy("E052"));
        EdgeEvaluationResult e52 = results(Map.of("E052", SATISFIED)).get("E052");
        EdgeEvaluationResult e53 = results(Map.of("E053", SATISFIED)).get("E053");

        assertEquals(1, new CandidateAggregator(graph, policy).aggregate(List.of(e52), List.of()).group1().size());
        var alone = marked.aggregate(List.of(e52), List.of());
        assertTrue(alone.group1().isEmpty());
        assertTrue(alone.group2().getFirst().toConsider());
        assertTrue(alone.group2().getFirst().supportTraces().isEmpty());
        assertEquals("E052", alone.group2().getFirst().considerationTraces().getFirst().edgeId());

        // Beside support it stays visible, but is not support.
        var beside = marked.aggregate(List.of(e52, e53), List.of()).group1().getFirst();
        assertEquals(List.of("E053"), beside.supportTraces().stream().map(trace -> trace.edgeId()).toList());
        assertEquals(List.of("E052"), beside.considerationTraces().stream().map(trace -> trace.edgeId()).toList());
        assertFalse(beside.toConsider());

        // Not satisfied, it counts like any other relationship.
        for (EvaluationOutcome outcome : List.of(INDETERMINATE, NOT_SATISFIED, NOT_EVALUABLE, UNSUPPORTED)) {
            var other = List.of(results(Map.of("E052", outcome)).get("E052"));
            assertEquals(new CandidateAggregator(graph, policy).aggregate(other, List.of()),
                    marked.aggregate(other, List.of()), outcome.name());
        }
    }

    /** Section 7.1 for a cause that also has a relationship outside its counted group. */
    @Test
    void theOutcomeOfACountedGroupPlacesAnyCauseTogetherWithItsOtherRelationships() {
        LogicalGroup group = new LogicalGroup("SYNTHETIC", "ENDOMETRIOSIS", GroupOperator.AT_LEAST, 1,
                List.of(edge("E052")), "synthetic", List.of());
        KnowledgeGraph changed = new KnowledgeGraph(graph.metadata(), graph.nodes(), graph.edges(), List.of(group));
        var aggregator = new CandidateAggregator(changed, policy);
        for (EvaluationOutcome inside : EvaluationOutcome.values()) {
            for (EvaluationOutcome outside : EvaluationOutcome.values()) {
                var results = results(Map.of("E052", inside, "E053", outside));
                var differential = aggregator.aggregate(List.copyOf(results.values()), List.of(
                        evaluator.evaluateWithProvenance(group, results, context(List.of(group), Map.of()))));
                // A single open member gives an open group, so an unsupported member is open here.
                EvaluationOutcome counted = inside == UNSUPPORTED ? INDETERMINATE : inside;
                var outcomes = List.of(counted, outside);
                String expected = outcomes.contains(SATISFIED) ? "GROUP_1" : outcomes.contains(INDETERMINATE)
                        ? "GROUP_2" : outcomes.contains(UNSUPPORTED) ? "STRUCTURAL_OR_UNSUPPORTED"
                        : outcomes.contains(NOT_SATISFIED) ? "NO_CURRENT_GRAPH_SUPPORTED_SUPPORT" : "NOT_EVALUABLE";
                assertEquals(expected, !differential.group1().isEmpty() ? "GROUP_1" : !differential.group2().isEmpty()
                        ? "GROUP_2" : differential.contextual().getFirst().contextCategory().name(), inside + " " + outside);
                // Open, but no feature is present: an open question, not a cause to consider.
                assertTrue(differential.group2().stream().noneMatch(candidate -> candidate.toConsider()));
            }
        }
    }

    private RelationshipEligibilityPolicy markedPolicy(String edgeId) {
        return new RelationshipEligibilityPolicy(graph.edges().stream().map(edge -> policy.forEdge(edge.id()))
                .map(edge -> !edge.edgeId().equals(edgeId) ? edge : new EdgePolicy(edge.edgeId(), edge.sourceNodeId(),
                        edge.targetNodeId(), edge.evaluationScope(), edge.disposition(), edge.eligiblePartners(),
                        edge.eligibleAttributionCombinations(), edge.coupleTargetStatus(),
                        RelationshipEligibilityPolicy.ContributionLimit.CONSIDERATION_ONLY)).toList(), List.of());
    }

    /** The rule of Section 7.2 as a sentence: can the open, and then the inapplicable members, still reach it? */
    private static EvaluationOutcome expected(String letters, int required) {
        if (count(letters, 'P') >= required) return SATISFIED;
        if (count(letters.replace('O', 'P'), 'P') >= required) return INDETERMINATE;
        return count(letters.replace('O', 'P').replace('C', 'P'), 'P') >= required ? NOT_EVALUABLE : NOT_SATISFIED;
    }

    private static int count(String letters, char letter) {
        return (int) letters.chars().filter(value -> value == letter).count();
    }

    private static EvaluationOutcome outcome(char letter) {
        return switch (letter) {
            case 'P' -> SATISFIED;
            case 'O' -> INDETERMINATE;
            case 'A' -> NOT_SATISFIED;
            default -> NOT_EVALUABLE;
        };
    }

    /** The members in the order P, O, A, C, as in the tables. */
    private static String letters(EvaluationOutcome... outcomes) {
        List<Integer> places = new ArrayList<>();
        for (EvaluationOutcome outcome : outcomes) places.add(switch (outcome) {
            case SATISFIED -> 0;
            case INDETERMINATE, UNSUPPORTED -> 1;
            case NOT_SATISFIED -> 2;
            case NOT_EVALUABLE -> 3;
        });
        return places.stream().sorted().map(place -> "POAC".substring(place, place + 1)).collect(Collectors.joining());
    }

    private AgeGroup ageGroup(ClinicalInput age) {
        return evaluate(Map.of("E014", SATISFIED), age).criterion().ageGroup();
    }

    private LogicalGroupEvaluationResult evaluate(Map<String, EvaluationOutcome> outcomes, ClinicalInput... ages) {
        return evaluator.evaluateWithProvenance(group("LG006"), results(outcomes),
                context(graph.logicalGroups(), Map.of(), ages));
    }

    private LogicalGroupEvaluator.Context context(List<LogicalGroup> groups,
            Map<String, EvaluationOutcome> unreached, ClinicalInput... ages) {
        return context(groups, unreached, Map.of("LG006", policy.ageRule("LG006").orElseThrow()), List.of(ages));
    }

    private static LogicalGroupEvaluator.Context context(List<LogicalGroup> groups,
            Map<String, EvaluationOutcome> unreached, Map<String, GroupAgeRule> rules, List<ClinicalInput> ages) {
        return new LogicalGroupEvaluator.Context(groups.stream().collect(Collectors.toMap(LogicalGroup::id,
                Function.identity())), unreached, rules, ages);
    }

    private LogicalGroup group(String id) {
        return graph.logicalGroups().stream().filter(group -> group.id().equals(id)).findFirst().orElseThrow();
    }

    private static LogicalGroup counted(String id, Integer count, MemberReference... members) {
        return new LogicalGroup(id, "HYPERPROLACTINEMIA", GroupOperator.AT_LEAST, count, List.of(members), "synthetic",
                List.of());
    }

    private static MemberReference edge(String id) {
        return new EdgeMemberReference(id);
    }

    private Map<String, EdgeEvaluationResult> results(Map<String, EvaluationOutcome> outcomes) {
        Map<String, EdgeEvaluationResult> results = new HashMap<>();
        outcomes.forEach((id, outcome) -> results.put(id, new EdgeEvaluationResult(id, Subject.PARTNER_ONE,
                EdgeEligibilityDisposition.ELIGIBLE_PERSON, outcome, outcome, List.of(age("30")), List.of(), "synthetic",
                graph.edges().stream().filter(edge -> edge.id().equals(id)).findFirst().orElseThrow(),
                EdgeEvaluationResult.EdgeDirection.SOURCE_TO_TARGET, EdgeEvaluationResult.ProcessingStatus.EVALUATED,
                List.of())));
        return results;
    }

    private static ClinicalInput age(String years) {
        return record("age", InformationState.POSITIVE, ClinicalInput.decimalValue(new BigDecimal(years)), null);
    }

    private static ClinicalInput record(String id, InformationState state, tools.jackson.databind.JsonNode value,
            String unit) {
        return new ClinicalInput(id, "person.age", state, value, SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.CLINICIAN_OBSERVED, "synthetic", id,
                        Instant.parse("2026-12-26T10:00:00Z"), null), unit, null);
    }
}
