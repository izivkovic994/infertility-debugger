package com.infertilitydebugger.backend.reasoning;

import java.util.List;
import java.util.Objects;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.GraphNodeLookupResult;
import com.infertilitydebugger.backend.mapping.MappingStatus;

/**
 * One edge/subject result with graph, mapping, attribution and outcome information retained.
 *
 * @param rangeComparisons the comparisons a condition used because no classification was recorded
 */
public record EdgeEvaluationResult(String edgeId, Subject evaluatedSubject,
        EdgeEligibilityDisposition eligibilityDisposition, EvaluationOutcome outcome,
        EvaluationOutcome conditionOutcome, List<ClinicalInput> contributingInputs,
        List<ClinicalInput> excludedInputs, String explanation,
        KnowledgeGraph.GraphEdge graphEdge, EdgeDirection edgeDirection,
        ProcessingStatus processingStatus, List<InputEvaluationTrace> inputTraces,
        DerivedConceptResult derivedConceptResult, List<RangeComparison> rangeComparisons) {
    public EdgeEvaluationResult {
        Objects.requireNonNull(edgeId);
        Objects.requireNonNull(evaluatedSubject);
        Objects.requireNonNull(eligibilityDisposition);
        Objects.requireNonNull(outcome);
        contributingInputs = List.copyOf(contributingInputs);
        excludedInputs = List.copyOf(excludedInputs);
        Objects.requireNonNull(explanation);
        // A graph-edge lookup miss may itself be represented fail-closed.
        Objects.requireNonNull(edgeDirection);
        Objects.requireNonNull(processingStatus);
        inputTraces = List.copyOf(inputTraces);
        rangeComparisons = List.copyOf(rangeComparisons);
    }

    public EdgeEvaluationResult(String edgeId, Subject evaluatedSubject,
            EdgeEligibilityDisposition eligibilityDisposition, EvaluationOutcome outcome,
            EvaluationOutcome conditionOutcome, List<ClinicalInput> contributingInputs,
            List<ClinicalInput> excludedInputs, String explanation,
            KnowledgeGraph.GraphEdge graphEdge, EdgeDirection edgeDirection,
            ProcessingStatus processingStatus, List<InputEvaluationTrace> inputTraces) {
        this(edgeId, evaluatedSubject, eligibilityDisposition, outcome, conditionOutcome,
                contributingInputs, excludedInputs, explanation, graphEdge, edgeDirection,
                processingStatus, inputTraces, null, List.of());
    }

    public enum EdgeDirection {
        SOURCE_TO_TARGET
    }

    public enum ProcessingStatus {
        NOT_REACHED_OR_NOT_RELEVANT,
        RELEVANT_BUT_UNRESOLVED,
        EVALUATED
    }

    public record InputEvaluationTrace(
            ClinicalInput input,
            MappingStatus mappingStatus,
            GraphNodeLookupResult mappingLookup,
            InputApplicabilityDisposition applicabilityDisposition) {
        public InputEvaluationTrace {
            Objects.requireNonNull(input);
            Objects.requireNonNull(mappingStatus);
            Objects.requireNonNull(mappingLookup);
            Objects.requireNonNull(applicabilityDisposition);
        }
    }

    /**
     * Subject-scope eligibility under policy. Mapping and source matching remain
     * separate prerequisites for contribution.
     */
    public enum InputApplicabilityDisposition {
        ELIGIBLE,
        NOT_EVALUABLE,
        INDETERMINATE,
        UNSUPPORTED
    }
}
