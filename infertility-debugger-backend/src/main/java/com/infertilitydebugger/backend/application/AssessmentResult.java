package com.infertilitydebugger.backend.application;

import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.InputValidationResult;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.traversal.TraversalResult;

/** Unmodified results of each reasoning component for one case. */
public record AssessmentResult(
        ClinicalCase clinicalCase,
        InputValidationResult validation,
        TraversalResult traversal,
        List<PartnerGroupResult> groupResults,
        CandidateAggregator.CandidateDifferential differential,
        List<UnresolvedTarget> unresolvedTargets,
        InvestigationDiscoveryCoverageService.Result investigations) {

    public AssessmentResult {
        Objects.requireNonNull(clinicalCase);
        Objects.requireNonNull(validation);
        Objects.requireNonNull(traversal);
        groupResults = List.copyOf(groupResults);
        Objects.requireNonNull(differential);
        unresolvedTargets = List.copyOf(unresolvedTargets);
        Objects.requireNonNull(investigations);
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
     * @param discoverable whether an approved investigation mapping exists for the target;
     *        only discoverable targets take part in graph coverage
     */
    public record UnresolvedTarget(InvestigationDiscoveryCoverageService.Target target,
            Set<Basis> bases, boolean discoverable) {
        public UnresolvedTarget {
            Objects.requireNonNull(target);
            bases = Set.copyOf(bases);
        }

        public enum Basis {
            INDETERMINATE_RELATIONSHIP,
            GROUP_1_CANDIDATE,
            GROUP_2_CANDIDATE,
            /** Both partners are being evaluated. No finding points to the target. */
            PARTNER_EVALUATION
        }
    }
}
