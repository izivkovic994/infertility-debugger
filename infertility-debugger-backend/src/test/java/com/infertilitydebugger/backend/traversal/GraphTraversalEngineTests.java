package com.infertilitydebugger.backend.traversal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.CoupleContext;
import com.infertilitydebugger.backend.casemodel.EvaluationContext;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.Partner;
import com.infertilitydebugger.backend.casemodel.PartnerSlot;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.MappingCatalogLoader;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistryLoader;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicyLoader;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;

import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.json.JsonMapper;

class GraphTraversalEngineTests {
    private final JsonMapper mapper = JsonMapper.builder().build();
    private KnowledgeGraph graph;
    private TraversalPropagationPolicy policy;
    private GraphTraversalEngine engine;

    @BeforeEach
    void setUp() {
        graph = new GraphLoader(mapper).load(Path.of(
                "..", "fertility-knowledge-graph", "fertility-knowledge-graph.json"));
        var catalog = new MappingCatalogLoader(mapper).load(
                new ClassPathResource("mappings/clinical-input-to-graph-v2.json"),
                new ClassPathResource("mappings/clinical-input-to-graph-v2.schema.json"), graph);
        MappingRegistry mapping = new MappingRegistry(catalog);
        var vocabulary = new VocabularyRegistryLoader(mapper).load(
                new ClassPathResource("clinical-inputs/clinical-input-value-vocabularies-v1.json"),
                new ClassPathResource("clinical-inputs/clinical-input-value-vocabularies-v1.schema.json"));
        RelationshipEligibilityPolicy eligibility = new RelationshipEligibilityPolicyLoader(mapper).load(
                Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.json"),
                Path.of("..", "app-specification", "task-011-v1-relationship-eligibility-policy.schema.json"),
                graph);
        policy = new TraversalPropagationPolicyLoader(mapper).load(
                new ClassPathResource("traversal/traversal-propagation-policy-v1.json"),
                new ClassPathResource("traversal/traversal-propagation-policy-v1.schema.json"),
                graph, eligibility);
        RelationshipEvaluator relationship = new RelationshipEvaluator(
                graph, eligibility, mapping, new ConditionEvaluator(mapping, vocabulary));
        engine = new GraphTraversalEngine(graph, mapping, policy, relationship);
    }

    @Test
    void qualifyingE001MakesE016AvailableForSamePartnerOnly() {
        ClinicalCase partnerOne = caseWith(menstrual("m1", "OLIGOMENORRHEA",
                SubjectAttribution.partnerOne()));
        TraversalResult result = engine.traverse(partnerOne);

        assertTrue(result.evaluatedEdges().stream()
                .anyMatch(edge -> edge.edgeId().equals("E001")
                        && edge.outcome() == EvaluationOutcome.SATISFIED));
        assertTrue(result.evaluatedEdges().stream()
                .anyMatch(edge -> edge.edgeId().equals("E016")
                        && edge.evaluatedSubject() == SubjectAttribution.Subject.PARTNER_ONE));
        assertSame(EdgeEvaluationResult.ProcessingStatus.EVALUATED,
                result.evaluatedEdges().stream()
                        .filter(edge -> edge.edgeId().equals("E016"))
                        .findFirst().orElseThrow().processingStatus());
        assertTrue(result.workItems().stream()
                .anyMatch(item -> item.currentNodeId().equals("OVULATORY_DYSFUNCTION")
                        && item.subject() == SubjectAttribution.Subject.PARTNER_ONE
                        && item.availability() == TraversalAvailability.AUTHORIZED_DERIVED_INTERMEDIATE));
        assertFalse(result.workItems().stream()
                .anyMatch(item -> item.subject() == SubjectAttribution.Subject.PARTNER_TWO));
        var e001 = result.evaluatedEdges().stream()
                .filter(edge -> edge.edgeId().equals("E001")).findFirst().orElseThrow();
        var e016 = result.evaluatedEdges().stream()
                .filter(edge -> edge.edgeId().equals("E016")).findFirst().orElseThrow();
        assertNotNull(e001.derivedConceptResult());
        assertEquals("OVULATORY_DYSFUNCTION", e001.derivedConceptResult().targetConcept());
        assertEquals(EvaluationOutcome.SATISFIED, e001.outcome());
        assertSame(SubjectAttribution.Subject.PARTNER_ONE, e016.evaluatedSubject());
        assertEquals("PCOS", e016.graphEdge().target());
        assertNull(e016.graphEdge().targetDerivation());
        assertNull(e016.derivedConceptResult());
        assertSame(EvaluationOutcome.SATISFIED, e016.outcome());
        assertEquals(EdgeEvaluationResult.ProcessingStatus.EVALUATED,
                e016.processingStatus());
        assertFalse(result.workItems().stream()
                .anyMatch(item -> item.currentNodeId().equals("PCOS")));
        assertFalse(result.evaluatedEdges().stream()
                .anyMatch(edge -> edge.edgeId().equals("PCOS")
                        || edge.graphEdge() != null && edge.graphEdge().target().equals("PCOS")
                        && edge.derivedConceptResult() != null));
        assertTrue(policy.rules().stream()
                .noneMatch(rule -> rule.upstreamEdgeId().equals("E016")));
    }

