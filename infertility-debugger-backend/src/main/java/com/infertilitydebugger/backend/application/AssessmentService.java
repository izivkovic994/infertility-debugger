package com.infertilitydebugger.backend.application;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import com.infertilitydebugger.backend.application.AssessmentResult.PartnerGroupResult;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget.Basis;
import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.ClinicalInputValidator;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleValidator;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService.Target;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidatePresentation;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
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
    private final LogicalGroupEvaluator groupEvaluator;
    private final CandidateAggregator candidateAggregator;
    private final InvestigationTargetMappingCatalog investigationCatalog;
    private final InvestigationDiscoveryCoverageService investigationService;
    private final ExplanationBuilder explanationBuilder;
    private final ClinicalInputValidator inputValidator = new ClinicalInputValidator();
    private final InvestigationLifecycleValidator lifecycleValidator = new InvestigationLifecycleValidator();

    public AssessmentService(KnowledgeGraph graph, MappingRegistry mapping,
            RelationshipEligibilityPolicy policy, GraphTraversalEngine traversalEngine, LogicalGroupEvaluator groupEvaluator,
            CandidateAggregator candidateAggregator, InvestigationTargetMappingCatalog investigationCatalog,
            InvestigationDiscoveryCoverageService investigationService, ExplanationBuilder explanationBuilder) {
        this.graph = Objects.requireNonNull(graph);
        this.mapping = Objects.requireNonNull(mapping);
        this.policy = Objects.requireNonNull(policy);
        this.traversalEngine = Objects.requireNonNull(traversalEngine);
        this.groupEvaluator = Objects.requireNonNull(groupEvaluator);
        this.candidateAggregator = Objects.requireNonNull(candidateAggregator);
        this.investigationCatalog = Objects.requireNonNull(investigationCatalog);
        this.investigationService = Objects.requireNonNull(investigationService);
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
        List<PartnerGroupResult> groups = evaluateGroups(traversal);
        var differential = candidateAggregator.aggregate(traversal.evaluatedEdges(),
                groups.stream().map(PartnerGroupResult::result).toList());
        List<UnresolvedTarget> targets = unresolvedTargets(clinicalCase, traversal, groups, differential);
        var investigations = investigationService.evaluate(investigationInputs(clinicalCase),
                targets.stream().filter(UnresolvedTarget::discoverable).map(UnresolvedTarget::target).toList());
        return new AssessmentResult(clinicalCase, inputValidator.validate(clinicalCase), traversal,
                groups, differential, targets, investigations);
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
    private List<PartnerGroupResult> evaluateGroups(TraversalResult traversal) {
        List<PartnerGroupResult> results = new ArrayList<>();
        for (Subject partner : PARTNERS) {
            for (KnowledgeGraph.LogicalGroup group : graph.logicalGroups()) {
                for (Map<String, EdgeEvaluationResult> members : memberResults(group, partner, traversal)) {
                    results.add(new PartnerGroupResult(partner,
                            groupEvaluator.evaluateWithProvenance(group, members)));
                }
            }
        }
        return results;
    }

    /** Keeps distinct paths to one member apart by evaluating each combination separately. */
    private List<Map<String, EdgeEvaluationResult>> memberResults(KnowledgeGraph.LogicalGroup group,
            Subject partner, TraversalResult traversal) {
        List<Map<String, EdgeEvaluationResult>> combinations = List.of(Map.of());
        for (KnowledgeGraph.MemberReference member : group.members()) {
            if (!(member instanceof KnowledgeGraph.EdgeMemberReference(String edgeId))
                    || !policy.appliesTo(edgeId, partner)) continue;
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
     * evaluation rule can add a target that no finding made relevant.
     */
    private List<UnresolvedTarget> unresolvedTargets(ClinicalCase clinicalCase, TraversalResult traversal,
            List<PartnerGroupResult> groups, CandidateAggregator.CandidateDifferential differential) {
        Map<TargetKey, TargetTrace> traces = new LinkedHashMap<>();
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
        return traces.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(TargetKey::subject)
                        .thenComparing(TargetKey::nodeId)))
                .map(entry -> new UnresolvedTarget(
                        Target.unresolved(entry.getKey().nodeId(), entry.getKey().subject(),
                                List.copyOf(entry.getValue().inputIds()), List.copyOf(entry.getValue().edgeIds())),
                        entry.getValue().bases(), isDiscoverable(entry.getKey())))
                .toList();
    }

    private static void addCandidates(Map<TargetKey, TargetTrace> traces,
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
                        .flatMap(group -> group.result().memberEvaluations().stream())
                        .anyMatch(member -> member.edgeResult() == result);
                if (placedByEdge && result.outcome() == placingOutcome || placedByGroup) {
                    add(traces, nodeId, basis, traversed);
                }
            }
        }
    }

    /**
     * Applies only to a partner the relationship is eligible for and the case itself names on a record
     * of that investigation. Any record showing that it was done,
     * reported or not applicable for that partner stops the rule.
     */
    private void addPartnerEvaluations(Map<TargetKey, TargetTrace> traces, ClinicalCase clinicalCase) {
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
                List<ClinicalInput> records = clinicalCase.allInputs().stream()
                        .filter(input -> input.attribution().subject() == partner
                                && mapping.lookupGraphNodes(input).graphNodeTargets()
                                        .contains(entry.investigationId())).toList();
                if (records.isEmpty() || !records.stream().allMatch(AssessmentService::notDone)) continue;
                TargetTrace trace = traces.computeIfAbsent(new TargetKey(partner, entry.targetId()), key ->
                        new TargetTrace(EnumSet.noneOf(Basis.class), new TreeSet<>(), new TreeSet<>()));
                trace.bases().add(Basis.PARTNER_EVALUATION);
                trace.inputIds().addAll(context);
                records.forEach(input -> trace.inputIds().add(input.id()));
            }
        }
    }

    private static boolean notDone(ClinicalInput input) {
        if (input.state() != InformationState.NOT_ASSESSED && input.state() != InformationState.UNKNOWN
                && input.state() != InformationState.MISSING_NOT_RECORDED) return false;
        InvestigationLifecycle lifecycle = input.investigationLifecycle();
        return lifecycle == null
                || lifecycle.performance() != InvestigationLifecycle.Performance.PERFORMED
                && lifecycle.applicability() != InvestigationLifecycle.Applicability.KNOWN_NOT_APPLICABLE
                && lifecycle.resultAvailability() != InvestigationLifecycle.ResultAvailability.AVAILABLE
                && lifecycle.resultAvailability() != InvestigationLifecycle.ResultAvailability.REPORT_UNAVAILABLE;
    }

    private static void add(Map<TargetKey, TargetTrace> traces, String nodeId, Basis basis,
            TraversedEdge traversed) {
        Subject subject = traversed.result().evaluatedSubject();
        if (!PARTNERS.contains(subject)) return;
        TargetTrace trace = traces.computeIfAbsent(new TargetKey(subject, nodeId), key ->
                new TargetTrace(EnumSet.noneOf(Basis.class), new TreeSet<>(), new TreeSet<>()));
        trace.bases().add(basis);
        trace.inputIds().addAll(traversed.workItem().originalInputIds());
        trace.edgeIds().addAll(traversed.workItem().edgePath());
        trace.edgeIds().add(traversed.result().edgeId());
    }

    private boolean isDiscoverable(TargetKey target) {
        return investigationCatalog.entries().stream().anyMatch(entry -> entry.targetId().equals(target.nodeId())
                && entry.discoveryApproved() && policy.appliesTo(entry.edgeId(), target.subject()));
    }

    /**
     * Discovery identifies investigations by graph node, so approved input keys are resolved through
     * the mapping catalog first. The original records stay in the clinical case.
     */
    private List<ClinicalInput> investigationInputs(ClinicalCase clinicalCase) {
        List<ClinicalInput> inputs = new ArrayList<>();
        for (ClinicalInput input : clinicalCase.allInputs()) {
            if (input.investigationLifecycle() == null) continue;
            for (String nodeId : mapping.lookupGraphNodes(input).graphNodeTargets()) {
                if (!isInvestigationNode(nodeId)) continue;
                inputs.add(new ClinicalInput(input.id(), nodeId, input.state(), input.value(),
                        input.attribution(), input.provenance(), input.unit(), input.referenceRange(),
                        input.classificationProvenance(), input.investigationLifecycle(),
                        input.valueAsRecorded()));
            }
        }
        return inputs;
    }

    private record TargetKey(Subject subject, String nodeId) {
    }

    private record TargetTrace(Set<Basis> bases, Set<String> inputIds, Set<String> edgeIds) {
    }
}
