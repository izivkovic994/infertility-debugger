package com.infertilitydebugger.backend.reasoning;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;

/** Immutable in-memory view of the owner-approved V1 eligibility policy. */
public final class RelationshipEligibilityPolicy {
    public record EdgePolicy(String edgeId, String sourceNodeId, String targetNodeId,
            String evaluationScope, EdgeEligibilityDisposition disposition,
            Set<Subject> eligiblePartners, List<String> eligibleAttributionCombinations, String coupleTargetStatus) {
        public EdgePolicy {
            Objects.requireNonNull(edgeId);
            Objects.requireNonNull(sourceNodeId);
            Objects.requireNonNull(targetNodeId);
            Objects.requireNonNull(evaluationScope);
            Objects.requireNonNull(disposition);
            eligiblePartners = Set.copyOf(eligiblePartners);
            eligibleAttributionCombinations = List.copyOf(eligibleAttributionCombinations);
        }
    }

    private final Map<String, EdgePolicy> edges;

    public RelationshipEligibilityPolicy(List<EdgePolicy> edges) {
        Objects.requireNonNull(edges);
        this.edges = edges.stream().collect(Collectors.toUnmodifiableMap(EdgePolicy::edgeId, Function.identity()));
    }

    public EdgePolicy forEdge(String edgeId) {
        return edges.get(Objects.requireNonNull(edgeId));
    }

    /**
     * Whether the relationship may concern this subject at all. Only a partner can be excluded; couple
     * and unresolved subjects are handled by the evaluation scope. An unknown edge concerns nobody.
     */
    public boolean appliesTo(String edgeId, Subject subject) {
        EdgePolicy policy = edges.get(edgeId);
        if (policy == null) return false;
        return subject != Subject.PARTNER_ONE && subject != Subject.PARTNER_TWO
                || policy.eligiblePartners().contains(subject);
    }

    public boolean permits(EdgePolicy policy, Subject subject) {
        if (policy == null || subject == null) return false;
        return switch (policy.disposition()) {
            case ELIGIBLE_PERSON -> policy.evaluationScope().equals("PERSON")
                    && policy.eligiblePartners().contains(subject);
            case ELIGIBLE_COUPLE -> policy.evaluationScope().equals("COUPLE") && subject == Subject.COUPLE;
            case STRUCTURAL_ONLY, UNRESOLVED -> false;
        };
    }

    public boolean permitsInput(EdgePolicy policy, Subject inputSubject, Subject evaluatedSubject) {
        if (policy == null || inputSubject == null || evaluatedSubject == null) return false;
        String combination = switch (policy.disposition()) {
            case ELIGIBLE_PERSON -> inputSubject == Subject.PARTNER_ONE && evaluatedSubject == Subject.PARTNER_ONE
                    ? "PARTNER_ONE_TO_PARTNER_ONE"
                    : inputSubject == Subject.PARTNER_TWO && evaluatedSubject == Subject.PARTNER_TWO
                            ? "PARTNER_TWO_TO_PARTNER_TWO" : null;
            case ELIGIBLE_COUPLE -> evaluatedSubject != Subject.COUPLE ? null
                    : inputSubject == Subject.PARTNER_ONE ? "PARTNER_ONE_RESULT_RETAINED_TO_COUPLE_ASSESSMENT"
                            : inputSubject == Subject.PARTNER_TWO
                                    ? "PARTNER_TWO_RESULT_RETAINED_TO_COUPLE_ASSESSMENT" : null;
            case STRUCTURAL_ONLY, UNRESOLVED -> null;
        };
        return combination != null && policy.eligibleAttributionCombinations().contains(combination);
    }

    /** Returns only unresolved eligible-couple targets that authorize D7.4 presentation. */
    public List<EdgePolicy> unresolvedCoupleCandidatePolicies() {
        return edges.values().stream()
                .filter(policy -> policy.disposition() == EdgeEligibilityDisposition.ELIGIBLE_COUPLE)
                .filter(policy -> "UNRESOLVED_PENDING_SUFFICIENT_COMPLETION_SEMANTICS"
                        .equals(policy.coupleTargetStatus()))
                .sorted(java.util.Comparator.comparing(EdgePolicy::edgeId))
                .toList();
    }
}