    @Test
    void nonqualifyingAndUnknownE001DoNotPropagate() {
        for (Object classification : java.util.Arrays.asList("REGULAR", "NEW_UNKNOWN_VALUE", null)) {
            TraversalResult result = engine.traverse(caseWith(menstrual("m",
                    classification, SubjectAttribution.partnerOne())));
            assertFalse(result.evaluatedEdges().stream()
                    .anyMatch(edge -> edge.edgeId().equals("E016")));
        }
    }

    @Test
    void aFindingThatDoesNotApplyToThePartnerDerivesNothingForAnyone() {
        TraversalResult result = engine.traverse(caseWith(menstrual("m2", "AMENORRHEA",
                SubjectAttribution.partnerTwo())));
        assertFalse(result.evaluatedEdges().isEmpty());
        assertTrue(result.evaluatedEdges().stream()
                .allMatch(edge -> edge.evaluatedSubject() == SubjectAttribution.Subject.PARTNER_TWO
                        && edge.outcome() == EvaluationOutcome.NOT_EVALUABLE
                        && edge.derivedConceptResult() == null));
        assertFalse(result.workItems().stream()
                .anyMatch(item -> item.currentNodeId().equals("OVULATORY_DYSFUNCTION")));
        assertFalse(result.workItems().stream()
                .anyMatch(item -> item.subject() == SubjectAttribution.Subject.PARTNER_ONE));
    }

    @Test
    void processingStatusStaysSeparatePerPartnerAndUnreachedEdgesAreIdentified() {
        TraversalResult result = engine.traverse(caseWith(
                menstrual("m1", "NEW_UNKNOWN_VALUE", SubjectAttribution.partnerOne()),
                menstrual("m2", "AMENORRHEA", SubjectAttribution.partnerTwo())));

        assertEquals(List.of(EdgeEvaluationResult.ProcessingStatus.RELEVANT_BUT_UNRESOLVED),
                statuses(result, "E001", SubjectAttribution.Subject.PARTNER_ONE));
        assertEquals(List.of(EdgeEvaluationResult.ProcessingStatus.EVALUATED),
                statuses(result, "E001", SubjectAttribution.Subject.PARTNER_TWO));
        assertEquals(graph.edges().size(), result.processingStatusByEdge().size());
        assertEquals(EdgeEvaluationResult.ProcessingStatus.NOT_REACHED_OR_NOT_RELEVANT,
                result.processingStatusByEdge().get("E052"));
    }

    private static List<EdgeEvaluationResult.ProcessingStatus> statuses(TraversalResult result,
            String edgeId, SubjectAttribution.Subject subject) {
        return result.evaluatedEdges().stream()
                .filter(edge -> edge.edgeId().equals(edgeId) && edge.evaluatedSubject() == subject)
                .map(EdgeEvaluationResult::processingStatus).toList();
    }

