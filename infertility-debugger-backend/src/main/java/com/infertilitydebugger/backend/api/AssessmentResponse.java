package com.infertilitydebugger.backend.api;

import java.math.BigDecimal;
import java.util.List;

import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.casemodel.InputValidationIssue;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.EdgeEligibilityDisposition;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RangeComparison;
import com.infertilitydebugger.backend.traversal.TraversalAvailability;

/** The assessment (contract section 7). Absent values are null and are always written. */
record AssessmentResponse(
        String caseId,
        AssessmentRequest.EvaluationContextDto evaluationContext,
        List<LimitationDto> limitations,
        List<InputUse> inputs,
        List<ValidationIssue> validationIssues,
        List<Candidate> candidates,
        CauseCoverageDto causeCoverage,
        List<MissingClassification> missingClassifications,
        List<WorkupPart> workupWithoutRecord,
        List<GuidelineNote> guidelineNotes,
        List<Investigation> investigations,
        List<InvestigationRecordConflict> investigationRecordConflicts,
        Coverage coverage,
        Relationships relationships,
        List<LogicalGroup> logicalGroups,
        List<CycleBoundaryDto> cycleBoundaries,
        List<GraphEdge> graphEdges) {

    record LimitationDto(Limitation.Code code, List<String> relatedIds) {
    }

    record NodeRef(String id, String name) {
    }

    /** @param rangeComparison beside the record and never part of it; null if it is no laboratory result */
    record InputUse(ClinicalInputDto input, Mapping mapping, List<String> reachedEdgeIds,
            RangeComparisonDto rangeComparison, List<LimitationDto> limitations) {
    }

    record RangeComparisonDto(RangeComparison.Position position, RangeComparison.Reason reason,
            boolean differsFromClassification, boolean usedInEvaluation) {
    }

    record Mapping(MappingStatus status, List<String> graphNodeIds, String subjectScope,
            List<String> restrictions) {
    }

    record ValidationIssue(String inputId, String field, InputValidationIssue.Code code, String message) {
    }

    /**
     * @param toConsider whether the cause is only to consider. It is then not supported.
     * @param consideration results that only raise consideration. They are not part of the support.
     * @param notFitting results that do not support this cause. They are not evidence against it.
     */
    record Candidate(NodeRef node, CandidateAggregator.CandidateCategory category,
            CandidateAggregator.ContextCategory contextCategory,
            CandidateAggregator.D7_4Presentation presentation, boolean provisional, boolean toConsider,
            List<Support> support, List<Support> consideration, CriterionDto criterion, List<NotFitting> notFitting,
            List<Reasoning> reasoning, List<PolicyRelationship> policyRelationships,
            List<SourceSummary> sourceSummaries, List<UnevaluatedConnectedCauses> unevaluatedConnectedCauses,
            String limitationText, List<LimitationDto> limitations) {
    }

    record CriterionDto(String groupId, Integer requiredCount, List<String> present, List<String> absent,
            List<String> open, List<String> cannotCount, List<String> notCounted,
            LogicalGroupEvaluator.AgeGroup ageGroup, List<String> ageInputIds, BigDecimal adultMinimumAge) {
    }

    record NotFitting(String edgeId, List<String> inputIds) {
    }

    record SourceSummary(Subject subject, List<Passage> passages) {
    }

    record Passage(String edgeId, int evidenceIndex) {
    }

    record UnevaluatedConnectedCauses(Subject subject, List<ConnectedCause> causes) {
    }

    record ConnectedCause(NodeRef node, List<String> edgeIds) {
    }

    record Support(CandidateAggregator.CandidateSupportKind kind, Subject subject, String edgeId,
            String logicalGroupId, List<String> originalInputIds) {
    }

    record Reasoning(Subject subject, List<String> traceIds, List<String> logicalGroupTraceIds) {
    }

    record PolicyRelationship(String edgeId, Subject subject,
            EdgeEvaluationResult.ProcessingStatus processingStatus, String traceId) {
    }

    record CauseCoverageDto(List<PartnerCauses> supportable, List<PartnerCauses> considerOnly,
            List<NodeRef> notEvaluated) {
    }

    record PartnerCauses(Subject subject, List<NodeRef> causes) {
    }

    record MissingClassification(String inputId, Subject subject, List<NodeRef> causes, List<NodeRef> findings,
            List<String> recognizedValues) {
    }

    record WorkupPart(NodeRef node, Subject subject) {
    }

    record GuidelineNote(String id, Subject subject, List<String> sourceReferences) {
    }

    record Investigation(NodeRef node, Subject subject, List<InvestigationTarget> targets,
            List<InvestigationRecord> records, List<RelatedResult> relatedResults,
            List<LimitationDto> limitations) {
    }

    record InvestigationTarget(String targetNodeId, String edgeId, InvestigationStatusCalculator.Status status,
            List<InvestigationStatusCalculator.Reason> reasons, List<String> missingInputKeys, Withheld withheld,
            List<Relevance> relevance) {
    }

    record Withheld(String reason, List<String> inputIds, String sourceReference, String locator) {
    }

    record Relevance(RelevanceRule rule, List<String> edgeIds) {
    }

    enum RelevanceRule { OPEN_CAUSE, LISTED_CAUSE, CONDITION, PARTNER_EVALUATION }

    record InvestigationRecord(String inputId, List<LimitationDto> limitations) {
    }

    record RelatedResult(String inputId, String edgeId) {
    }

    record InvestigationRecordConflict(NodeRef node, Subject subject, List<String> inputIds,
            List<InvestigationStatusCalculator.ConflictKind> kinds) {
    }

    record Coverage(List<UnresolvedTargetDto> unresolvedTargets, List<Alternative> alternatives,
            List<LimitationDto> limitations) {
    }

    record UnresolvedTargetDto(NodeRef node, Subject subject, List<UnresolvedTarget.Basis> bases,
            boolean discoverable, List<String> upstreamInputIds, List<String> upstreamEdgeIds) {
    }

    record Alternative(List<String> investigationIds, List<String> coveredTargetIds,
            List<CoveringEdge> coveringEdges, boolean tied) {
    }

    record CoveringEdge(String edgeId, Subject subject) {
    }

    record Relationships(List<ReachedRelationship> reached, List<NotReached> notReached) {
    }

    record ReachedRelationship(String traceId, String edgeId, Subject subject,
            EdgeEvaluationResult.ProcessingStatus processingStatus, EvaluationOutcome outcome,
            EvaluationOutcome conditionOutcome, EdgeEligibilityDisposition eligibilityDisposition,
            List<String> originalInputIds, List<String> contributingInputIds, List<String> excludedInputIds,
            List<InputApplicability> inputApplicability, TraversalAvailability availability,
            List<String> nodePath, List<String> edgePath, String upstreamTraceId, String derivedConceptId,
            String explanation, List<LimitationDto> limitations) {
    }

    record InputApplicability(String inputId,
            EdgeEvaluationResult.InputApplicabilityDisposition disposition) {
    }

    record NotReached(Subject subject, List<String> edgeIds) {
    }

    record LogicalGroup(String logicalGroupTraceId, String groupId, Subject subject, NodeRef target,
            KnowledgeGraph.GroupOperator operator, String description, EvaluationOutcome outcome,
            Integer requiredCount,
            List<Member> members, List<Evidence> evidence, List<LimitationDto> limitations) {
    }

    /** @param countsAs null in a group that counts nothing, and for a member that does not count at this age */
    record Member(String memberId, RefType refType, String traceId, EvaluationOutcome outcome,
            CountsAs countsAs) {
    }

    enum RefType { EDGE, LOGICAL_GROUP }

    enum CountsAs { PRESENT, ABSENT, CANNOT_COUNT, OPEN }

    record CycleBoundaryDto(String edgeId, String repeatedNodeId, List<String> nodePath,
            List<String> edgePath) {
    }

    record GraphEdge(String id, KnowledgeGraph.RelationshipType type, NodeRef source, NodeRef target,
            String description, String shortDescription, List<Evidence> evidence) {
    }

    record Evidence(String sourceId, String document, Integer year, String sourceVersion, String locator,
            String passageSummary, String status, String doi, String pmid, String url, Registry registry,
            List<LimitationDto> limitations) {
    }

    record Registry(String title, String sourceVersion, Integer publicationYear, String url, String doi,
            SourceRegistry.Availability availability, String recordedStatus, boolean locationRecorded,
            List<String> missingFields) {
    }
}
