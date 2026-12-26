package com.infertilitydebugger.backend.application;

import static com.infertilitydebugger.backend.application.AssessmentFixtures.*;

import java.util.ArrayList;
import java.util.List;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;

/** Explanations that the V1 mappings cannot produce, for testing how they are presented. */
public final class SyntheticAssessments {

    private SyntheticAssessments() {
    }

    /** LG001 for partner one with E014 reached and E015 unreached. */
    public static AssessmentExplanation logicalGroup(KnowledgeGraph graph, AssessmentService service,
            ExplanationBuilder builder) {
        var input = dysmenorrhea("i1", InformationState.POSITIVE, ONE);
        return builder.build(service.evaluate(caseWith(input), traversal(
                synthetic(graph, "E014", EvaluationOutcome.SATISFIED, input, List.of()))));
    }

    /** Two equal results for one edge that were reached by different paths. */
    public static AssessmentExplanation equalResults(KnowledgeGraph graph, AssessmentService service,
            ExplanationBuilder builder) {
        var input = dysmenorrhea("d1", InformationState.POSITIVE, ONE);
        return builder.build(service.evaluate(caseWith(input), traversal(
                synthetic(graph, "E052", EvaluationOutcome.SATISFIED, input, List.of("E006", "E007")),
                synthetic(graph, "E052", EvaluationOutcome.SATISFIED, input, List.of("E071", "E007")))));
    }

    /** V1 has one investigation per target, so a tie needs a synthetic second mapping. */
    public static AssessmentExplanation tiedCoverage(KnowledgeGraph graph, MappingRegistry mapping,
            GraphTraversalEngine engine, RelationshipEvaluator relationships, LogicalGroupEvaluator groupEvaluator, CandidateAggregator aggregator,
            RelationshipEligibilityPolicy policy, ExplanationBuilder builder) {
        var catalog = new InvestigationTargetMappingCatalog("test", "1", "graph", "2.0.0", List.of(
                ExplanationBuilderTests.entry("E043", "PELVIC_ULTRASOUND"),
                ExplanationBuilderTests.entry("E041", "TUBAL_PATENCY_ASSESSMENT")));
        return service(catalog, graph, mapping, engine, relationships, groupEvaluator, aggregator, policy, builder).assess(caseWith(
                dysmenorrhea("d1", InformationState.POSITIVE, ONE),
                notPerformed("u1", "investigation.pelvic_ultrasound", ONE),
                notPerformed("t1", "investigation.tubal_patency_assessment", ONE)));
    }

    /**
     * The open questions of REST API contract Section 11.6.1. Only one question can open for the ultrasound with
     * graph 3.0.0, so the question about ovarian morphology is synthetic.
     */
    public static AssessmentExplanation twoQuestions(KnowledgeGraph graph, AssessmentService service,
            ExplanationBuilder builder, ClinicalInput... records) {
        var input = dysmenorrhea("p1-dysmenorrhea", InformationState.POSITIVE, ONE);
        var inputs = new ArrayList<>(List.of(records));
        inputs.addFirst(input);
        return builder.build(service.evaluate(caseWith(inputs.toArray(ClinicalInput[]::new)), traversal(
                synthetic(graph, "E052", EvaluationOutcome.SATISFIED, input, List.of()),
                synthetic(graph, "E019", EvaluationOutcome.INDETERMINATE, input, List.of()),
                synthetic(graph, "E015", EvaluationOutcome.SATISFIED, input, List.of()))));
    }

    static AssessmentService service(InvestigationTargetMappingCatalog catalog, KnowledgeGraph graph,
            MappingRegistry mapping, GraphTraversalEngine engine, RelationshipEvaluator relationships, LogicalGroupEvaluator groupEvaluator,
            CandidateAggregator aggregator, RelationshipEligibilityPolicy policy, ExplanationBuilder builder) {
        var calculator = new InvestigationStatusCalculator(catalog, mapping, graph);
        return new AssessmentService(graph, mapping, policy, engine, relationships, groupEvaluator, aggregator, catalog, calculator,
                new InvestigationDiscoveryService(catalog, policy, graph, calculator), builder);
    }
}