    @Test
    void conflictingPresenceRecordsOfOnePartnerAreEvaluatedTogetherAsIndeterminate() {
        ClinicalInput positive = dysmenorrhea("d1", InformationState.POSITIVE, SubjectAttribution.partnerOne());
        ClinicalInput negative = dysmenorrhea("d2", InformationState.NEGATIVE, SubjectAttribution.partnerOne());
        TraversalResult result = engine.traverse(caseWith(positive, negative));

        List<EdgeEvaluationResult> e052 = results(result, "E052");
        assertEquals(1, e052.size());
        assertEquals(EvaluationOutcome.INDETERMINATE, e052.getFirst().outcome());
        assertEquals(List.of(positive, negative), e052.getFirst().contributingInputs());
        assertEquals(1, result.workItems().size());
        assertEquals(Set.of("d1", "d2"), result.workItems().getFirst().originalInputIds());
        assertEquals(List.of("d1", "d2"), result.workItems().getFirst().originalInputs().stream()
                .map(input -> input.provenance().sourceReference()).toList());
    }

    @Test
    void conflictingClassificationsDoNotMakeOvulatoryDysfunctionAvailable() {
        TraversalResult result = engine.traverse(caseWith(
                menstrual("m1", "OLIGOMENORRHEA", SubjectAttribution.partnerOne()),
                menstrual("m2", "REGULAR", SubjectAttribution.partnerOne())));

        assertEquals(List.of(EvaluationOutcome.INDETERMINATE),
                results(result, "E001").stream().map(EdgeEvaluationResult::outcome).toList());
        assertTrue(results(result, "E016").isEmpty());
        assertTrue(result.workItems().stream().noneMatch(item ->
                item.availability() == TraversalAvailability.AUTHORIZED_DERIVED_INTERMEDIATE));
    }

