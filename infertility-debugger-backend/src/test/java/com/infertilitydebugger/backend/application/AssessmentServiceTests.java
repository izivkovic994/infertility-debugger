package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.ONE;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.TWO;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.caseWith;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.dysmenorrhea;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.finding;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.investigation;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.menstrual;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.notPerformed;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.synthetic;
import static com.infertilitydebugger.backend.application.AssessmentFixtures.traversal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verifyNoInteractions;

import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget.Basis;
import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleMatrixTests;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Reason;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidatePresentation;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;

@SpringBootTest
class AssessmentServiceTests {
    @Autowired
    private AssessmentService service;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private LogicalGroupEvaluator groupEvaluator;
    @Autowired
    private RelationshipEvaluator relationships;
    @Autowired
    private CandidateAggregator aggregator;
    @Autowired
    private RelationshipEligibilityPolicy policy;
    @Autowired
    private InvestigationTargetMappingCatalog investigationCatalog;
    @Autowired
    private ExplanationBuilder explanationBuilder;

    @Test
    void emptyCaseDoesNotCreatePcosFromTheExistenceOfLg001() {
        AssessmentResult result = service.evaluate(caseWith());

        assertTrue(result.groupResults().isEmpty());
        assertTrue(result.differential().group1().isEmpty());
        assertTrue(result.differential().group2().isEmpty());
        assertTrue(result.differential().contextual().isEmpty());
        assertTrue(result.unresolvedTargets().isEmpty());
    }

    @Test
    void lg001IsNotEvaluatedWhenPcosIsReachedOnlyThroughE016() {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m1", "OLIGOMENORRHEA", ONE)));

        assertTrue(result.groupResults().stream().noneMatch(group -> group.result().groupId().equals("LG001")));
        // The counted group has E016 as a member. One feature is enough to consider the cause, not to support it.
        assertEquals(List.of("LG006 INDETERMINATE"), result.groupResults().stream()
                .map(group -> group.result().groupId() + " " + group.result().outcome()).toList());
        assertTrue(result.differential().group1().isEmpty());
        assertTrue(ids(result.differential().group2()).contains("PCOS"));
    }

    @Test
    void lg001IsEvaluatedOnlyForThePartnerItsMembersApplyTo() {
        var one = dysmenorrhea("i1", InformationState.POSITIVE, ONE);
        var two = dysmenorrhea("i2", InformationState.POSITIVE, TWO);
        AssessmentResult both = service.evaluate(caseWith(one, two), traversal(
                synthetic(graph, "E014", EvaluationOutcome.NOT_SATISFIED, one, List.of()),
                synthetic(graph, "E015", EvaluationOutcome.NOT_SATISFIED, one, List.of()),
                synthetic(graph, "E014", EvaluationOutcome.SATISFIED, two, List.of())));

        assertEquals(List.of(Subject.PARTNER_ONE, Subject.PARTNER_ONE),
                both.groupResults().stream().map(AssessmentResult.PartnerGroupResult::subject).toList());
        assertEquals(EvaluationOutcome.NOT_SATISFIED, both.groupResults().getFirst().result().outcome());
        assertTrue(both.differential().group1().isEmpty());

        AssessmentResult onlyOne = service.evaluate(caseWith(one), traversal(
                synthetic(graph, "E014", EvaluationOutcome.SATISFIED, one, List.of())));
        assertEquals(EvaluationOutcome.SATISFIED, onlyOne.groupResults().getFirst().result().outcome());
        assertEquals(List.of("PCOS"), ids(onlyOne.differential().group2()));
        assertEquals(List.of("E014"), onlyOne.unresolvedTargets().getFirst().upstreamEdgeIds());
    }

    @Test
    void distinctPathsToAGroupMemberAreEvaluatedSeparately() {
        var input = dysmenorrhea("i1", InformationState.POSITIVE, ONE);
        AssessmentResult result = service.evaluate(caseWith(input), traversal(
                synthetic(graph, "E014", EvaluationOutcome.SATISFIED, input, List.of("E001")),
                synthetic(graph, "E014", EvaluationOutcome.NOT_EVALUABLE, input, List.of("E002")),
                synthetic(graph, "E015", EvaluationOutcome.NOT_SATISFIED, input, List.of())));

        assertEquals(List.of(EvaluationOutcome.SATISFIED, EvaluationOutcome.NOT_SATISFIED),
                result.groupResults().stream().filter(group -> group.result().groupId().equals("LG001"))
                        .map(group -> group.result().outcome()).toList());
        // The counted group is evaluated for the same two combinations.
        assertEquals(List.of(List.of("LG001"), List.of()), result.groupResults().stream()
                .filter(group -> group.result().groupId().equals("LG006"))
                .map(group -> group.result().criterion().present()).toList());
    }

