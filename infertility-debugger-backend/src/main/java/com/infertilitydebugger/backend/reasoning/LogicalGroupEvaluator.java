package com.infertilitydebugger.backend.reasoning;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Stream;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.CountRule;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy.GroupAgeRule;

/**
 * Evaluates the logical groups of the graph for one partner (Graph Evaluation Semantics Section 7). It knows
 * no group, cause or age limit: these come from the graph and the eligibility policy.
 */
public final class LogicalGroupEvaluator {
    /**
     * What a group needs beyond the results of its relationships.
     *
     * @param groups all groups by identifier, for groups that are members
     * @param unreachedOutcomes the outcome of a relationship that was not reached, where it is known. Every
     *        other relationship that was not reached is open.
     * @param ageRules the count rules by age, by group identifier
     * @param partnerInputs the records of the evaluated partner only
     */
    public record Context(Map<String, KnowledgeGraph.LogicalGroup> groups,
            Map<String, EvaluationOutcome> unreachedOutcomes, Map<String, GroupAgeRule> ageRules,
            List<ClinicalInput> partnerInputs) {
        public Context {
            groups = Map.copyOf(groups);
            unreachedOutcomes = Map.copyOf(unreachedOutcomes);
            ageRules = Map.copyOf(ageRules);
            partnerInputs = List.copyOf(partnerInputs);
        }
    }

    /**
     * @param edgeResult the result of a relationship, or {@code null} if it was not reached or is a group
     * @param groupResult the result of a group that is a member, otherwise {@code null}
     */
    public record MemberEvaluation(
            KnowledgeGraph.MemberReference memberReference,
            EdgeEvaluationResult edgeResult,
            LogicalGroupEvaluationResult groupResult,
            EvaluationOutcome memberOutcome) {
        public MemberEvaluation {
            Objects.requireNonNull(memberReference);
            Objects.requireNonNull(memberOutcome);
        }

        private Stream<EdgeEvaluationResult> reached() {
            return groupResult != null ? groupResult.countedEdgeResults().stream()
                    : Stream.ofNullable(edgeResult);
        }
    }

    public enum AgeGroup { ADULT, ADOLESCENT, NOT_ESTABLISHED }

    /**
     * The state of a counted criterion. The numbers describe the criterion only, never a rank or likelihood.
     *
     * @param requiredCount {@code null} if the age that decides it is not established
     * @param notCounted members that do not count at the recorded age, whatever their outcome
     * @param ageGroup {@code null} for a group without an age rule
     */
    public record Criterion(Integer requiredCount, List<String> present, List<String> open, List<String> absent,
            List<String> cannotCount, List<String> notCounted, AgeGroup ageGroup, List<String> ageInputIds,
            BigDecimal adultMinimumAge) {
        public Criterion {
            present = List.copyOf(present);
            open = List.copyOf(open);
            absent = List.copyOf(absent);
            cannotCount = List.copyOf(cannotCount);
            notCounted = List.copyOf(notCounted);
            ageInputIds = List.copyOf(ageInputIds);
        }
    }

    /** @param criterion the state of a counted group, otherwise {@code null} */
    public record LogicalGroupEvaluationResult(
            String groupId,
            String targetNodeId,
            KnowledgeGraph.GroupOperator operator,
            String description,
            List<KnowledgeGraph.EvidenceReference> evidence,
            List<MemberEvaluation> memberEvaluations,
            EvaluationOutcome outcome,
            Criterion criterion) {
        public LogicalGroupEvaluationResult {
            Objects.requireNonNull(groupId);
            Objects.requireNonNull(targetNodeId);
            Objects.requireNonNull(operator);
            Objects.requireNonNull(description);
            evidence = List.copyOf(Objects.requireNonNull(evidence));
            memberEvaluations = List.copyOf(Objects.requireNonNull(memberEvaluations));
            Objects.requireNonNull(outcome);
        }

        /** The reached relationships of this group and its member groups, without members that do not count. */
        public List<EdgeEvaluationResult> countedEdgeResults() {
            return memberEvaluations.stream()
                    .filter(member -> criterion == null
                            || !criterion.notCounted().contains(member.memberReference().refId()))
                    .flatMap(MemberEvaluation::reached).toList();
        }

        /** Every reached relationship of this group and its member groups, also of members that do not count. */
        public List<EdgeEvaluationResult> reachedEdgeResults() {
            return memberEvaluations.stream().flatMap(member -> member.groupResult() != null
                    ? member.groupResult().reachedEdgeResults().stream()
                    : Stream.ofNullable(member.edgeResult())).toList();
        }

        /** The satisfied relationships behind the present members, without those of a member group that is not met. */
        public List<EdgeEvaluationResult> presentEdgeResults() {
            return memberEvaluations.stream()
                    .filter(member -> member.memberOutcome() == EvaluationOutcome.SATISFIED && (criterion == null
                            || !criterion.notCounted().contains(member.memberReference().refId())))
                    .flatMap(member -> member.groupResult() != null
                            ? member.groupResult().presentEdgeResults().stream()
                            : Stream.ofNullable(member.edgeResult())).toList();
        }
    }

