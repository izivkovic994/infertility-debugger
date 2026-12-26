package com.infertilitydebugger.backend.application;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.CoupleContext;
import com.infertilitydebugger.backend.casemodel.EvaluationContext;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.Partner;
import com.infertilitydebugger.backend.casemodel.PartnerSlot;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.EdgeEligibilityDisposition;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.traversal.TraversalAvailability;
import com.infertilitydebugger.backend.traversal.TraversalResult;
import com.infertilitydebugger.backend.traversal.TraversalWorkItem;
import com.infertilitydebugger.backend.traversal.TraversedEdge;

import tools.jackson.databind.json.JsonMapper;

final class AssessmentFixtures {
    static final SubjectAttribution ONE = SubjectAttribution.partnerOne();
    static final SubjectAttribution TWO = SubjectAttribution.partnerTwo();

    private AssessmentFixtures() {
    }

    static ClinicalInput finding(String id, String concept, InformationState state, SubjectAttribution subject) {
        return new ClinicalInput(id, concept, state, null, subject, provenance(id));
    }

    /** An age in years as the case data record it, without a unit. */
    static ClinicalInput age(String years, SubjectAttribution subject) {
        return new ClinicalInput("age-" + subject.subject(), "person.age", InformationState.POSITIVE,
                ClinicalInput.decimalValue(new java.math.BigDecimal(years)), subject, provenance("age"));
    }

    static ClinicalInput dysmenorrhea(String id, InformationState state, SubjectAttribution subject) {
        return finding(id, "symptom.dysmenorrhea", state, subject);
    }

    static ClinicalInput menstrual(String id, String classification, SubjectAttribution subject) {
        var value = JsonMapper.builder().build().createObjectNode().put("classification", classification);
        return new ClinicalInput(id, "history.menstrual_pattern", InformationState.POSITIVE, value,
                subject, provenance(id));
    }

    static ClinicalInput investigation(String id, String concept, SubjectAttribution subject,
            Applicability applicability, Performance performance, ResultAvailability availability) {
        boolean available = availability == ResultAvailability.AVAILABLE;
        InformationState state = available ? InformationState.POSITIVE
                : applicability == Applicability.KNOWN_NOT_APPLICABLE ? InformationState.NOT_APPLICABLE
                        : InformationState.NOT_ASSESSED;
        return new ClinicalInput(id, concept, state,
                available ? JsonMapper.builder().build().createObjectNode().put("text", "report") : null,
                subject, provenance(id), null, null, null,
                new InvestigationLifecycle(applicability, performance, availability, null));
    }

    static ClinicalInput notPerformed(String id, String concept, SubjectAttribution subject) {
        return investigation(id, concept, subject, Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                ResultAvailability.NO_RESULT_RECORD);
    }

    static ClinicalCase caseWith(ClinicalInput... inputs) {
        return new ClinicalCase("case", new Partner(PartnerSlot.PARTNER_ONE, "p1", of(Subject.PARTNER_ONE, inputs)),
                new Partner(PartnerSlot.PARTNER_TWO, "p2", of(Subject.PARTNER_TWO, inputs)),
                new CoupleContext(of(Subject.COUPLE, inputs)), of(Subject.UNRESOLVED, inputs),
                new EvaluationContext(Instant.parse("2026-12-23T11:00:00Z"), "test"));
    }

    /** An edge result that the V1 mappings cannot produce, for exercising downstream assembly only. */
    static TraversedEdge synthetic(KnowledgeGraph graph, String edgeId, EvaluationOutcome outcome,
            ClinicalInput input, List<String> edgePath) {
        KnowledgeGraph.GraphEdge edge = graph.edges().stream()
                .filter(candidate -> candidate.id().equals(edgeId)).findFirst().orElseThrow();
        Subject subject = input.attribution().subject();
        var result = new EdgeEvaluationResult(edgeId, subject, EdgeEligibilityDisposition.ELIGIBLE_PERSON,
                outcome, null, List.of(input), List.of(), "synthetic", edge,
                EdgeEvaluationResult.EdgeDirection.SOURCE_TO_TARGET,
                EdgeEvaluationResult.ProcessingStatus.EVALUATED, List.of());
        return new TraversedEdge(new TraversalWorkItem(subject, edge.source(), edgeId,
                TraversalAvailability.DIRECT_MAPPING, Set.of(input.id()), List.of(input),
                List.of(edge.source()), edgePath, null, null, null, List.of(), List.of(edge.source())), result);
    }

    static TraversalResult traversal(TraversedEdge... edges) {
        return new TraversalResult(List.of(), Arrays.stream(edges).map(TraversedEdge::result).toList(),
                List.of(), java.util.Map.of(), List.of(), List.of(edges));
    }

    private static List<ClinicalInput> of(Subject subject, ClinicalInput... inputs) {
        return Arrays.stream(inputs).filter(input -> input.attribution().subject() == subject).toList();
    }

    private static InputProvenance provenance(String id) {
        return new InputProvenance(InputProvenance.Origin.CLINICIAN_OBSERVED, "test", "ref-" + id,
                Instant.parse("2026-12-22T10:00:00Z"), null);
    }
}
