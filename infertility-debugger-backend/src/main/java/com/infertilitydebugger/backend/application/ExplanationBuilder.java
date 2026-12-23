package com.infertilitydebugger.backend.application;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.infertilitydebugger.backend.application.AssessmentExplanation.CandidateExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.CoverageExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.CoverageOption;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EdgeEvidence;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EdgeTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EvidenceTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.GroupTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InputTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InvestigationExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InvestigationRecord;
import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation.Code;
import com.infertilitydebugger.backend.application.AssessmentExplanation.SubjectReasoning;
import com.infertilitydebugger.backend.application.AssessmentExplanation.TargetRelationship;
import com.infertilitydebugger.backend.application.AssessmentResult.PartnerGroupResult;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService.CoverageAlternative;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService.Discovered;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService.RecordClass;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Authorization;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidatePresentation;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.traversal.TraversedEdge;

/**
 * Assembles existing results into traceable explanations. It never evaluates a condition, changes an
 * outcome, orders candidates or opens a source.
 */
public final class ExplanationBuilder {
    private static final List<Subject> SUBJECTS =
            List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO, Subject.COUPLE);

    private final Map<String, KnowledgeGraph.GraphNode> nodes;
    private final Map<String, KnowledgeGraph.GraphEdge> edges;
    private final MappingRegistry mapping;
    private final SourceRegistry sources;

    public ExplanationBuilder(KnowledgeGraph graph, MappingRegistry mapping, SourceRegistry sources) {
        this.nodes = graph.nodes().stream()
                .collect(Collectors.toUnmodifiableMap(KnowledgeGraph.GraphNode::id, Function.identity()));
        this.edges = graph.edges().stream().collect(Collectors.toMap(KnowledgeGraph.GraphEdge::id,
                Function.identity(), (first, second) -> first, LinkedHashMap::new));
        this.mapping = Objects.requireNonNull(mapping);
        this.sources = Objects.requireNonNull(sources);
    }

    public AssessmentExplanation build(AssessmentResult assessment) {
        // Results are matched by identity because equal results can belong to different paths.
        Map<EdgeEvaluationResult, EdgeTrace> reached = new IdentityHashMap<>();
        List<EdgeTrace> edgeTraces = new ArrayList<>();
        for (TraversedEdge traversed : assessment.traversal().traversedEdges()) {
            EdgeTrace trace = reachedTrace(traversed, reached);
            reached.put(traversed.result(), trace);
            edgeTraces.add(trace);
        }
        edgeTraces.addAll(unreachedTraces(edgeTraces));

        List<GroupTrace> groups = assessment.groupResults().stream()
                .map(group -> groupTrace(group, reached)).toList();
        var differential = assessment.differential();
        List<CandidateExplanation> candidates = Stream.of(differential.group1(), differential.group2(),
                        differential.contextual()).flatMap(List::stream)
                .map(candidate -> candidate(candidate, reached, groups, edgeTraces)).toList();

        return new AssessmentExplanation(assessment.clinicalCase().id(),
                assessment.clinicalCase().evaluationContext(),
                assessment.clinicalCase().allInputs().stream()
                        .map(input -> inputTrace(input, assessment.traversal().traversedEdges())).toList(),
                assessment.validation().issues(), candidates, investigations(assessment),
                coverage(assessment), edgeTraces, groups, assessment.traversal().cycleBoundaries(),
                List.of(Limitation.of(Code.PROVISIONAL_DECISION_SUPPORT_ONLY),
                        Limitation.of(Code.EVIDENCE_SOURCES_NOT_OPENED),
                        Limitation.of(Code.NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION)));
    }

    private InputTrace inputTrace(ClinicalInput input, List<TraversedEdge> traversedEdges) {
        var lookup = mapping.lookupGraphNodes(input.concept());
        List<Limitation> limitations = new ArrayList<>();
        if (lookup.status() == MappingStatus.UNMAPPED) {
            limitations.add(Limitation.of(Code.INPUT_UNMAPPED, input.id()));
        } else if (lookup.status() == MappingStatus.OUT_OF_CONTRACT) {
            limitations.add(Limitation.of(Code.INPUT_OUT_OF_CONTRACT, input.id()));
        }
        if (input.attribution().subject() == Subject.UNRESOLVED) {
            limitations.add(Limitation.of(Code.SUBJECT_UNRESOLVED, input.id()));
        }
        if (isNotEstablished(input)) {
            limitations.add(Limitation.of(Code.INFORMATION_NOT_ESTABLISHED, input.id()));
        }
        List<String> reachedEdgeIds = traversedEdges.stream()
                .filter(traversed -> traversed.workItem().originalInputs().contains(input))
                .map(traversed -> traversed.result().edgeId()).distinct().sorted().toList();
        return new InputTrace(input, lookup, reachedEdgeIds, limitations);
    }

    private EdgeTrace reachedTrace(TraversedEdge traversed, Map<EdgeEvaluationResult, EdgeTrace> reached) {
        EdgeEvaluationResult result = traversed.result();
        KnowledgeGraph.GraphEdge edge = edges.get(result.edgeId());
        List<EvidenceTrace> evidence = evidence(edge.evidence());
        Set<Limitation> limitations = new LinkedHashSet<>();
        switch (result.outcome()) {
            case INDETERMINATE -> limitations.add(Limitation.of(Code.RELATIONSHIP_INDETERMINATE, edge.id()));
            case UNSUPPORTED -> limitations.add(Limitation.of(Code.RELATIONSHIP_UNSUPPORTED, edge.id()));
            case NOT_EVALUABLE -> limitations.add(Limitation.of(Code.RELATIONSHIP_NOT_EVALUABLE, edge.id()));
            case SATISFIED, NOT_SATISFIED -> { }
        }
        List<ClinicalInput> contributing = result.contributingInputs();
        if (result.outcome() == EvaluationOutcome.INDETERMINATE && contributing.stream()
                .map(input -> java.util.Arrays.asList(input.state(), input.value())).distinct().count() > 1) {
            limitations.add(new Limitation(Code.DIFFERING_RECORDS_INDETERMINATE,
                    contributing.stream().map(ClinicalInput::id).toList()));
        }
        contributing.stream().filter(ExplanationBuilder::isNotEstablished)
                .forEach(input -> limitations.add(Limitation.of(Code.INFORMATION_NOT_ESTABLISHED, input.id())));
        evidence.forEach(item -> limitations.addAll(item.limitations()));
        EdgeEvaluationResult upstream = traversed.workItem().upstreamEdgeResult();
        return new EdgeTrace(edge, result.evaluatedSubject(), result.processingStatus(), traversed.workItem(),
                result, upstream == null ? null : reached.get(upstream), evidence, List.copyOf(limitations));
    }

    private List<EdgeTrace> unreachedTraces(List<EdgeTrace> reachedTraces) {
        List<EdgeTrace> unreached = new ArrayList<>();
        for (Subject subject : SUBJECTS) {
            for (KnowledgeGraph.GraphEdge edge : edges.values()) {
                if (reachedTraces.stream().anyMatch(trace -> trace.subject() == subject
                        && trace.edge().id().equals(edge.id()))) continue;
                List<EvidenceTrace> evidence = evidence(edge.evidence());
                unreached.add(new EdgeTrace(edge, subject,
                        EdgeEvaluationResult.ProcessingStatus.NOT_REACHED_OR_NOT_RELEVANT, null, null, null,
                        evidence, evidenceLimitations(evidence)));
            }
        }
        return unreached;
    }

    private GroupTrace groupTrace(PartnerGroupResult group, Map<EdgeEvaluationResult, EdgeTrace> reached) {
        List<EvidenceTrace> evidence = evidence(group.result().evidence());
        List<EdgeTrace> members = new ArrayList<>();
        Set<Limitation> limitations = new LinkedHashSet<>(evidenceLimitations(evidence));
        for (var member : group.result().memberEvaluations()) {
            if (member.edgeResult() == null) {
                limitations.add(Limitation.of(Code.GROUP_MEMBER_NOT_REACHED, group.result().groupId(),
                        member.memberReference().refId()));
            } else {
                members.add(reached.get(member.edgeResult()));
            }
        }
        return new GroupTrace(group, members, evidence, List.copyOf(limitations));
    }

    private static CandidateExplanation candidate(CandidatePresentation candidate,
            Map<EdgeEvaluationResult, EdgeTrace> reached, List<GroupTrace> groups, List<EdgeTrace> allTraces) {
        List<EdgeTrace> candidateEdges = candidate.secondaryEdgeResults().stream().map(reached::get).toList();
        List<GroupTrace> candidateGroups = groups.stream()
                .filter(group -> group.group().result().targetNodeId().equals(candidate.candidateNodeId()))
                .toList();
        List<SubjectReasoning> reasoning = new ArrayList<>();
        for (Subject subject : SUBJECTS) {
            List<EdgeTrace> own = candidateEdges.stream().filter(edge -> edge.subject() == subject).toList();
            List<GroupTrace> ownGroups = candidateGroups.stream()
                    .filter(group -> group.group().subject() == subject).toList();
            if (!own.isEmpty() || !ownGroups.isEmpty()) {
                reasoning.add(new SubjectReasoning(subject, own, ownGroups));
            }
        }
        Set<String> policyEdgeIds = candidate.policyContext().stream()
                .map(RelationshipEligibilityPolicy.EdgePolicy::edgeId).collect(Collectors.toSet());
        List<EdgeTrace> policyRelationships = allTraces.stream()
                .filter(trace -> trace.subject() == Subject.COUPLE && policyEdgeIds.contains(trace.edge().id()))
                .toList();

        Set<Limitation> limitations = new LinkedHashSet<>();
        limitations.add(Limitation.of(Code.PROVISIONAL_DECISION_SUPPORT_ONLY, candidate.candidateNodeId()));
        for (EdgeTrace edge : candidateEdges) {
            for (EdgeTrace trace = edge; trace != null; trace = trace.upstream()) {
                limitations.addAll(trace.limitations());
            }
        }
        candidateGroups.forEach(group -> limitations.addAll(group.limitations()));
        policyRelationships.forEach(trace -> limitations.addAll(trace.limitations()));
        return new CandidateExplanation(candidate, reasoning, policyRelationships, List.copyOf(limitations));
    }

    private List<InvestigationExplanation> investigations(AssessmentResult assessment) {
        Map<List<Object>, List<Discovered>> byInvestigation = assessment.investigations().records().stream()
                .collect(Collectors.groupingBy(record -> List.of(record.subject(),
                        record.mapping().investigationId()), LinkedHashMap::new, Collectors.toList()));
        return byInvestigation.values().stream().map(records -> {
            Discovered first = records.getFirst();
            String investigationId = first.mapping().investigationId();
            List<TargetRelationship> targets = records.stream()
                    .collect(Collectors.groupingBy(record -> record.mapping().edgeId(),
                            LinkedHashMap::new, Collectors.toList())).values().stream()
                    .map(sameEdge -> targetRelationship(sameEdge, assessment)).toList();
            Set<Limitation> limitations = new LinkedHashSet<>();
            limitations.add(Limitation.of(Code.NOT_AN_INSTRUCTION_TO_ORDER, investigationId));
            for (TargetRelationship target : targets) {
                target.records().forEach(record -> limitations.addAll(record.limitations()));
                limitations.addAll(evidenceLimitations(target.evidence()));
            }
            return new InvestigationExplanation(investigationId, nodes.get(investigationId).name(),
                    first.subject(), targets, List.copyOf(limitations));
        }).toList();
    }

    private TargetRelationship targetRelationship(List<Discovered> records, AssessmentResult assessment) {
        Discovered first = records.getFirst();
        UnresolvedTarget target = assessment.unresolvedTargets().stream()
                .filter(candidate -> candidate.target().equals(first.target())).findFirst().orElseThrow();
        KnowledgeGraph.GraphEdge edge = edges.get(first.mapping().edgeId());
        return new TargetRelationship(target, edge, records.stream()
                .map(record -> investigationRecord(record, assessment)).toList(), evidence(edge.evidence()));
    }

    private InvestigationRecord investigationRecord(Discovered record, AssessmentResult assessment) {
        ClinicalInput input = assessment.clinicalCase().allInputs().stream()
                .filter(candidate -> candidate.id().equals(record.inputId())
                        && candidate.attribution().subject() == record.subject()
                        && mapping.lookupGraphNodes(candidate.concept()).graphNodeTargets()
                                .contains(record.mapping().investigationId()))
                .findFirst().orElseThrow();
        InvestigationLifecycle lifecycle = input.investigationLifecycle();
        List<Limitation> limitations = new ArrayList<>();
        if (lifecycle.applicability() == InvestigationLifecycle.Applicability.UNKNOWN) {
            limitations.add(Limitation.of(Code.APPLICABILITY_UNKNOWN, input.id()));
        }
        if (lifecycle.performance() == null
                || lifecycle.performance() == InvestigationLifecycle.Performance.UNKNOWN) {
            limitations.add(Limitation.of(Code.PERFORMANCE_UNKNOWN, input.id()));
        }
        if (lifecycle.resultAvailability() == InvestigationLifecycle.ResultAvailability.REPORT_UNAVAILABLE) {
            limitations.add(Limitation.of(Code.REPORT_UNAVAILABLE, input.id()));
        }
        if (lifecycle.resultAvailability() == InvestigationLifecycle.ResultAvailability.AVAILABLE
                && record.mapping().resultInterpretationAuthorization() != Authorization.APPROVED) {
            limitations.add(Limitation.of(Code.RESULT_INTERPRETATION_NOT_APPROVED, input.id(),
                    record.mapping().edgeId()));
        }
        if (lifecycle.performance() == InvestigationLifecycle.Performance.PERFORMED
                && lifecycle.performedAt() == null) {
            limitations.add(Limitation.of(Code.TIMING_NOT_RECORDED, input.id()));
        }
        return new InvestigationRecord(input, record.classification(), record.explanation(), limitations);
    }

    private CoverageExplanation coverage(AssessmentResult assessment) {
        List<CoverageAlternative> alternatives = assessment.investigations().minimalAlternatives();
        List<Limitation> limitations = new ArrayList<>();
        limitations.add(Limitation.of(Code.GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY));
        for (UnresolvedTarget target : assessment.unresolvedTargets()) {
            if (!target.discoverable()) {
                limitations.add(Limitation.of(Code.TARGET_WITHOUT_APPROVED_INVESTIGATION,
                        target.target().subject().name(), target.target().targetId()));
            }
        }
        if (alternatives.isEmpty() && !assessment.unresolvedTargets().isEmpty()) {
            limitations.add(Limitation.of(Code.NO_COMPLETE_COVERAGE_COMBINATION));
        }
        return new CoverageExplanation(assessment.unresolvedTargets(), alternatives.stream()
                .map(alternative -> new CoverageOption(alternative,
                        coveringEdges(alternative, assessment.investigations().records()),
                        alternatives.size() > 1)).toList(), limitations);
    }

    private List<EdgeEvidence> coveringEdges(CoverageAlternative alternative, List<Discovered> records) {
        return records.stream()
                .filter(record -> record.classification() == RecordClass.POTENTIAL_GRAPH_COVERAGE
                        && alternative.investigationIds().contains(record.mapping().investigationId()))
                .map(record -> List.<Object>of(record.mapping().edgeId(), record.subject())).distinct()
                .map(key -> {
                    KnowledgeGraph.GraphEdge edge = edges.get((String) key.getFirst());
                    return new EdgeEvidence(edge, (Subject) key.getLast(), evidence(edge.evidence()));
                }).toList();
    }

    private List<EvidenceTrace> evidence(List<KnowledgeGraph.EvidenceReference> references) {
        return references.stream().map(this::evidenceTrace).toList();
    }

    private EvidenceTrace evidenceTrace(KnowledgeGraph.EvidenceReference reference) {
        List<Limitation> limitations = new ArrayList<>();
        if (Stream.of(reference.document(), reference.sourceVersion(), reference.locator(),
                        reference.passageSummary(), reference.status()).anyMatch(ExplanationBuilder::isBlank)
                || reference.year() == null || isBlank(reference.url()) && isBlank(reference.doi())) {
            limitations.add(Limitation.of(Code.EVIDENCE_METADATA_INCOMPLETE, reference.sourceId()));
        }
        SourceRegistry.SourceRecord source = sources.find(reference.sourceId()).orElse(null);
        if (source == null) {
            limitations.add(Limitation.of(Code.SOURCE_NOT_REGISTERED, reference.sourceId()));
        } else {
            if (source.availability() == SourceRegistry.Availability.INCOMPLETE
                    || !source.missingFields().isEmpty()) {
                limitations.add(Limitation.of(Code.SOURCE_REGISTRY_ENTRY_INCOMPLETE, source.sourceId()));
            }
            if (source.availability() == SourceRegistry.Availability.AVAILABLE
                    && source.localLocations().isEmpty()) {
                limitations.add(Limitation.of(Code.SOURCE_LOCATION_NOT_RECORDED, source.sourceId()));
            }
        }
        return new EvidenceTrace(reference, source, limitations);
    }

    private static List<Limitation> evidenceLimitations(Collection<EvidenceTrace> evidence) {
        return evidence.stream().flatMap(item -> item.limitations().stream()).distinct().toList();
    }

    private static boolean isNotEstablished(ClinicalInput input) {
        return input.state() == InformationState.UNKNOWN
                || input.state() == InformationState.MISSING_NOT_RECORDED
                || input.state() == InformationState.NOT_ASSESSED;
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