    public EvaluationOutcome evaluateOr(List<EvaluationOutcome> members) {
        Objects.requireNonNull(members);
        if (members.isEmpty()) return EvaluationOutcome.UNSUPPORTED;
        if (members.stream().anyMatch(outcome -> outcome == EvaluationOutcome.SATISFIED)) {
            return EvaluationOutcome.SATISFIED;
        }
        if (members.stream().anyMatch(outcome -> outcome == EvaluationOutcome.UNSUPPORTED)) {
            return EvaluationOutcome.UNSUPPORTED;
        }
        if (members.stream().anyMatch(outcome -> outcome == EvaluationOutcome.INDETERMINATE)) {
            return EvaluationOutcome.INDETERMINATE;
        }
        if (members.stream().allMatch(outcome -> outcome == EvaluationOutcome.NOT_EVALUABLE)) {
            return EvaluationOutcome.NOT_EVALUABLE;
        }
        return EvaluationOutcome.NOT_SATISFIED;
    }

    /** Each member counts once. The required number is the criterion of the cited source, not a score. */
    public EvaluationOutcome evaluateAtLeast(Integer requiredCount, List<EvaluationOutcome> members) {
        Objects.requireNonNull(members);
        if (requiredCount == null || requiredCount < 1 || requiredCount > members.size()) {
            return EvaluationOutcome.UNSUPPORTED;
        }
        long present = members.stream().filter(outcome -> standing(outcome) == Standing.PRESENT).count();
        long open = members.stream().filter(outcome -> standing(outcome) == Standing.OPEN).count();
        long cannotCount = members.stream().filter(outcome -> standing(outcome) == Standing.CANNOT_COUNT).count();
        if (present >= requiredCount) return EvaluationOutcome.SATISFIED;
        if (present + open >= requiredCount) return EvaluationOutcome.INDETERMINATE;
        if (present + open + cannotCount >= requiredCount) return EvaluationOutcome.NOT_EVALUABLE;
        return EvaluationOutcome.NOT_SATISFIED;
    }

    private enum Standing { PRESENT, OPEN, ABSENT, CANNOT_COUNT }

    private static Standing standing(EvaluationOutcome outcome) {
        return switch (outcome) {
            case SATISFIED -> Standing.PRESENT;
            case NOT_SATISFIED -> Standing.ABSENT;
            case NOT_EVALUABLE -> Standing.CANNOT_COUNT;
            case INDETERMINATE, UNSUPPORTED -> Standing.OPEN;
        };
    }

    /** Combines the outcomes of an OR group of relationships. Other groups need {@link #evaluateWithProvenance}. */
    public EvaluationOutcome evaluate(KnowledgeGraph.LogicalGroup group,
            Map<String, EvaluationOutcome> edgeOutcomes) {
        Objects.requireNonNull(group);
        Objects.requireNonNull(edgeOutcomes);
        if (group.operator() != KnowledgeGraph.GroupOperator.OR || !group.members().stream()
                .allMatch(KnowledgeGraph.EdgeMemberReference.class::isInstance)) {
            return EvaluationOutcome.UNSUPPORTED;
        }
        return evaluateOr(group.members().stream().map(member ->
                edgeOutcomes.getOrDefault(member.refId(), EvaluationOutcome.INDETERMINATE)).toList());
    }

    /** Keeps the complete result of every member. A member group is evaluated first, for the same partner. */
    public LogicalGroupEvaluationResult evaluateWithProvenance(KnowledgeGraph.LogicalGroup group,
            Map<String, EdgeEvaluationResult> edgeResults, Context context) {
        Objects.requireNonNull(group);
        Objects.requireNonNull(edgeResults);
        Objects.requireNonNull(context);
        List<MemberEvaluation> members = group.members().stream()
                .map(member -> member(member, edgeResults, context)).toList();
        return switch (group.operator()) {
            case OR -> result(group, members, evaluateOr(outcomes(members)), null);
            case AT_LEAST -> evaluateCounted(group, members, context);
            default -> result(group, members, EvaluationOutcome.UNSUPPORTED, null);
        };
    }

