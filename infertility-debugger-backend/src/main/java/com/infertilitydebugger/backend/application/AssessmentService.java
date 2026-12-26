package com.infertilitydebugger.backend.application;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.application.AssessmentResult.LaboratoryComparison;
import com.infertilitydebugger.backend.application.AssessmentResult.NotFittingResult;
import com.infertilitydebugger.backend.application.AssessmentResult.PartnerGroupResult;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget.Basis;
import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.ClinicalInputValidator;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleValidator;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Discovery;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Question;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidatePresentation;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RangeComparison;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;
import com.infertilitydebugger.backend.traversal.TraversalResult;
import com.infertilitydebugger.backend.traversal.TraversedEdge;

/** Runs the existing reasoning components in the approved order. Holds no case state. */
public final class AssessmentService {
    private static final List<Subject> PARTNERS = List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO);

    private final KnowledgeGraph graph;
    private final MappingRegistry mapping;
    private final RelationshipEligibilityPolicy policy;
    private final GraphTraversalEngine traversalEngine;
    private final RelationshipEvaluator relationships;
    private final LogicalGroupEvaluator groupEvaluator;
    private final CandidateAggregator candidateAggregator;
    private final InvestigationTargetMappingCatalog investigationCatalog;
    private final InvestigationStatusCalculator statusCalculator;
    private final InvestigationDiscoveryService discoveryService;
    private final ExplanationBuilder explanationBuilder;
    private final ClinicalInputValidator inputValidator = new ClinicalInputValidator();
    private final InvestigationLifecycleValidator lifecycleValidator = new InvestigationLifecycleValidator();

    public AssessmentService(KnowledgeGraph graph, MappingRegistry mapping,
            RelationshipEligibilityPolicy policy, GraphTraversalEngine traversalEngine,
            RelationshipEvaluator relationships, LogicalGroupEvaluator groupEvaluator,
            CandidateAggregator candidateAggregator, InvestigationTargetMappingCatalog investigationCatalog,
            InvestigationStatusCalculator statusCalculator, InvestigationDiscoveryService discoveryService,
            ExplanationBuilder explanationBuilder) {
        this.graph = Objects.requireNonNull(graph);
        this.mapping = Objects.requireNonNull(mapping);
        this.policy = Objects.requireNonNull(policy);
        this.traversalEngine = Objects.requireNonNull(traversalEngine);
        this.relationships = Objects.requireNonNull(relationships);
        this.groupEvaluator = Objects.requireNonNull(groupEvaluator);
        this.candidateAggregator = Objects.requireNonNull(candidateAggregator);
        this.investigationCatalog = Objects.requireNonNull(investigationCatalog);
        this.statusCalculator = Objects.requireNonNull(statusCalculator);
        this.discoveryService = Objects.requireNonNull(discoveryService);
        this.explanationBuilder = Objects.requireNonNull(explanationBuilder);
    }

    /** Evaluates the case and explains the result. */
    public AssessmentExplanation assess(ClinicalCase clinicalCase) {
        return explanationBuilder.build(evaluate(clinicalCase));
    }

    /**
     * @throws IllegalArgumentException if any investigation record has contradictory lifecycle facts,
     *         whether or not its input key is mapped; nothing is evaluated in that case
     */
    public AssessmentResult evaluate(ClinicalCase clinicalCase) {
        rejectContradictoryInvestigationRecords(clinicalCase);
        return evaluate(clinicalCase, traversalEngine.traverse(clinicalCase));
    }

    AssessmentResult evaluate(ClinicalCase clinicalCase, TraversalResult traversal) {
        List<PartnerGroupResult> groups = evaluateGroups(clinicalCase, traversal);
        var differential = candidateAggregator.aggregate(traversal.evaluatedEdges(),
                groups.stream().map(PartnerGroupResult::result).toList());
        Map<Question, TargetTrace> open = openQuestions(clinicalCase, traversal, groups, differential);
        Discovery discovery = discoveryService.discover(List.copyOf(open.keySet()), clinicalCase.allInputs());
        List<UnresolvedTarget> targets = open.entrySet().stream()
                .map(entry -> new UnresolvedTarget(entry.getKey().targetId(), entry.getKey().subject(),
                        entry.getValue().bases(), !discovery.notEvaluable().contains(entry.getKey()),
                        List.copyOf(entry.getValue().inputIds()), List.copyOf(entry.getValue().edgeIds())))
                .toList();
        return new AssessmentResult(clinicalCase, inputValidator.validate(clinicalCase), traversal,
                groups, differential, targets, discovery, statusCalculator.conflicts(clinicalCase.allInputs()),
                notFitting(clinicalCase, differential), rangeComparisons(clinicalCase, traversal));
    }

    /** Amendment of 2026-12-26, Section 6.1. Only beside a cause that the same partner's records support. */
    private List<NotFittingResult> notFitting(ClinicalCase clinicalCase,
            CandidateAggregator.CandidateDifferential differential) {
        List<NotFittingResult> results = new ArrayList<>();
        for (CandidatePresentation candidate : differential.group1()) {
            for (Subject partner : PARTNERS) {
                if (candidate.supportTraces().stream().noneMatch(trace -> trace.subject() == partner)) continue;
                for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
                    if (!edge.target().equals(candidate.candidateNodeId()) || !CauseCoverage.isSupportType(edge)) {
                        continue;
                    }
                    List<ClinicalInput> inputs = relationships.notMeeting(edge, partner, clinicalCase);
                    if (!inputs.isEmpty()) {
                        results.add(new NotFittingResult(candidate.candidateNodeId(), partner, edge.id(),
                                inputs.stream().map(ClinicalInput::id).toList()));
                    }
                }
            }
        }
        return results;
    }

    /** Laboratory results are the records whose input key belongs to the {@code lab.} area of the input model. */
    private static List<LaboratoryComparison> rangeComparisons(ClinicalCase clinicalCase,
            TraversalResult traversal) {
        return clinicalCase.allInputs().stream().filter(input -> input.concept().startsWith("lab."))
                .map(RangeComparison::of)
                .map(comparison -> new LaboratoryComparison(comparison, traversal.evaluatedEdges().stream()
                        .anyMatch(edge -> edge.rangeComparisons().contains(comparison))))
                .toList();
    }

    /**
     * Contradictory lifecycle facts of one record. A record without a lifecycle is recognized as an
     * investigation by its approved mapping, which only matters for the NOT_APPLICABLE state.
     */
    public List<InvestigationLifecycleValidator.Violation> lifecycleViolations(ClinicalInput input) {
        boolean investigationConcept = input.investigationLifecycle() == null
                && input.state() == InformationState.NOT_APPLICABLE
                && mapping.lookupGraphNodes(input).graphNodeTargets().stream()
                        .anyMatch(this::isInvestigationNode);
        return lifecycleValidator.validate(input, investigationConcept);
    }

    private boolean isInvestigationNode(String nodeId) {
        return graph.nodes().stream().anyMatch(node -> node.id().equals(nodeId)
                && node.type() == KnowledgeGraph.NodeType.INVESTIGATION);
    }

    private void rejectContradictoryInvestigationRecords(ClinicalCase clinicalCase) {
        List<String> errors = new ArrayList<>();
        for (ClinicalInput input : clinicalCase.allInputs()) {
            for (InvestigationLifecycleValidator.Violation violation : lifecycleViolations(input)) {
                errors.add("input '" + input.id() + "': " + violation.message());
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalArgumentException("Invalid investigation records: " + String.join("; ", errors));
        }
    }

    /** Evaluates a group for a partner only when a member edge that applies to that partner was reached. */
    private List<PartnerGroupResult> evaluateGroups(ClinicalCase clinicalCase, TraversalResult traversal) {
        Map<String, KnowledgeGraph.LogicalGroup> groups = graph.logicalGroups().stream()
                .collect(Collectors.toMap(KnowledgeGraph.LogicalGroup::id, Function.identity()));
        Map<String, RelationshipEligibilityPolicy.GroupAgeRule> ageRules = groups.keySet().stream()
                .flatMap(id -> policy.ageRule(id).stream()).collect(Collectors.toMap(
                        RelationshipEligibilityPolicy.GroupAgeRule::groupId, Function.identity()));
        List<PartnerGroupResult> results = new ArrayList<>();
        for (Subject partner : PARTNERS) {
            LogicalGroupEvaluator.Context context = new LogicalGroupEvaluator.Context(groups,
                    unreachedOutcomes(partner, traversal), ageRules, clinicalCase.allInputs().stream()
                            .filter(input -> input.attribution().subject() == partner).toList());
            for (KnowledgeGraph.LogicalGroup group : graph.logicalGroups()) {
                for (Map<String, EdgeEvaluationResult> members : memberResults(memberEdges(group, groups),
                        partner, traversal)) {
                    results.add(new PartnerGroupResult(partner,
                            groupEvaluator.evaluateWithProvenance(group, members, context)));
                }
            }
        }
        return results;
    }

    /** The relationships of a group and of the groups inside it. */
    private static Set<String> memberEdges(KnowledgeGraph.LogicalGroup group,
            Map<String, KnowledgeGraph.LogicalGroup> groups) {
        Set<String> edgeIds = new LinkedHashSet<>();
        for (KnowledgeGraph.MemberReference member : group.members()) {
            if (member instanceof KnowledgeGraph.EdgeMemberReference(String edgeId)) edgeIds.add(edgeId);
            else edgeIds.addAll(memberEdges(groups.get(member.refId()), groups));
        }
        return edgeIds;
    }

    /**
     * Graph Evaluation Semantics Section 7.2: a relationship that was not reached is open, except where its
     * source is a finding that only the application derives and every way to derive it was evaluated as Not
     * satisfied. A relationship that does not apply to the partner cannot count.
     */
    private Map<String, EvaluationOutcome> unreachedOutcomes(Subject partner, TraversalResult traversal) {
        Map<String, EvaluationOutcome> outcomes = new HashMap<>();
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            if (!policy.appliesTo(edge.id(), partner)) {
                outcomes.put(edge.id(), EvaluationOutcome.NOT_EVALUABLE);
                continue;
            }
            List<KnowledgeGraph.GraphEdge> derivations = graph.edges().stream()
                    .filter(candidate -> candidate.target().equals(edge.source())
                            && candidate.targetDerivation() != null && candidate.targetDerivation().isObject()).toList();
            if (!derivations.isEmpty() && !mapping.hasInput(edge.source()) && derivations.stream()
                    .allMatch(derivation -> notSatisfied(derivation.id(), partner, traversal))) {
                outcomes.put(edge.id(), EvaluationOutcome.NOT_SATISFIED);
            }
        }
        return outcomes;
    }

    private static boolean notSatisfied(String edgeId, Subject partner, TraversalResult traversal) {
        List<EdgeEvaluationResult> results = traversal.evaluatedEdges().stream()
                .filter(result -> result.edgeId().equals(edgeId) && result.evaluatedSubject() == partner).toList();
        return !results.isEmpty()
                && results.stream().allMatch(result -> result.outcome() == EvaluationOutcome.NOT_SATISFIED);
    }

    /** Keeps distinct paths to one member apart by evaluating each combination separately. */
    private List<Map<String, EdgeEvaluationResult>> memberResults(Set<String> memberEdges,
            Subject partner, TraversalResult traversal) {
        List<Map<String, EdgeEvaluationResult>> combinations = List.of(Map.of());
        for (String edgeId : memberEdges) {
            if (!policy.appliesTo(edgeId, partner)) continue;
            List<EdgeEvaluationResult> reached = traversal.evaluatedEdges().stream()
                    .filter(edge -> edge.edgeId().equals(edgeId) && edge.evaluatedSubject() == partner)
                    .toList();
            if (reached.isEmpty()) continue;
            List<Map<String, EdgeEvaluationResult>> extended = new ArrayList<>();
            for (Map<String, EdgeEvaluationResult> combination : combinations) {
                for (EdgeEvaluationResult result : reached) {
                    Map<String, EdgeEvaluationResult> next = new HashMap<>(combination);
                    next.put(edgeId, result);
                    extended.add(next);
                }
            }
            combinations = extended;
        }
        return combinations.stream().filter(combination -> !combination.isEmpty()).toList();
    }

    /**
     * Approved rule: concepts targeted by an indeterminate relationship, plus ordinary Group 1 and
     * Group 2 candidates, each only for the partner whose own results made it relevant. A partner
     * evaluation rule can add a target that no finding made relevant. The order is partner, then concept.
     */
    private Map<Question, TargetTrace> openQuestions(ClinicalCase clinicalCase, TraversalResult traversal,
            List<PartnerGroupResult> groups, CandidateAggregator.CandidateDifferential differential) {
        Map<Question, TargetTrace> traces = new TreeMap<>(Comparator.comparing(Question::subject)
                .thenComparing(Question::targetId));
        for (TraversedEdge traversed : traversal.traversedEdges()) {
            if (traversed.result().outcome() == EvaluationOutcome.INDETERMINATE
                    && traversed.result().graphEdge() != null) {
                add(traces, traversed.result().graphEdge().target(), Basis.INDETERMINATE_RELATIONSHIP, traversed);
            }
        }
        addCandidates(traces, differential.group1(), Basis.GROUP_1_CANDIDATE,
                EvaluationOutcome.SATISFIED, traversal, groups);
        addCandidates(traces, differential.group2(), Basis.GROUP_2_CANDIDATE,
                EvaluationOutcome.INDETERMINATE, traversal, groups);
        addPartnerEvaluations(traces, clinicalCase);
        return traces;
    }

    private static void addCandidates(Map<Question, TargetTrace> traces,
            List<CandidatePresentation> candidates, Basis basis, EvaluationOutcome placingOutcome,
            TraversalResult traversal, List<PartnerGroupResult> groups) {
        for (CandidatePresentation candidate : candidates) {
            if (candidate.d7_4Presentation() != CandidateAggregator.D7_4Presentation.ORDINARY) continue;
            String nodeId = candidate.candidateNodeId();
            for (TraversedEdge traversed : traversal.traversedEdges()) {
                EdgeEvaluationResult result = traversed.result();
                boolean placedByEdge = basis == Basis.GROUP_1_CANDIDATE
                        ? candidate.supportTraces().stream().anyMatch(trace ->
                                result.edgeId().equals(trace.edgeId())
                                        && result.evaluatedSubject() == trace.subject())
                        : result.graphEdge() != null && result.graphEdge().target().equals(nodeId);
                boolean placedByGroup = groups.stream()
                        .filter(group -> group.subject() == result.evaluatedSubject()
                                && group.result().targetNodeId().equals(nodeId)
                                && group.result().outcome() == placingOutcome)
                        .flatMap(group -> placingResults(group.result()).stream())
                        .anyMatch(member -> member == result);
                boolean placedByConsideration = basis == Basis.GROUP_2_CANDIDATE
                        && result.outcome() == EvaluationOutcome.SATISFIED
                        && candidate.considerationTraces().stream().anyMatch(trace ->
                                result.edgeId().equals(trace.edgeId())
                                        && result.evaluatedSubject() == trace.subject());
                if (placedByEdge && result.outcome() == placingOutcome || placedByGroup || placedByConsideration) {
                    add(traces, nodeId, basis, traversed);
                }
            }
        }
    }

    /** A question reached only through records that do not count is still open and keeps those records. */
    private static List<EdgeEvaluationResult> placingResults(
            LogicalGroupEvaluator.LogicalGroupEvaluationResult group) {
        List<EdgeEvaluationResult> counted = group.countedEdgeResults();
        return counted.isEmpty() ? group.reachedEdgeResults() : counted;
    }

    /**
     * Next-Step Prioritization Section 3.0. Applies only to a partner the relationship is eligible for and
     * the case itself names on a record of that investigation. The records taken together stop the rule when
     * their status is Performed or Not applicable; contradictory records do not.
     */
    private void addPartnerEvaluations(Map<Question, TargetTrace> traces, ClinicalCase clinicalCase) {
        for (InvestigationTargetMappingCatalog.Entry entry : investigationCatalog.entries()) {
            if (entry.partnerEvaluationRule() == null || !entry.discoveryApproved()) continue;
            List<String> context = clinicalCase.coupleContext().inputs().stream()
                    .filter(input -> input.attribution().subject() == Subject.COUPLE
                            && input.state() == InformationState.POSITIVE
                            && input.concept().equals(entry.partnerEvaluationRule().requiredCoupleInput()))
                    .map(ClinicalInput::id).toList();
            if (context.isEmpty()) continue;
            for (Subject partner : PARTNERS) {
                if (!policy.appliesTo(entry.edgeId(), partner)) continue;
                List<ClinicalInput> records = statusCalculator.records(entry.investigationId(), partner,
                        clinicalCase.allInputs());
                if (records.isEmpty()) continue;
                Status status = statusCalculator.status(entry, partner, clinicalCase.allInputs()).status();
                if (status == Status.PERFORMED || status == Status.NOT_APPLICABLE) continue;
                TargetTrace trace = traces.computeIfAbsent(new Question(entry.targetId(), partner), key ->
                        new TargetTrace(EnumSet.noneOf(Basis.class), new TreeSet<>(), new TreeSet<>()));
                trace.bases().add(Basis.PARTNER_EVALUATION);
                trace.inputIds().addAll(context);
                records.forEach(input -> trace.inputIds().add(input.id()));
            }
        }
    }

    private static void add(Map<Question, TargetTrace> traces, String nodeId, Basis basis,
            TraversedEdge traversed) {
        Subject subject = traversed.result().evaluatedSubject();
        if (!PARTNERS.contains(subject)) return;
        TargetTrace trace = traces.computeIfAbsent(new Question(nodeId, subject), key ->
                new TargetTrace(EnumSet.noneOf(Basis.class), new TreeSet<>(), new TreeSet<>()));
        trace.bases().add(basis);
        trace.inputIds().addAll(traversed.workItem().originalInputIds());
        trace.edgeIds().addAll(traversed.workItem().edgePath());
        trace.edgeIds().add(traversed.result().edgeId());
    }

    private record TargetTrace(Set<Basis> bases, Set<String> inputIds, Set<String> edgeIds) {
    }
}