    @Test
    void agreeingRepeatedRecordsProduceOneResultThatRetainsBothRecords() {
        TraversalResult result = engine.traverse(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, SubjectAttribution.partnerOne()),
                dysmenorrhea("d2", InformationState.POSITIVE, SubjectAttribution.partnerOne())));

        List<EdgeEvaluationResult> e052 = results(result, "E052");
        assertEquals(1, e052.size());
        assertEquals(EvaluationOutcome.SATISFIED, e052.getFirst().outcome());
        assertEquals(List.of("d1", "d2"), e052.getFirst().contributingInputs().stream()
                .map(ClinicalInput::id).toList());
    }

    @Test
    void opposingFindingsOfDifferentPartnersAreNeverCombined() {
        TraversalResult result = engine.traverse(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, SubjectAttribution.partnerOne()),
                dysmenorrhea("d2", InformationState.NEGATIVE, SubjectAttribution.partnerTwo())));

        List<EdgeEvaluationResult> e052 = results(result, "E052");
        assertEquals(List.of(EvaluationOutcome.SATISFIED, EvaluationOutcome.NOT_EVALUABLE),
                e052.stream().map(EdgeEvaluationResult::outcome).toList());
        assertEquals(List.of(List.of("d1"), List.of("d2")), e052.stream()
                .map(edge -> edge.inputTraces().stream().map(trace -> trace.input().id()).toList()).toList());
    }

    private static List<EdgeEvaluationResult> results(TraversalResult result, String edgeId) {
        return result.evaluatedEdges().stream().filter(edge -> edge.edgeId().equals(edgeId)).toList();
    }

    private ClinicalInput dysmenorrhea(String id, InformationState state, SubjectAttribution attribution) {
        return new ClinicalInput(id, "symptom.dysmenorrhea", state, null, attribution, provenance(id));
    }

    @Test
    void unmappedAndOutOfContractInputsNeverSeedTraversal() {
        ClinicalCase unmapped = caseWith(
                new ClinicalInput("a", "symptom.acne", InformationState.POSITIVE, mapper.createObjectNode(),
                        SubjectAttribution.partnerOne(), provenance("a")),
                new ClinicalInput("b", "not.in.approved.catalog", InformationState.POSITIVE,
                        mapper.createObjectNode(), SubjectAttribution.partnerOne(), provenance("b")));
        TraversalResult result = engine.traverse(unmapped);
        assertTrue(result.workItems().isEmpty());
        assertTrue(result.evaluatedEdges().isEmpty());
    }

    @Test
    void actualCycleEdgesRemainAvailableToCycleControlWithoutGlobalVisitedState() {
        assertTrue(graph.edges().stream().anyMatch(edge -> edge.id().equals("E006")));
        assertTrue(graph.edges().stream().anyMatch(edge -> edge.id().equals("E007")));
        assertTrue(graph.edges().stream().anyMatch(edge -> edge.id().equals("E011")));
        assertTrue(graph.edges().stream().anyMatch(edge -> edge.id().equals("E008")));
        assertTrue(graph.edges().stream().anyMatch(edge -> edge.id().equals("E012")));
        TraversalResult result = engine.traverse(caseWith(
                new ClinicalInput("lh", "lab.lh_result", InformationState.POSITIVE,
                        mapper.createObjectNode(), SubjectAttribution.partnerOne(), provenance("lh"))));
        assertTrue(result.workItems().size() < 100);
    }

    @Test
    void completeActualCycle1RecordsBoundaryAndDoesNotEnqueueRepeatedFHA() {
        KnowledgeGraph.GraphEdge e006 = findEdge("E006");
        KnowledgeGraph.GraphEdge e007 = findEdge("E007");
        KnowledgeGraph.GraphEdge e011 = findEdge("E011");

        assertEquals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", e006.source());
        assertEquals("GNRH", e006.target());
        assertEquals("GNRH", e007.source());
        assertEquals("LH", e007.target());
        assertEquals("LH", e011.source());
        assertEquals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", e011.target());

        TraversalWorkItem first = structuralSeed("fixture-lh",
                "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "E006",
                List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA"), List.of());
        TraversalWorkItem second = structuralSeed("fixture-lh",
                "GNRH", "E007",
                List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "GNRH"), List.of("E006"));
        TraversalWorkItem third = structuralSeed("fixture-lh",
                "LH", "E011",
                List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "GNRH", "LH"),
                List.of("E006", "E007"));

        TraversalResult result = engine.traverse(caseWith(), List.of(first, second, third));

        assertTrue(result.cycleBoundaries().stream()
                .anyMatch(boundary -> boundary.edgeId().equals("E011")
                        && boundary.repeatedNodeId().equals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA")
                        && boundary.edgePath().equals(List.of("E006", "E007"))));
        assertFalse(result.workItems().stream()
                .anyMatch(item -> item.currentNodeId().equals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA")
                        && item.edgePath().equals(List.of("E006", "E007", "E011"))));
        assertTrue(result.cycleBoundaries().stream()
                .noneMatch(boundary -> boundary.edgeId().equals("E034")));
        assertTrue(result.workItems().size() < 10);
    }

    @Test
    void completeActualCycle2RecordsBoundaryAndDoesNotEnqueueRepeatedFHA() {
        KnowledgeGraph.GraphEdge e006 = findEdge("E006");
        KnowledgeGraph.GraphEdge e008 = findEdge("E008");
        KnowledgeGraph.GraphEdge e012 = findEdge("E012");

        assertEquals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", e006.source());
        assertEquals("GNRH", e006.target());
        assertEquals("GNRH", e008.source());
        assertEquals("FSH", e008.target());
        assertEquals("FSH", e012.source());
        assertEquals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", e012.target());

        TraversalWorkItem first = structuralSeed("fixture-fsh",
                "FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "E006",
                List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA"), List.of());
        TraversalWorkItem second = structuralSeed("fixture-fsh",
                "GNRH", "E008",
                List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "GNRH"), List.of("E006"));
        TraversalWorkItem third = structuralSeed("fixture-fsh",
                "FSH", "E012",
                List.of("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA", "GNRH", "FSH"),
                List.of("E006", "E008"));

        TraversalResult result = engine.traverse(caseWith(), List.of(first, second, third));

        assertTrue(result.cycleBoundaries().stream()
                .anyMatch(boundary -> boundary.edgeId().equals("E012")
                        && boundary.repeatedNodeId().equals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA")
                        && boundary.edgePath().equals(List.of("E006", "E008"))));
        assertFalse(result.workItems().stream()
                .anyMatch(item -> item.currentNodeId().equals("FUNCTIONAL_HYPOTHALAMIC_AMENORRHEA")
                        && item.edgePath().equals(List.of("E006", "E008", "E012"))));
        assertTrue(result.cycleBoundaries().stream()
                .noneMatch(boundary -> boundary.edgeId().equals("E034")));
    }

    @Test
    void convergingPathsRemainIndependentAndGlobalVisitedStateDoesNotCollapseThem() {
        TraversalWorkItem pathA = new TraversalWorkItem(
                SubjectAttribution.Subject.PARTNER_ONE, "LH", "E011",
                TraversalAvailability.DIRECT_MAPPING, Set.of("input-a"),
                List.of(provenanceInput("input-a")), List.of("FHA", "GNRH", "LH"),
                List.of("E006", "E007"), null, null, null, List.of(),
                List.of("FHA", "GNRH", "LH"));
        TraversalWorkItem pathB = new TraversalWorkItem(
                SubjectAttribution.Subject.PARTNER_ONE, "LH", "E011",
                TraversalAvailability.DIRECT_MAPPING, Set.of("input-b"),
                List.of(provenanceInput("input-b")), List.of("OTHER_SOURCE", "GNRH", "LH"),
                List.of("E034", "E007"), null, null, null, List.of(),
                List.of("OTHER_SOURCE", "GNRH", "LH"));

        TraversalResult result = engine.traverse(caseWith(), List.of(pathA, pathB));

        assertTrue(result.paths().contains(new TraversalPath(
                SubjectAttribution.Subject.PARTNER_ONE,
                List.of("E006", "E007"), List.of("FHA", "GNRH", "LH"), Set.of("input-a"))));
        assertTrue(result.paths().contains(new TraversalPath(
                SubjectAttribution.Subject.PARTNER_ONE,
                List.of("E034", "E007"), List.of("OTHER_SOURCE", "GNRH", "LH"), Set.of("input-b"))));
    }

    @Test
    void identicalInputAndPathIsProcessedOnceWhileDistinctInputsRemainDistinct() {
        ClinicalInput inputA = provenanceInput("input-a");
        ClinicalInput inputB = provenanceInput("input-b");
        TraversalWorkItem duplicate1 = structuralSeed(
                "input-a", "LH", "E011",
                List.of("FHA", "GNRH", "LH"), List.of("E006", "E007"));
        TraversalWorkItem duplicate2 = structuralSeed(
                "input-a", "LH", "E011",
                List.of("FHA", "GNRH", "LH"), List.of("E006", "E007"));
        TraversalWorkItem distinct = structuralSeed(
                "input-b", "LH", "E011",
                List.of("FHA", "GNRH", "LH"), List.of("E006", "E007"));
        duplicate1 = new TraversalWorkItem(
                duplicate1.subject(), duplicate1.currentNodeId(), duplicate1.outgoingEdgeId(),
                duplicate1.availability(), Set.of("input-a"), List.of(inputA),
                duplicate1.nodePath(), duplicate1.edgePath(), null, null, null,
                List.of(), duplicate1.visitedNodeIds());
        duplicate2 = new TraversalWorkItem(
                duplicate2.subject(), duplicate2.currentNodeId(), duplicate2.outgoingEdgeId(),
                duplicate2.availability(), Set.of("input-a"), List.of(inputA),
                duplicate2.nodePath(), duplicate2.edgePath(), null, null, null,
                List.of(), duplicate2.visitedNodeIds());
        distinct = new TraversalWorkItem(
                distinct.subject(), distinct.currentNodeId(), distinct.outgoingEdgeId(),
                distinct.availability(), Set.of("input-b"), List.of(inputB),
                distinct.nodePath(), distinct.edgePath(), null, null, null,
                List.of(), distinct.visitedNodeIds());

        TraversalResult result = engine.traverse(caseWith(), List.of(duplicate1, duplicate2, distinct));

        long evaluationsOfE011 = result.evaluatedEdges().stream()
                .filter(edge -> edge.edgeId().equals("E011")).count();
        assertEquals(2, evaluationsOfE011);
        assertTrue(result.workItems().stream()
                .anyMatch(item -> item.originalInputIds().equals(Set.of("input-a"))
                        && item.originalInputs().size() == 1
                        && item.originalInputs().getFirst().id().equals("input-a")
                        && item.originalInputs().getFirst().provenance().sourceReference().equals("input-a")));
        assertTrue(result.workItems().stream()
                .anyMatch(item -> item.originalInputIds().equals(Set.of("input-b"))
                        && item.originalInputs().size() == 1
                        && item.originalInputs().getFirst().id().equals("input-b")
                        && item.originalInputs().getFirst().provenance().sourceReference().equals("input-b")));
        TraversalPath pathA = new TraversalPath(
                SubjectAttribution.Subject.PARTNER_ONE,
                List.of("E006", "E007"), List.of("FHA", "GNRH", "LH"), Set.of("input-a"));
        assertEquals(SubjectAttribution.Subject.PARTNER_ONE, pathA.subject());
        assertEquals(List.of("E006", "E007"), pathA.orderedEdgeIds());
        assertEquals(List.of("FHA", "GNRH", "LH"), pathA.orderedNodeIds());
        assertEquals(Set.of("input-a"), pathA.originalInputIds());
        assertTrue(result.paths().contains(pathA));
    }

    private KnowledgeGraph.GraphEdge findEdge(String edgeId) {
        return graph.edges().stream()
                .filter(edge -> edge.id().equals(edgeId))
                .findFirst()
                .orElseThrow();
    }

    private TraversalWorkItem structuralSeed(String inputId, String currentNode,
            String outgoingEdge, List<String> nodePath, List<String> edgePath) {
        ClinicalInput input = provenanceInput(inputId);
        return new TraversalWorkItem(
                SubjectAttribution.Subject.PARTNER_ONE, currentNode, outgoingEdge,
                TraversalAvailability.DIRECT_MAPPING, Set.of(inputId), List.of(input),
                nodePath, edgePath, null, null, null, List.of(),
                nodePath);
    }

    private ClinicalInput provenanceInput(String id) {
        return new ClinicalInput(id, "lab.lh_result", InformationState.POSITIVE,
                mapper.createObjectNode(), SubjectAttribution.partnerOne(), provenance(id));
    }

    private ClinicalInput menstrual(String id, Object classification,
            SubjectAttribution attribution) {
        ObjectNode value = mapper.createObjectNode();
        if (classification != null) {
            value.set("classification", mapper.valueToTree(classification));
        }
        return new ClinicalInput(id, "history.menstrual_pattern", InformationState.POSITIVE,
                value, attribution, provenance(id));
    }

    private static InputProvenance provenance(String id) {
        return new InputProvenance(InputProvenance.Origin.CLINICIAN_OBSERVED,
                "test", id, Instant.parse("2026-12-22T10:00:00Z"), null);
    }

    private static ClinicalCase caseWith(ClinicalInput... inputs) {
        List<ClinicalInput> one = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.PARTNER_ONE).toList();
        List<ClinicalInput> two = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.PARTNER_TWO).toList();
        List<ClinicalInput> couple = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.COUPLE).toList();
        List<ClinicalInput> unresolved = java.util.Arrays.stream(inputs)
                .filter(input -> input.attribution().subject() == SubjectAttribution.Subject.UNRESOLVED).toList();
        return new ClinicalCase("case", new Partner(PartnerSlot.PARTNER_ONE, "p1", one),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", two),
                new CoupleContext(couple), unresolved,
                new EvaluationContext(Instant.parse("2026-12-22T11:00:00Z"), "test"));
    }
}