    private MemberEvaluation member(KnowledgeGraph.MemberReference member,
            Map<String, EdgeEvaluationResult> edgeResults, Context context) {
        if (member instanceof KnowledgeGraph.EdgeMemberReference(String edgeId)) {
            EdgeEvaluationResult result = edgeResults.get(edgeId);
            return new MemberEvaluation(member, result, null, result != null ? result.outcome()
                    : context.unreachedOutcomes().getOrDefault(edgeId, EvaluationOutcome.INDETERMINATE));
        }
        KnowledgeGraph.LogicalGroup nested = context.groups().get(member.refId());
        if (nested == null) return new MemberEvaluation(member, null, null, EvaluationOutcome.UNSUPPORTED);
        LogicalGroupEvaluationResult result = evaluateWithProvenance(nested, edgeResults, context);
        return new MemberEvaluation(member, null, result, result.outcome());
    }

    private LogicalGroupEvaluationResult evaluateCounted(KnowledgeGraph.LogicalGroup group,
            List<MemberEvaluation> members, Context context) {
        GroupAgeRule rule = context.ageRules().get(group.id());
        if (rule == null) {
            return result(group, members, evaluateAtLeast(group.requiredCount(), outcomes(members)),
                    criterion(members, group.requiredCount(), members, null, List.of(), null));
        }
        List<ClinicalInput> ages = context.partnerInputs().stream()
                .filter(input -> input.concept().equals(rule.inputKey())).toList();
        List<String> ageInputIds = ages.stream().map(ClinicalInput::id).toList();
        BigDecimal age = usableAge(ages, rule);
        if (age == null) {
            // Only what both rules agree on is known, and a met criterion is never stated without the age.
            EvaluationOutcome adult = evaluateAtLeast(rule.adult(), members);
            EvaluationOutcome outcome = adult == evaluateAtLeast(rule.belowMinimumAge(), members)
                    && adult != EvaluationOutcome.SATISFIED ? adult : EvaluationOutcome.INDETERMINATE;
            return result(group, members, outcome, criterion(members, null,
                    Stream.concat(counted(rule.adult(), members).stream(),
                            counted(rule.belowMinimumAge(), members).stream()).distinct().toList(),
                    AgeGroup.NOT_ESTABLISHED, ageInputIds, rule.adultMinimumAge()));
        }
        boolean isAdult = age.compareTo(rule.adultMinimumAge()) >= 0;
        CountRule count = isAdult ? rule.adult() : rule.belowMinimumAge();
        return result(group, members, evaluateAtLeast(count, members),
                criterion(members, count.requiredCount(), counted(count, members),
                        isAdult ? AgeGroup.ADULT : AgeGroup.ADOLESCENT, ageInputIds, rule.adultMinimumAge()));
    }

    /** Clinical Input Model Section 6.6: one record of the same partner with one number of years above 0. */
    private static BigDecimal usableAge(List<ClinicalInput> ages, GroupAgeRule rule) {
        if (ages.size() != 1 || ages.getFirst().state() != InformationState.POSITIVE) return null;
        ClinicalInput age = ages.getFirst();
        if (age.unit() != null && !age.unit().isBlank() && !age.unit().strip().equals(rule.unit())) return null;
        BigDecimal years = RangeComparison.decimal(age.value());
        return years == null || years.signum() <= 0 ? null : years;
    }

    private EvaluationOutcome evaluateAtLeast(CountRule rule, List<MemberEvaluation> members) {
        return evaluateAtLeast(rule.requiredCount(), outcomes(counted(rule, members)));
    }

    private static List<MemberEvaluation> counted(CountRule rule, List<MemberEvaluation> members) {
        return members.stream().filter(member -> rule.countedMembers().contains(member.memberReference().refId()))
                .toList();
    }

    private static Criterion criterion(List<MemberEvaluation> members, Integer requiredCount,
            List<MemberEvaluation> counted, AgeGroup ageGroup, List<String> ageInputIds, BigDecimal minimumAge) {
        Function<Standing, List<String>> ids = standing -> members.stream()
                .filter(member -> counted.contains(member) && standing(member.memberOutcome()) == standing)
                .map(member -> member.memberReference().refId()).toList();
        return new Criterion(requiredCount, ids.apply(Standing.PRESENT), ids.apply(Standing.OPEN),
                ids.apply(Standing.ABSENT), ids.apply(Standing.CANNOT_COUNT),
                members.stream().filter(member -> !counted.contains(member))
                        .map(member -> member.memberReference().refId()).toList(),
                ageGroup, ageInputIds, minimumAge);
    }

    private static List<EvaluationOutcome> outcomes(List<MemberEvaluation> members) {
        return members.stream().map(MemberEvaluation::memberOutcome).toList();
    }

    private static LogicalGroupEvaluationResult result(KnowledgeGraph.LogicalGroup group,
            List<MemberEvaluation> members, EvaluationOutcome outcome, Criterion criterion) {
        return new LogicalGroupEvaluationResult(group.id(), group.targetNode(), group.operator(),
                group.description(), group.evidence(), members, outcome, criterion);
    }
}
