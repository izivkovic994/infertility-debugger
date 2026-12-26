package com.infertilitydebugger.backend.application;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.EvidenceReference;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphEdge;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphNode;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidatePresentation;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.LogicalGroupEvaluationResult;

/**
 * Collects the content of the cards (Explainability Sections 3.2, 3.6 and 3.7) from an evaluated case. It
 * evaluates nothing, and never changes a candidate, its group or its order.
 */
public final class CandidateCardBuilder {

    /** @param partners one entry for each partner whose own records support the candidate, or raise it */
    public record CandidateCard(String candidateNodeId, List<PartnerCard> partners) {
        public CandidateCard {
            partners = List.copyOf(partners);
        }
    }

    /**
     * @param basis every result of this partner that supports the candidate, or raises it for consideration, with
     *        its records and complete evidence. It is included also when it counts through a logical group or its
     *        passage is shown for another relationship, but not if it does not count at the recorded age.
     */
    public record PartnerCard(Subject subject, List<EdgeEvaluationResult> basis, List<Passage> passages,
            List<ConnectedCause> connectedCauses) {
        public PartnerCard {
            basis = List.copyOf(basis);
            passages = List.copyOf(passages);
            connectedCauses = List.copyOf(connectedCauses);
        }
    }

    /** @param evidenceIndex the zero-based position in the evidence of the relationship */
    public record Passage(String edgeId, int evidenceIndex) {
    }

    /** A cause that is not evaluated. The unsupported results hold the reason. It is not a candidate. */
    public record ConnectedCause(GraphNode cause, List<EdgeEvaluationResult> relationships) {
        public ConnectedCause {
            relationships = List.copyOf(relationships);
        }

        public List<String> edgeIds() {
            return relationships.stream().map(EdgeEvaluationResult::edgeId).distinct().toList();
        }
    }

    private static final List<Subject> PARTNERS = List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO);

    private final KnowledgeGraph graph;
    private final CauseCoverage coverage;
    private final SourcePassageSelection selection;

    public CandidateCardBuilder(KnowledgeGraph graph, CauseCoverage coverage, SourcePassageSelection selection) {
        this.graph = Objects.requireNonNull(graph);
        this.coverage = Objects.requireNonNull(coverage);
        this.selection = Objects.requireNonNull(selection);
    }

    /** One card for each Group 1 candidate, in the order of the group. */
    public List<CandidateCard> build(AssessmentResult assessment) {
        return assessment.differential().group1().stream().map(candidate -> new CandidateCard(
                candidate.candidateNodeId(), PARTNERS.stream().map(partner -> {
                    List<EdgeEvaluationResult> basis = basis(candidate, partner);
                    return new PartnerCard(partner, basis, passages(basis),
                            connectedCauses(basis, partner, assessment));
                }).filter(card -> !card.basis().isEmpty()).toList())).toList();
    }

    /**
     * One card for each cause to consider. Its basis is a present feature or a result that only raises
     * consideration, and is not support. Section 3.7 names connected causes on Group 1 cards only.
     */
    public List<CandidateCard> toConsider(AssessmentResult assessment) {
        return assessment.differential().group2().stream().filter(CandidatePresentation::toConsider)
                .map(candidate -> new CandidateCard(candidate.candidateNodeId(), PARTNERS.stream()
                        .map(partner -> new PartnerCard(partner, basis(candidate, partner),
                                passages(basis(candidate, partner)), List.of()))
                        .filter(card -> !card.basis().isEmpty()).toList())).toList();
    }

    /** Read from the results: the support list names a logical group instead of its member relationships. */
    private List<EdgeEvaluationResult> basis(CandidatePresentation candidate, Subject partner) {
        List<LogicalGroupEvaluationResult> counted = candidate.logicalGroupResults().stream()
                .filter(group -> group.criterion() != null).toList();
        return inGraphOrder(candidate.secondaryEdgeResults().stream()
                .filter(result -> result.evaluatedSubject() == partner
                        && result.outcome() == EvaluationOutcome.SATISFIED)
                .filter(result -> counted.stream().noneMatch(group -> group.reachedEdgeResults().contains(result))
                        || counted.stream().anyMatch(group -> group.presentEdgeResults().contains(result)))
                .toList(), coverage.supportingRelationships());
    }

    /** An identical passage with the same citation is given once, for the first relationship in graph order. */
    private List<Passage> passages(List<EdgeEvaluationResult> basis) {
        List<Passage> passages = new ArrayList<>();
        Set<List<Object>> shown = new HashSet<>();
        for (EdgeEvaluationResult result : basis) {
            for (int index : selection.evidenceIndexes(result.edgeId())) {
                EvidenceReference evidence = result.graphEdge().evidence().get(index);
                if (shown.add(Arrays.asList(evidence.passageSummary(), evidence.sourceId(), evidence.document(),
                        evidence.year(), evidence.sourceVersion(), evidence.locator()))) {
                    passages.add(new Passage(result.edgeId(), index));
                }
            }
        }
        return passages;
    }

    private List<ConnectedCause> connectedCauses(List<EdgeEvaluationResult> supporting, Subject partner,
            AssessmentResult assessment) {
        Set<String> supportingRecords = supporting.stream()
                .flatMap(result -> result.contributingInputs().stream()).map(ClinicalInput::id)
                .collect(Collectors.toSet());
        List<EdgeEvaluationResult> unsupported = inGraphOrder(assessment.traversal().traversedEdges().stream()
                .filter(traversed -> traversed.result().evaluatedSubject() == partner
                        && traversed.result().outcome() == EvaluationOutcome.UNSUPPORTED
                        && CauseCoverage.isSupportType(traversed.result().graphEdge())
                        && traversed.workItem().originalInputIds().stream().anyMatch(supportingRecords::contains))
                .map(traversed -> traversed.result()).toList(), graph.edges());
        return coverage.causes().stream()
                .filter(cause -> !coverage.canEvaluate(cause.id(), partner))
                .map(cause -> new ConnectedCause(cause, unsupported.stream()
                        .filter(result -> result.graphEdge().target().equals(cause.id())).toList()))
                .filter(connected -> !connected.relationships().isEmpty()).toList();
    }

    /** Keeps only results of the given relationships. */
    private static List<EdgeEvaluationResult> inGraphOrder(List<EdgeEvaluationResult> results,
            List<GraphEdge> relationships) {
        return relationships.stream().flatMap(edge -> results.stream()
                .filter(result -> result.edgeId().equals(edge.id()))).toList();
    }
}
