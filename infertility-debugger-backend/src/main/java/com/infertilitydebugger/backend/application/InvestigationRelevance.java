package com.infertilitydebugger.backend.application;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;

import com.infertilitydebugger.backend.application.AssessmentResult.PartnerGroupResult;
import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Relevance;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.RelevantLink;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidateDifferential;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidateSupportTrace;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.AgeGroup;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.LogicalGroupEvaluationResult;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.MemberEvaluation;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.traversal.TraversalResult;

/**
 * Applies the relevance rule that the mapping catalog states for each investigation link (Next-Step
 * Prioritization Section 3). It names no investigation or cause. Relevance is not a suggestion: the records
 * decide the status.
 */
final class InvestigationRelevance {
    private static final List<Subject> PARTNERS = List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO);

    private final KnowledgeGraph graph;
    private final RelationshipEligibilityPolicy policy;
    private final InvestigationTargetMappingCatalog catalog;
    private final RelationshipEvaluator relationships;
    private final CandidateAggregator aggregator;
    private final InvestigationStatusCalculator calculator;

    InvestigationRelevance(KnowledgeGraph graph, RelationshipEligibilityPolicy policy,
            InvestigationTargetMappingCatalog catalog, RelationshipEvaluator relationships,
            CandidateAggregator aggregator, InvestigationStatusCalculator calculator) {
        this.graph = Objects.requireNonNull(graph);
        this.policy = Objects.requireNonNull(policy);
        this.catalog = Objects.requireNonNull(catalog);
        this.relationships = Objects.requireNonNull(relationships);
        this.aggregator = Objects.requireNonNull(aggregator);
        this.calculator = Objects.requireNonNull(calculator);
    }

    /** What makes a link relevant: the records and the relationships they were used in. */
    private record Basis(List<String> inputIds, List<String> edgeIds) {
    }

    /** By partner, then in catalog order. A link has several entries if several of its rules apply. */
    List<RelevantLink> relevantLinks(ClinicalCase clinicalCase, TraversalResult traversal,
            List<PartnerGroupResult> groups, CandidateDifferential differential) {
        List<RelevantLink> links = new ArrayList<>();
        for (Subject partner : PARTNERS) {
            List<LogicalGroupEvaluationResult> own = groups.stream()
                    .filter(group -> group.subject() == partner).map(PartnerGroupResult::result).toList();
            for (Entry entry : catalog.entries()) {
                if (!entry.discoveryApproved() || !policy.appliesTo(entry.edgeId(), partner)) continue;
                switch (entry.relevanceRule()) {
                    case OPEN_CAUSE -> {
                        List<Basis> supported = support(entry.targetId(), partner, differential);
                        List<Basis> considered = entry.missingFeatureOfGroup() != null
                                ? missingFeature(entry, partner, own, differential)
                                : supported.isEmpty() ? toConsider(entry.targetId(), partner, own, differential)
                                        : List.of();
                        add(links, entry, partner, Relevance.SUPPORTED_CAUSE, supported);
                        add(links, entry, partner, Relevance.CAUSE_TO_CONSIDER, considered);
                    }
                    case LISTED_CAUSE -> add(links, entry, partner, Relevance.LISTED_CAUSE,
                            listed(entry.targetId(), partner, traversal, differential));
                    case CONDITION -> {
                        var condition = relationships.evaluateCondition(entry.edgeId(), partner, clinicalCase);
                        if (condition.outcome() == EvaluationOutcome.SATISFIED) {
                            add(links, entry, partner, Relevance.CONDITION, List.of(new Basis(
                                    ids(condition.contributingInputs()), List.of(entry.edgeId()))));
                        }
                    }
                    case NONE -> { }
                }
                if (entry.indicatedBy() != null
                        && !calculator.resultRecorded(entry, partner, clinicalCase.allInputs())) {
                    String edgeId = entry.indicatedBy().edgeId();
                    add(links, entry, partner, Relevance.SUPPORTED_CAUSE,
                            through(edgeId, support(entry.targetId(), partner, differential)));
                    add(links, entry, partner, Relevance.CAUSE_TO_CONSIDER,
                            through(edgeId, toConsider(entry.targetId(), partner, own, differential)));
                }
                add(links, entry, partner, Relevance.PARTNER_EVALUATION,
                        partnerEvaluation(entry, partner, clinicalCase));
            }
        }
        return links;
    }

    private static void add(List<RelevantLink> links, Entry entry, Subject partner, Relevance relevance,
            List<Basis> bases) {
        if (bases.isEmpty()) return;
        links.add(new RelevantLink(entry, partner, relevance,
                bases.stream().flatMap(basis -> basis.inputIds().stream()).distinct().sorted().toList(),
                bases.stream().flatMap(basis -> basis.edgeIds().stream()).distinct().sorted().toList()));
    }

    /** The bases that rest on this relationship. */
    private static List<Basis> through(String edgeId, List<Basis> bases) {
        return bases.stream().filter(basis -> basis.edgeIds().contains(edgeId)).toList();
    }

    /** Only this partner's own support counts, although a cause is listed once for both partners. */
    private static List<Basis> support(String causeId, Subject partner, CandidateDifferential differential) {
        return differential.group1().stream().filter(candidate -> candidate.candidateNodeId().equals(causeId))
                .flatMap(candidate -> candidate.supportTraces().stream().filter(trace -> trace.subject() == partner)
                        .map(trace -> basis(trace, candidate.logicalGroupResults()))).toList();
    }

    private static Basis basis(CandidateSupportTrace trace, List<LogicalGroupEvaluationResult> groups) {
        List<String> edgeIds = trace.edgeId() != null ? List.of(trace.edgeId()) : groups.stream()
                .filter(group -> group.groupId().equals(trace.logicalGroupId()))
                .flatMap(group -> group.presentEdgeResults().stream())
                .filter(edge -> edge.evaluatedSubject() == trace.subject())
                .map(EdgeEvaluationResult::edgeId).distinct().toList();
        return new Basis(List.copyOf(trace.originalInputIds()), edgeIds);
    }

    /** A counted criterion with a present feature that is not met yet, or a result that only raises consideration. */
    private List<Basis> toConsider(String causeId, Subject partner, List<LogicalGroupEvaluationResult> groups,
            CandidateDifferential differential) {
        return Stream.concat(
                groups.stream().filter(group -> group.targetNodeId().equals(causeId)
                        && aggregator.countsDirectly(causeId, group.groupId()) && hasPresentFeature(group))
                        .map(InvestigationRelevance::present),
                Stream.concat(differential.group1().stream(), differential.group2().stream())
                        .filter(candidate -> candidate.candidateNodeId().equals(causeId))
                        .flatMap(candidate -> candidate.considerationTraces().stream()
                                .filter(trace -> trace.subject() == partner)
                                .map(trace -> basis(trace, List.of())))).toList();
    }

    /**
     * The test for a feature of a counted group: only while the group is to consider, and the feature is open and
     * counts at the recorded age. If the age that decides this is not established, no feature is known to count.
     */
    private List<Basis> missingFeature(Entry entry, Subject partner, List<LogicalGroupEvaluationResult> groups,
            CandidateDifferential differential) {
        List<LogicalGroupEvaluationResult> evaluated = groups.stream()
                .filter(group -> group.groupId().equals(entry.missingFeatureOfGroup())).toList();
        if (evaluated.stream().anyMatch(group ->
                !support(group.targetNodeId(), partner, differential).isEmpty())) return List.of();
        return evaluated.stream().filter(group -> hasPresentFeature(group)
                && group.criterion().ageGroup() != AgeGroup.NOT_ESTABLISHED
                && group.memberEvaluations().stream().anyMatch(member -> group.criterion().open()
                        .contains(member.memberReference().refId()) && startsAt(entry.targetId(), member)))
                .map(InvestigationRelevance::present).toList();
    }

    /** Whether the member is, or contains, a relationship from this finding. */
    private boolean startsAt(String findingId, MemberEvaluation member) {
        if (member.groupResult() != null) {
            return member.groupResult().memberEvaluations().stream().anyMatch(inner -> startsAt(findingId, inner));
        }
        return graph.edges().stream().anyMatch(edge -> edge.id().equals(member.memberReference().refId())
                && edge.source().equals(findingId));
    }

    private static boolean hasPresentFeature(LogicalGroupEvaluationResult group) {
        return group.outcome() == EvaluationOutcome.INDETERMINATE && group.criterion() != null
                && !group.criterion().present().isEmpty();
    }

    private static Basis present(LogicalGroupEvaluationResult group) {
        List<EdgeEvaluationResult> edges = group.presentEdgeResults();
        return new Basis(edges.stream().flatMap(edge -> edge.contributingInputs().stream())
                .map(ClinicalInput::id).distinct().toList(),
                edges.stream().map(EdgeEvaluationResult::edgeId).distinct().toList());
    }

    /** One step only: from a supported cause or an established derived finding to a cause the graph lists for it. */
    private List<Basis> listed(String causeId, Subject partner, TraversalResult traversal,
            CandidateDifferential differential) {
        List<Basis> bases = new ArrayList<>();
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            if (edge.type() != KnowledgeGraph.RelationshipType.MAY_CONTRIBUTE_TO || !edge.source().equals(causeId)
                    || !policy.appliesTo(edge.id(), partner)) continue;
            Stream.concat(support(edge.target(), partner, differential).stream(),
                    traversal.evaluatedEdges().stream().filter(result -> result.evaluatedSubject() == partner
                            && result.derivedConceptResult() != null
                            && result.derivedConceptResult().targetConcept().equals(edge.target()))
                            .map(result -> new Basis(ids(result.derivedConceptResult().originalInputs()),
                                    List.of(result.edgeId()))))
                    .forEach(basis -> bases.add(new Basis(basis.inputIds(),
                            Stream.concat(basis.edgeIds().stream(), Stream.of(edge.id())).toList())));
        }
        return bases;
    }

    /**
     * Next-Step Prioritization Section 3.0: needs the couple input, but no record of the investigation. The
     * records taken together stop the rule when their status is Performed or Not applicable; contradictory
     * records do not.
     */
    private List<Basis> partnerEvaluation(Entry entry, Subject partner, ClinicalCase clinicalCase) {
        if (entry.partnerEvaluationRule() == null) return List.of();
        List<ClinicalInput> context = clinicalCase.coupleContext().inputs().stream()
                .filter(input -> input.attribution().subject() == Subject.COUPLE
                        && input.state() == InformationState.POSITIVE
                        && input.concept().equals(entry.partnerEvaluationRule().requiredCoupleInput())).toList();
        if (context.isEmpty()) return List.of();
        Status status = calculator.status(entry, partner, clinicalCase.allInputs()).status();
        if (status == Status.PERFORMED || status == Status.NOT_APPLICABLE) return List.of();
        Set<String> inputIds = new LinkedHashSet<>(ids(context));
        inputIds.addAll(ids(calculator.records(entry.investigationId(), partner, clinicalCase.allInputs())));
        return List.of(new Basis(List.copyOf(inputIds), List.of()));
    }

    private static List<String> ids(List<ClinicalInput> inputs) {
        return inputs.stream().map(ClinicalInput::id).toList();
    }
}
