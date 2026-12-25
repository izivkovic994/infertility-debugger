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

/**
 * Collects the content of the Group 1 cards (Explainability Sections 3.6 and 3.7) from an evaluated case. It
 * evaluates nothing, and never changes a candidate, its group or its order.
 */
public final class CandidateCardBuilder {

    /** @param partners one entry for each partner whose own records support the candidate */
    public record CandidateCard(String candidateNodeId, List<PartnerCard> partners) {
        public CandidateCard {
            partners = List.copyOf(partners);
        }
    }

    /**
     * @param supporting every supporting result of this partner with its records and complete evidence, also
     *        when it counts through a logical group or its passage is shown for another relationship
     */
    public record PartnerCard(Subject subject, List<EdgeEvaluationResult> supporting, List<Passage> passages,
            List<ConnectedCause> connectedCauses) {
        public PartnerCard {
            supporting = List.copyOf(supporting);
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
                candidate.candidateNodeId(), List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO).stream()
                        .map(partner -> card(candidate, partner, assessment))
                        .filter(card -> !card.supporting().isEmpty()).toList())).toList();
    }

    private PartnerCard card(CandidatePresentation candidate, Subject partner, AssessmentResult assessment) {
        // Read from the results: the support list names a logical group instead of its member relationships.
        List<EdgeEvaluationResult> supporting = inGraphOrder(candidate.secondaryEdgeResults().stream()
                .filter(result -> result.evaluatedSubject() == partner
                        && result.outcome() == EvaluationOutcome.SATISFIED)
                .toList(), coverage.supportingRelationships());
        return new PartnerCard(partner, supporting, passages(supporting),
                connectedCauses(supporting, partner, assessment));
    }

    /** An identical passage with the same citation is given once, for the first relationship in graph order. */
    private List<Passage> passages(List<EdgeEvaluationResult> supporting) {
        List<Passage> passages = new ArrayList<>();
        Set<List<Object>> shown = new HashSet<>();
        for (EdgeEvaluationResult result : supporting) {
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
                .filter(cause -> !coverage.canFindSupport(cause.id(), partner))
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
