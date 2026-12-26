package com.infertilitydebugger.backend.application;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.InputValidationResult;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Discovery;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.RecordConflict;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RangeComparison;
import com.infertilitydebugger.backend.traversal.TraversalResult;

/**
 * Unmodified results of each reasoning component for one case.
 *
 * @param recordConflicts contradictory investigation records, whether or not a question is open
 * @param notFitting recorded results beside a supported cause whose conditions they do not meet. They change
 *        nothing and are not evidence against it.
 * @param rangeComparisons one entry for each laboratory result, beside the record and never part of it
 */
public record AssessmentResult(
        ClinicalCase clinicalCase,
        InputValidationResult validation,
        TraversalResult traversal,
        List<PartnerGroupResult> groupResults,
        CandidateAggregator.CandidateDifferential differential,
        List<UnresolvedTarget> unresolvedTargets,
        Discovery investigations,
        List<RecordConflict> recordConflicts,
        List<NotFittingResult> notFitting,
        List<LaboratoryComparison> rangeComparisons) {

    public AssessmentResult {
        Objects.requireNonNull(clinicalCase);
        Objects.requireNonNull(validation);
        Objects.requireNonNull(traversal);
        groupResults = List.copyOf(groupResults);
        Objects.requireNonNull(differential);
        unresolvedTargets = List.copyOf(unresolvedTargets);
        Objects.requireNonNull(investigations);
        recordConflicts = List.copyOf(recordConflicts);
        notFitting = List.copyOf(notFitting);
        rangeComparisons = List.copyOf(rangeComparisons);
    }

    public record NotFittingResult(String candidateNodeId, Subject subject, String edgeId, List<String> inputIds) {
        public NotFittingResult {
            Objects.requireNonNull(candidateNodeId);
            Objects.requireNonNull(subject);
            Objects.requireNonNull(edgeId);
            inputIds = List.copyOf(inputIds);
        }
    }

    /** @param usedInEvaluation whether a relationship used it because no classification was recorded */
    public record LaboratoryComparison(RangeComparison comparison, boolean usedInEvaluation) {
        public LaboratoryComparison {
            Objects.requireNonNull(comparison);
        }
    }

    /** A logical-group result evaluated only from this partner's edge results. */
    public record PartnerGroupResult(Subject subject,
            LogicalGroupEvaluator.LogicalGroupEvaluationResult result) {
        public PartnerGroupResult {
            Objects.requireNonNull(subject);
            Objects.requireNonNull(result);
        }
    }

    /**
     * One partner's unresolved target and why it is relevant.
     *
     * @param discoverable whether an approved investigation link exists for the target and partner. Without
     *        one the question is Not evaluable and takes no part in graph coverage.
     */
    public record UnresolvedTarget(String targetId, Subject subject, Set<Basis> bases, boolean discoverable,
            List<String> upstreamInputIds, List<String> upstreamEdgeIds) {
        public UnresolvedTarget {
            Objects.requireNonNull(targetId);
            Objects.requireNonNull(subject);
            bases = Set.copyOf(bases);
            upstreamInputIds = List.copyOf(upstreamInputIds);
            upstreamEdgeIds = List.copyOf(upstreamEdgeIds);
        }

        public enum Basis {
            INDETERMINATE_RELATIONSHIP,
            GROUP_1_CANDIDATE,
            GROUP_2_CANDIDATE,
            /** Both partners are being evaluated. No finding points to the target. */
            PARTNER_EVALUATION,
            /** The graph lists the target as a possible cause of an established result. It is not a candidate. */
            LISTED_CAUSE,
            /** The own condition of the relationship to an investigation of the target is satisfied. */
            RELATIONSHIP_CONDITION
        }
    }
}
