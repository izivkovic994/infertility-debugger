package com.infertilitydebugger.backend.reasoning;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.mapping.GraphNodeLookupResult;

/** Evaluates one directed edge for one explicit subject; it does not traverse paths or aggregate candidates. */
public final class RelationshipEvaluator {
    private final KnowledgeGraph graph;
    private final RelationshipEligibilityPolicy policy;
    private final MappingRegistry registry;
    private final ConditionEvaluator conditions;

    public RelationshipEvaluator(KnowledgeGraph graph, RelationshipEligibilityPolicy policy,
            MappingRegistry registry, ConditionEvaluator conditions) {
        this.graph = Objects.requireNonNull(graph);
        this.policy = Objects.requireNonNull(policy);
        this.registry = Objects.requireNonNull(registry);
        this.conditions = Objects.requireNonNull(conditions);
    }

    public EdgeEvaluationResult evaluate(String edgeId, Subject subject, ClinicalCase clinicalCase) {
        return evaluate(edgeId, subject, clinicalCase, Set.of(), allInputs(clinicalCase));
    }

    public EdgeEvaluationResult evaluate(String edgeId, Subject subject, ClinicalCase clinicalCase,
            Set<String> availableIntermediateNodes, List<ClinicalInput> pathInputs) {
        Objects.requireNonNull(subject);
        Objects.requireNonNull(clinicalCase);
        Objects.requireNonNull(availableIntermediateNodes);
        Objects.requireNonNull(pathInputs);
        KnowledgeGraph.GraphEdge edge = graph.edges().stream().filter(candidate -> candidate.id().equals(edgeId))
                .findFirst().orElse(null);
        RelationshipEligibilityPolicy.EdgePolicy edgePolicy = policy.forEdge(edgeId);
        List<ClinicalInput> all = withConditionInputs(edge, subject, clinicalCase, pathInputs);
        List<ClinicalInput> contributing = new ArrayList<>();
        List<ClinicalInput> excluded = new ArrayList<>();
        if (edge == null || edgePolicy == null) {
            return result(edgeId, subject, EdgeEligibilityDisposition.UNRESOLVED, EvaluationOutcome.UNSUPPORTED,
                    null, contributing, all, "Edge or approved policy entry is unavailable.", all);
        }
        if (!edge.source().equals(edgePolicy.sourceNodeId()) || !edge.target().equals(edgePolicy.targetNodeId())) {
            return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.UNSUPPORTED, null,
                    contributing, all, "Policy endpoints do not match the directed graph edge.", all);
        }
        if (!policy.appliesTo(edgeId, subject)) {
            return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.NOT_EVALUABLE, null,
                    contributing, all, "Approved policy: this relationship does not apply to this partner.", all);
        }
        if (edgePolicy.disposition() == EdgeEligibilityDisposition.STRUCTURAL_ONLY
                || edgePolicy.disposition() == EdgeEligibilityDisposition.UNRESOLVED) {
            return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.UNSUPPORTED, null,
                    contributing, all, "Policy does not authorize an independent patient-specific outcome.", all);
        }
        if (!policy.permits(edgePolicy, subject)) {
            return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.UNSUPPORTED, null,
                    contributing, all, "Evaluated subject does not match the policy evaluation scope.", all);
        }

        List<ClinicalInput> sourceInputs = sourceInputs(edge.source(), all);
        boolean derivedSourceAvailable = availableIntermediateNodes.contains(edge.source());
        boolean investigationSource = graph.nodes().stream()
                .filter(node -> node.id().equals(edge.source()))
                .anyMatch(node -> node.type() == KnowledgeGraph.NodeType.INVESTIGATION);
        if (edgePolicy.disposition() == EdgeEligibilityDisposition.ELIGIBLE_PERSON) {
            for (ClinicalInput input : sourceInputs) {
                if (policy.permitsInput(edgePolicy, input.attribution().subject(), subject)) contributing.add(input);
                else excluded.add(input);
            }
            if (contributing.isEmpty() && !derivedSourceAvailable) {
                return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.INDETERMINATE,
                        null, contributing, excluded, "No source evidence is attributed to this partner.", all);
            }
            if (investigationSource) {
                excluded.addAll(contributing);
                return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.UNSUPPORTED, null,
                        List.of(), excluded, "Investigation identity is retained as context, not as a result.", all);
            }
        } else {
            for (ClinicalInput input : sourceInputs) {
                if (policy.permitsInput(edgePolicy, input.attribution().subject(), subject)) contributing.add(input);
                else excluded.add(input);
            }
            if (investigationSource) {
                excluded.addAll(contributing);
                return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.UNSUPPORTED, null,
                        List.of(), excluded, "Investigation identity is retained as context, not as a result; couple aggregation is unresolved.", all);
            }
            // D7 permits preservation as contributors, but no approved couple-target aggregation semantics exist.
            return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.UNSUPPORTED, null,
                    contributing, excluded, "Partner results remain separate contributors; couple aggregation is unresolved.", all);
        }

        if (edge.conditions() != null && !edge.conditions().isEmpty()) {
            List<RangeComparison> comparisons = new ArrayList<>();
            EvaluationOutcome conditionOutcome = conditions.evaluate(edge, subject, all, contributing, excluded,
                    comparisons);
            EvaluationOutcome edgeOutcome = mapConditionOutcome(edge, conditionOutcome);
            return result(edgeId, subject, edgePolicy.disposition(), edgeOutcome, conditionOutcome,
                    contributing, excluded, "Outcome reflects only the approved structured edge condition; it does not establish the target diagnosis.", all, comparisons);
        }
        if (!contributing.isEmpty()
                && contributing.stream().allMatch(input -> input.state() == InformationState.NOT_APPLICABLE)) {
            return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.NOT_EVALUABLE, null,
                    contributing, excluded, "All applicable source records explicitly state not applicable.", all);
        }
        return result(edgeId, subject, edgePolicy.disposition(), EvaluationOutcome.UNSUPPORTED, null,
                contributing, excluded, "No approved patient-state interpretation is defined for this unconditioned relationship.", all);
    }

    /**
     * The outcome of the edge's own condition for one partner, without a record of the edge's source. An
     * `assesses` relationship needs this: its source is an investigation, whose record is not a result.
     */
    public ConditionResult evaluateCondition(String edgeId, Subject subject, ClinicalCase clinicalCase) {
        KnowledgeGraph.GraphEdge edge = graph.edges().stream().filter(candidate -> candidate.id().equals(edgeId))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("unknown relationship " + edgeId));
        if (!policy.appliesTo(edgeId, subject)) {
            return new ConditionResult(EvaluationOutcome.NOT_EVALUABLE, List.of(), List.of());
        }
        List<ClinicalInput> contributing = new ArrayList<>();
        List<RangeComparison> comparisons = new ArrayList<>();
        EvaluationOutcome outcome = conditions.evaluate(edge, subject,
                withConditionInputs(edge, subject, clinicalCase, List.of()), contributing, new ArrayList<>(),
                comparisons);
        return new ConditionResult(outcome, contributing, comparisons);
    }

    /**
     * The partner's recorded results that do not meet a condition of this relationship. A result may have no
     * finding that reaches the relationship, such as open tubes, so the relationship need not be reached.
     */
    public List<ClinicalInput> notMeeting(KnowledgeGraph.GraphEdge edge, Subject subject,
            ClinicalCase clinicalCase) {
        return policy.appliesTo(edge.id(), subject)
                ? conditions.notMeeting(edge, subject, allInputs(clinicalCase)) : List.of();
    }

    /** @param rangeComparisons the comparisons used because no classification was recorded */
    public record ConditionResult(EvaluationOutcome outcome, List<ClinicalInput> contributingInputs,
            List<RangeComparison> rangeComparisons) {
        public ConditionResult {
            Objects.requireNonNull(outcome);
            contributingInputs = List.copyOf(contributingInputs);
            rangeComparisons = List.copyOf(rangeComparisons);
        }
    }

    /** Adds this partner's records for the edge's other condition fields to the records on the path. */
    private List<ClinicalInput> withConditionInputs(KnowledgeGraph.GraphEdge edge, Subject subject,
            ClinicalCase clinicalCase, List<ClinicalInput> pathInputs) {
        if (edge == null || edge.conditions() == null) return List.copyOf(pathInputs);
        List<ClinicalInput> inputs = new ArrayList<>(pathInputs);
        for (ClinicalInput input : allInputs(clinicalCase)) {
            if (input.attribution().subject() == subject && !inputs.contains(input)
                    && edge.conditions().stream().anyMatch(condition -> registry
                            .lookupConditionField(edge.id(), condition.field(), input.concept()).isPresent())) {
                inputs.add(input);
            }
        }
        return List.copyOf(inputs);
    }

    private List<ClinicalInput> sourceInputs(String sourceNode, List<ClinicalInput> inputs) {
        List<ClinicalInput> matches = new ArrayList<>();
        for (ClinicalInput input : inputs) {
            var mapping = registry.lookupGraphNodes(input);
            if (mapping.graphNodeTargets().contains(sourceNode)) matches.add(input);
        }
        return matches;
    }

    private static List<ClinicalInput> allInputs(ClinicalCase clinicalCase) {
        List<ClinicalInput> all = new ArrayList<>();
        all.addAll(clinicalCase.partnerOne().inputs());
        all.addAll(clinicalCase.partnerTwo().inputs());
        all.addAll(clinicalCase.coupleContext().inputs());
        all.addAll(clinicalCase.unresolvedInputs());
        return all;
    }

    private EdgeEvaluationResult result(String edgeId, Subject subject,
            EdgeEligibilityDisposition disposition, EvaluationOutcome outcome, EvaluationOutcome conditionOutcome,
            List<ClinicalInput> contributing, List<ClinicalInput> excluded, String explanation,
            List<ClinicalInput> tracedInputs) {
        return result(edgeId, subject, disposition, outcome, conditionOutcome, contributing, excluded, explanation,
                tracedInputs, List.of());
    }

    private EdgeEvaluationResult result(String edgeId, Subject subject,
            EdgeEligibilityDisposition disposition, EvaluationOutcome outcome, EvaluationOutcome conditionOutcome,
            List<ClinicalInput> contributing, List<ClinicalInput> excluded, String explanation,
            List<ClinicalInput> tracedInputs, List<RangeComparison> comparisons) {
        KnowledgeGraph.GraphEdge graphEdge = graph.edges().stream()
                .filter(candidate -> candidate.id().equals(edgeId)).findFirst().orElse(null);
        EdgeEvaluationResult.ProcessingStatus processingStatus =
                outcome != EvaluationOutcome.NOT_EVALUABLE
                        && (disposition == EdgeEligibilityDisposition.UNRESOLVED
                        || disposition == EdgeEligibilityDisposition.STRUCTURAL_ONLY)
                        || outcome == EvaluationOutcome.UNSUPPORTED
                        ? EdgeEvaluationResult.ProcessingStatus.RELEVANT_BUT_UNRESOLVED
                        : EdgeEvaluationResult.ProcessingStatus.EVALUATED;
        EdgeEvaluationResult base = new EdgeEvaluationResult(edgeId, subject, disposition, outcome, conditionOutcome,
                contributing, excluded, explanation, graphEdge,
                EdgeEvaluationResult.EdgeDirection.SOURCE_TO_TARGET, processingStatus,
                inputTraces(tracedInputs, edgeId, subject), null, comparisons);
        DerivedConceptResult derived = derive(graphEdge, base);
        if (derived == null) return base;
        return new EdgeEvaluationResult(base.edgeId(), base.evaluatedSubject(),
                base.eligibilityDisposition(), base.outcome(), base.conditionOutcome(),
                base.contributingInputs(), base.excludedInputs(), base.explanation(),
                base.graphEdge(), base.edgeDirection(), base.processingStatus(),
                base.inputTraces(), derived, base.rangeComparisons());
    }

    private EvaluationOutcome mapConditionOutcome(KnowledgeGraph.GraphEdge edge,
            EvaluationOutcome conditionOutcome) {
        if (edge.conditions() != null && edge.conditions().stream()
                .anyMatch(condition -> condition.operator() == KnowledgeGraph.ConditionOperator.ONE_OF)) {
            tools.jackson.databind.JsonNode policy = edge.conditionOutcomePolicy();
            if (!completePolicy(policy)) return EvaluationOutcome.UNSUPPORTED;
            try {
                return EvaluationOutcome.valueOf(policy.get(conditionOutcome.name()).asString());
            } catch (RuntimeException exception) {
                return EvaluationOutcome.UNSUPPORTED;
            }
        }
        tools.jackson.databind.JsonNode policy = edge.conditionOutcomePolicy();
        if (policy == null) return conditionOutcome;
        if (!completePolicy(policy)) return EvaluationOutcome.UNSUPPORTED;
        try {
            return EvaluationOutcome.valueOf(policy.get(conditionOutcome.name()).asString());
        } catch (RuntimeException exception) {
            return EvaluationOutcome.UNSUPPORTED;
        }
    }

    private boolean completePolicy(tools.jackson.databind.JsonNode policy) {
        if (policy == null || !policy.isObject()) return false;
        for (String key : List.of("SATISFIED", "NOT_SATISFIED", "INDETERMINATE",
                "NOT_EVALUABLE", "UNSUPPORTED")) {
            if (!policy.has(key) || !policy.get(key).isString()) return false;
            try {
                EvaluationOutcome.valueOf(policy.get(key).asString());
            } catch (IllegalArgumentException exception) {
                return false;
            }
        }
        return true;
    }

    private DerivedConceptResult derive(KnowledgeGraph.GraphEdge edge, EdgeEvaluationResult result) {
        if (edge == null || edge.targetDerivation() == null
                || !edge.targetDerivation().isObject()) return null;
        if (result.eligibilityDisposition() != EdgeEligibilityDisposition.ELIGIBLE_PERSON) return null;
        if (!edge.targetDerivation().path("onEdgeOutcome").isString()) return null;
        EvaluationOutcome declared;
        try {
            declared = EvaluationOutcome.valueOf(
                    edge.targetDerivation().path("onEdgeOutcome").asString());
        } catch (IllegalArgumentException exception) {
            return null;
        }
        if (result.outcome() != declared) return null;
        if (result.contributingInputs().isEmpty()) return null;
        for (EdgeEvaluationResult.InputEvaluationTrace trace : result.inputTraces()) {
            if (!result.contributingInputs().contains(trace.input())) continue;
            if (trace.mappingStatus() != MappingStatus.MAPPED
                    || trace.applicabilityDisposition()
                            != EdgeEvaluationResult.InputApplicabilityDisposition.ELIGIBLE
                    || !trace.mappingLookup().graphNodeTargets().contains(edge.source())) return null;
        }
        boolean hasEligibleContributingTrace = result.contributingInputs().stream().allMatch(input ->
                result.inputTraces().stream().anyMatch(trace ->
                        trace.input().id().equals(input.id())
                        && trace.mappingStatus() == MappingStatus.MAPPED
                        && trace.applicabilityDisposition()
                                == EdgeEvaluationResult.InputApplicabilityDisposition.ELIGIBLE
                        && trace.mappingLookup().graphNodeTargets().contains(edge.source())));
        if (!hasEligibleContributingTrace) return null;
        return new DerivedConceptResult(edge.id(), edge.target(), result,
                List.copyOf(result.contributingInputs()));
    }

    private List<EdgeEvaluationResult.InputEvaluationTrace> inputTraces(List<ClinicalInput> inputs,
            String edgeId, Subject evaluatedSubject) {
        RelationshipEligibilityPolicy.EdgePolicy edgePolicy = policy.forEdge(edgeId);
        KnowledgeGraph.GraphEdge edge = graph.edges().stream()
                .filter(candidate -> candidate.id().equals(edgeId)).findFirst().orElse(null);
        List<EdgeEvaluationResult.InputEvaluationTrace> traces = new ArrayList<>();
        for (ClinicalInput input : inputs) {
            GraphNodeLookupResult lookup = registry.lookupGraphNodes(input);
            traces.add(new EdgeEvaluationResult.InputEvaluationTrace(input, lookup.status(), lookup,
                    inputApplicability(edge, edgePolicy, evaluatedSubject, input)));
        }
        return traces;
    }

    private EdgeEvaluationResult.InputApplicabilityDisposition inputApplicability(
            KnowledgeGraph.GraphEdge edge, RelationshipEligibilityPolicy.EdgePolicy edgePolicy,
            Subject evaluatedSubject, ClinicalInput input) {
        if (edgePolicy != null && !policy.appliesTo(edgePolicy.edgeId(), evaluatedSubject)) {
            return EdgeEvaluationResult.InputApplicabilityDisposition.NOT_EVALUABLE;
        }
        if (edge == null || edgePolicy == null
                || !edge.source().equals(edgePolicy.sourceNodeId())
                || !edge.target().equals(edgePolicy.targetNodeId())
                || edgePolicy.disposition() == EdgeEligibilityDisposition.STRUCTURAL_ONLY
                || edgePolicy.disposition() == EdgeEligibilityDisposition.UNRESOLVED) {
            return EdgeEvaluationResult.InputApplicabilityDisposition.UNSUPPORTED;
        }
        if (input.attribution().subject() == Subject.UNRESOLVED) {
            return EdgeEvaluationResult.InputApplicabilityDisposition.INDETERMINATE;
        }
        if (!policy.permits(edgePolicy, evaluatedSubject)
                || !policy.permitsInput(edgePolicy, input.attribution().subject(), evaluatedSubject)) {
            return EdgeEvaluationResult.InputApplicabilityDisposition.NOT_EVALUABLE;
        }
        return EdgeEvaluationResult.InputApplicabilityDisposition.ELIGIBLE;
    }
}