    @Test
    void conflictingFindingsPlaceTheCandidateInGroup2InsteadOfGroup1() {
        AssessmentResult result = service.evaluate(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE),
                dysmenorrhea("d2", InformationState.NEGATIVE, ONE)));

        assertTrue(result.differential().group1().isEmpty());
        assertTrue(ids(result.differential().group2()).contains("ENDOMETRIOSIS"));
        UnresolvedTarget target = result.unresolvedTargets().getFirst();
        assertEquals("ENDOMETRIOSIS", target.targetId());
        assertEquals(Set.of(Basis.INDETERMINATE_RELATIONSHIP, Basis.GROUP_2_CANDIDATE), target.bases());
        assertEquals(List.of("d1", "d2"), target.upstreamInputIds());
        assertEquals(List.of("E052"), target.upstreamEdgeIds());
    }

    @Test
    void targetsBelongOnlyToThePartnerWhoseFindingsMadeThemRelevant() {
        AssessmentResult result = service.evaluate(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE),
                dysmenorrhea("d2", InformationState.NEGATIVE, TWO),
                notPerformed("u1", "investigation.pelvic_ultrasound", ONE),
                notPerformed("u2", "investigation.pelvic_ultrasound", TWO)));

        assertEquals(1, result.unresolvedTargets().size());
        assertEquals(Subject.PARTNER_ONE, result.unresolvedTargets().getFirst().subject());
        assertEquals(Set.of(Basis.GROUP_1_CANDIDATE), result.unresolvedTargets().getFirst().bases());
        assertEquals(List.of("d1"), result.unresolvedTargets().getFirst().upstreamInputIds());
        assertEquals(1, result.investigations().investigations().size());
        assertEquals(List.of("u1"), result.investigations().investigations().getFirst().records().stream()
                .map(ClinicalInput::id).toList());
    }

    @Test
    void unexplainedInfertilityIsOmittedUnlessOneOfItsRelationshipsIsReached() {
        for (ClinicalCase unrelated : List.of(caseWith(),
                caseWith(dysmenorrhea("d1", InformationState.POSITIVE, ONE)),
                caseWith(finding("a1", "symptom.acne", InformationState.POSITIVE, ONE)))) {
            var differential = service.evaluate(unrelated).differential();
            assertFalse(Stream.of(differential.group1(), differential.group2(), differential.contextual())
                    .anyMatch(group -> ids(group).contains("UNEXPLAINED_INFERTILITY")));
        }
        for (ClinicalCase related : List.of(caseWith(menstrual("m1", "REGULAR", ONE)),
                caseWith(notPerformed("s1", "investigation.semen_analysis", TWO)))) {
            var differential = service.evaluate(related).differential();
            assertTrue(ids(differential.group2()).contains("UNEXPLAINED_INFERTILITY"));
            assertTrue(differential.group1().isEmpty());
        }
    }

    @Test
    void contradictoryInvestigationRecordsAreRejectedWhateverTheirMappingStatus() {
        for (String concept : List.of("investigation.pelvic_ultrasound", // mapped
                "imaging.uterine_structural_report", // unmapped
                "PELVIC_ULTRASOUND", "not.in.catalog")) { // outside the catalog
            for (SubjectAttribution subject : List.of(ONE, TWO, SubjectAttribution.couple(),
                    SubjectAttribution.unresolved())) {
                var contradictory = contradictory(concept, subject);
                var failure = assertThrows(IllegalArgumentException.class,
                        () -> service.assess(caseWith(contradictory)), concept);
                assertTrue(failure.getMessage().contains("'bad'"), failure.getMessage());
                assertTrue(failure.getMessage().contains(
                        "NOT_PERFORMED conflicts with result availability AVAILABLE"), failure.getMessage());
            }
        }
    }

    @Test
    void serviceEnforcesTheCompleteLifecycleMatrixWhateverTheMappingStatus() {
        for (String concept : List.of("investigation.pelvic_ultrasound", "imaging.uterine_structural_report",
                "not.in.catalog")) {
            for (var combination : InvestigationLifecycleMatrixTests.combinations(concept)) {
                if (combination.approved()) {
                    assertEquals(1, service.assess(caseWith(combination.input())).inputs().size());
                } else {
                    assertThrows(IllegalArgumentException.class,
                            () -> service.assess(caseWith(combination.input())), combination::toString);
                }
            }
        }
    }

    @Test
    void contradictoryRecordsAreRejectedBeforeTraversalAndDiscovery() {
        GraphTraversalEngine untouchedEngine = mock(GraphTraversalEngine.class);
        InvestigationStatusCalculator untouchedCalculator = mock(InvestigationStatusCalculator.class);
        InvestigationDiscoveryService untouchedDiscovery = mock(InvestigationDiscoveryService.class);
        MappingRegistry untouchedMapping = mock(MappingRegistry.class);
        var isolated = new AssessmentService(graph, untouchedMapping, policy, untouchedEngine, relationships, groupEvaluator, aggregator,
                investigationCatalog, untouchedCalculator, untouchedDiscovery, explanationBuilder);

        assertThrows(IllegalArgumentException.class, () -> isolated.evaluate(
                caseWith(contradictory("investigation.pelvic_ultrasound", ONE))));
        verifyNoInteractions(untouchedMapping, untouchedEngine, untouchedCalculator, untouchedDiscovery);
    }

    @Test
    void indeterminateFindingsCompleteNormallyAndAreNotValidationFailures() {
        AssessmentExplanation explanation = service.assess(caseWith(
                dysmenorrhea("d1", InformationState.UNKNOWN, ONE),
                notPerformed("u1", "investigation.pelvic_ultrasound", ONE)));

        assertTrue(explanation.validationIssues().isEmpty());
        assertTrue(explanation.edgeTraces().stream().anyMatch(trace -> trace.edge().id().equals("E052")
                && trace.result() != null && trace.result().outcome() == EvaluationOutcome.INDETERMINATE));
        // An open question alone makes no investigation relevant (Next-Step Prioritization Section 3).
        assertTrue(explanation.investigations().isEmpty());
        assertEquals(List.of("ENDOMETRIOSIS"), explanation.coverage().unresolvedTargets().stream()
                .map(target -> target.targetId()).toList());
    }

    private static ClinicalInput contradictory(String concept, SubjectAttribution subject) {
        return investigation("bad", concept, subject, Applicability.APPLICABLE,
                Performance.NOT_PERFORMED, ResultAvailability.AVAILABLE);
    }

    @Test
    void unresolvedCoupleCandidateIsNotAnInvestigationTarget() {
        AssessmentResult result = service.evaluate(caseWith(menstrual("m1", "OLIGOMENORRHEA", ONE)));

        assertTrue(ids(result.differential().group2()).contains("UNEXPLAINED_INFERTILITY"));
        assertEquals(List.of("HYPERPROLACTINEMIA", "OVULATORY_DYSFUNCTION", "PCOS", "THYROID_DYSFUNCTION"),
                result.unresolvedTargets().stream().map(target -> target.targetId()).toList());
    }

    @Test
    void approvedInvestigationKeysReachDiscoveryAndUncoverableTargetsDoNotBlockCoverage() {
        AssessmentResult result = service.evaluate(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE),
                finding("h1", "symptom.hirsutism", InformationState.POSITIVE, ONE),
                notPerformed("u1", "investigation.pelvic_ultrasound", ONE)));

        // No approved link asks for an investigation of PCOS itself.
        assertEquals(List.of("ENDOMETRIOSIS", "PCOS"), result.unresolvedTargets().stream()
                .map(target -> target.targetId()).toList());
        assertEquals(List.of(true, false), result.unresolvedTargets().stream()
                .map(UnresolvedTarget::discoverable).toList());
        assertEquals("E043", result.investigations().investigations().getFirst().questions().getFirst()
                .link().edgeId());
        assertEquals(List.of(List.of("PELVIC_ULTRASOUND")), result.investigations().alternatives().stream()
                .map(alternative -> alternative.investigationIds()).toList());
    }

    @Test
    void inputsOutsideTheApprovedCatalogNeverReachDiscovery() {
        AssessmentResult result = service.evaluate(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE),
                notPerformed("u1", "PELVIC_ULTRASOUND", ONE)));

        var ultrasound = result.investigations().investigations().getFirst();
        assertTrue(ultrasound.records().isEmpty());
        assertEquals(Status.OUTSTANDING, ultrasound.questions().getFirst().status());
        // The record outside the catalog is not read, so it does not count as "not performed".
        assertEquals(List.of(Reason.NO_RECORD), ultrasound.questions().getFirst().reasons());
    }

    private static List<String> ids(List<CandidatePresentation> candidates) {
        return candidates.stream().map(CandidatePresentation::candidateNodeId).toList();
    }
}
