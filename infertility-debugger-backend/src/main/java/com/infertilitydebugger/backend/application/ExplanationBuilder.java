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
import com.infertilitydebugger.backend.application.AssessmentExplanation.CausesExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.CoverageExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EdgeTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EvidenceTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.GroupTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InputTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InvestigationExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InvestigationRecord;
import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation.Code;
import com.infertilitydebugger.backend.application.AssessmentExplanation.PartnerCauses;
import com.infertilitydebugger.backend.application.AssessmentExplanation.PartnerCriterion;
import com.infertilitydebugger.backend.application.AssessmentExplanation.SubjectReasoning;
import com.infertilitydebugger.backend.application.AssessmentResult.NotFittingResult;
import com.infertilitydebugger.backend.application.AssessmentResult.PartnerGroupResult;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.application.CandidateCardBuilder.CandidateCard;
import com.infertilitydebugger.backend.application.CandidateCardBuilder.PartnerCard;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.CoverageAlternative;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Investigation;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.RelevantLink;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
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

    private final Map<String, KnowledgeGraph.GraphEdge> edges;
    private final MappingRegistry mapping;
    private final SourceRegistry sources;
    private final CandidateCardBuilder cardBuilder;
    private final CausesExplanation causes;
    private final FurtherInformationBuilder furtherInformation;

    public ExplanationBuilder(KnowledgeGraph graph, MappingRegistry mapping, SourceRegistry sources,
            CauseCoverage coverage, CandidateCardBuilder cardBuilder, FurtherInformationBuilder furtherInformation) {
        this.edges = graph.edges().stream().collect(Collectors.toMap(KnowledgeGraph.GraphEdge::id,
                Function.identity(), (first, second) -> first, LinkedHashMap::new));
        this.mapping = Objects.requireNonNull(mapping);
        this.sources = Objects.requireNonNull(sources);
        this.cardBuilder = Objects.requireNonNull(cardBuilder);
        this.causes = new CausesExplanation(Stream.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO)
                .map(partner -> new PartnerCauses(partner, coverage.supportable(partner),
                        coverage.considerOnly(partner))).toList(),
                coverage.notEvaluated());
        this.furtherInformation = Objects.requireNonNull(furtherInformation);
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
        Map<String, List<PartnerCard>> cards = Stream.concat(cardBuilder.build(assessment).stream(),
                        cardBuilder.toConsider(assessment).stream())
                .collect(Collectors.toMap(CandidateCard::candidateNodeId, CandidateCard::partners));
        List<CandidateExplanation> candidates = Stream.of(differential.group1(), differential.group2(),
                        differential.contextual()).flatMap(List::stream)
                .map(candidate -> candidate(candidate, reached, groups, edgeTraces,
                        cards.getOrDefault(candidate.candidateNodeId(), List.of()),
                        assessment.notFitting())).toList();

        return new AssessmentExplanation(assessment.clinicalCase().id(),
                assessment.clinicalCase().evaluationContext(),
                assessment.clinicalCase().allInputs().stream()
                        .map(input -> inputTrace(input, assessment)).toList(),
                assessment.validation().issues(), candidates, causes,
                assessment.investigations().investigations().stream().map(investigation -> investigation(investigation,
                        assessment.investigations().relevantLinks())).toList(),
                assessment.recordConflicts(), coverage(assessment), edgeTraces, groups,
                assessment.traversal().cycleBoundaries(),
                furtherInformation.build(assessment),
                List.of(Limitation.of(Code.PROVISIONAL_DECISION_SUPPORT_ONLY),
                        Limitation.of(Code.EVIDENCE_SOURCES_NOT_OPENED),
                        Limitation.of(Code.NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION)));
    }

    private InputTrace inputTrace(ClinicalInput input, AssessmentResult assessment) {
        var lookup = mapping.lookupGraphNodes(input);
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
        List<String> reachedEdgeIds = assessment.traversal().traversedEdges().stream()
                .filter(traversed -> traversed.workItem().originalInputs().contains(input))
                .map(traversed -> traversed.result().edgeId()).distinct().sorted().toList();
        return new InputTrace(input, lookup, reachedEdgeIds, assessment.rangeComparisons().stream()
                .filter(comparison -> comparison.comparison().inputId().equals(input.id())).findFirst().orElse(null),
                limitations);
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
            if (member.groupResult() != null) {
                List<EdgeEvaluationResult> nested = member.groupResult().countedEdgeResults();
                nested.stream().map(reached::get).filter(trace -> !members.contains(trace)).forEach(members::add);
                if (nested.isEmpty()) {
                    limitations.add(Limitation.of(Code.GROUP_MEMBER_NOT_REACHED, group.result().groupId(),
                            member.memberReference().refId()));
                }
            } else if (member.edgeResult() == null) {
                limitations.add(Limitation.of(Code.GROUP_MEMBER_NOT_REACHED, group.result().groupId(),
                        member.memberReference().refId()));
            } else {
                members.add(reached.get(member.edgeResult()));
            }
        }
        return new GroupTrace(group, members, evidence, List.copyOf(limitations));
    }

    private static CandidateExplanation candidate(CandidatePresentation candidate,
            Map<EdgeEvaluationResult, EdgeTrace> reached, List<GroupTrace> groups, List<EdgeTrace> allTraces,
            List<PartnerCard> cards, List<NotFittingResult> notFitting) {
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
        List<PartnerCriterion> criteria = candidateGroups.stream().map(GroupTrace::group)
                .filter(group -> group.result().criterion() != null)
                .map(group -> new PartnerCriterion(group.subject(), group.result().groupId(),
                        group.result().outcome(), group.result().criterion())).distinct().toList();
        return new CandidateExplanation(candidate, reasoning, policyRelationships, cards, criteria,
                notFitting.stream().filter(result -> result.candidateNodeId().equals(candidate.candidateNodeId()))
                        .toList(), List.copyOf(limitations));
    }

    /** The limitations of a record stay on the record and are not repeated for the investigation. */
    private InvestigationExplanation investigation(Investigation investigation, List<RelevantLink> relevantLinks) {
        Set<Limitation> limitations = new LinkedHashSet<>();
        if (investigation.questions().stream().anyMatch(question -> question.status() == Status.OUTSTANDING)) {
            limitations.add(Limitation.of(Code.NOT_AN_INSTRUCTION_TO_ORDER, investigation.investigationId()));
        }
        investigation.questions().forEach(question -> limitations.addAll(
                evidenceLimitations(evidence(edges.get(question.link().edgeId()).evidence()))));
        return new InvestigationExplanation(investigation.investigationId(), investigation.subject(),
                investigation.questions(), relevantLinks.stream()
                        .filter(link -> link.subject() == investigation.subject()
                                && link.link().investigationId().equals(investigation.investigationId())).toList(),
                investigation.records().stream()
                        .map(record -> new InvestigationRecord(record, recordLimitations(record))).toList(),
                investigation.relatedResults(), List.copyOf(limitations));
    }

    /** What the record leaves open. It never replaces a status or a reason, and a related result adds nothing. */
    private static List<Limitation> recordLimitations(ClinicalInput input) {
        InvestigationLifecycle lifecycle = input.investigationLifecycle() != null ? input.investigationLifecycle()
                : new InvestigationLifecycle(null, null, null, null);
        List<Limitation> limitations = new ArrayList<>();
        if (lifecycle.applicability() == InvestigationLifecycle.Applicability.UNKNOWN) {
            limitations.add(Limitation.of(Code.APPLICABILITY_UNKNOWN, input.id()));
        }
        // An unanswered question is not established either, unless the record itself settles it.
        if (lifecycle.applicability() != InvestigationLifecycle.Applicability.KNOWN_NOT_APPLICABLE
                && lifecycle.performance() != InvestigationLifecycle.Performance.NOT_PERFORMED
                && !InvestigationStatusCalculator.performed(input)) {
            limitations.add(Limitation.of(Code.PERFORMANCE_UNKNOWN, input.id()));
        }
        if (lifecycle.resultAvailability() == InvestigationLifecycle.ResultAvailability.REPORT_UNAVAILABLE) {
            limitations.add(Limitation.of(Code.REPORT_UNAVAILABLE, input.id()));
        }
        if (InvestigationStatusCalculator.recordsResult(input)) {
            limitations.add(Limitation.of(Code.RESULT_INTERPRETATION_NOT_APPROVED, input.id()));
        }
        if (lifecycle.performance() == InvestigationLifecycle.Performance.PERFORMED
                && lifecycle.performedAt() == null) {
            limitations.add(Limitation.of(Code.TIMING_NOT_RECORDED, input.id()));
        }
        return limitations;
    }

    private CoverageExplanation coverage(AssessmentResult assessment) {
        List<CoverageAlternative> alternatives = assessment.investigations().alternatives();
        List<Limitation> limitations = new ArrayList<>();
        limitations.add(Limitation.of(Code.GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY));
        for (UnresolvedTarget target : assessment.unresolvedTargets()) {
            if (!target.discoverable()) {
                limitations.add(Limitation.of(Code.TARGET_WITHOUT_APPROVED_INVESTIGATION,
                        target.subject().name(), target.targetId()));
            }
        }
        if (alternatives.isEmpty() && !assessment.unresolvedTargets().isEmpty()) {
            limitations.add(Limitation.of(Code.NO_COMPLETE_COVERAGE_COMBINATION));
        }
        return new CoverageExplanation(assessment.unresolvedTargets(), alternatives, limitations);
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
