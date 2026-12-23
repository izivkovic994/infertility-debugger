package com.infertilitydebugger.backend.api;

import java.util.List;

import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.casemodel.InputValidationIssue;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryCoverageService.RecordClass;
import com.infertilitydebugger.backend.mapping.MappingStatus;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.EdgeEligibilityDisposition;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.traversal.TraversalAvailability;

/** The assessment (contract section 7). Absent values are null and are always written. */
record AssessmentResponse(
        String caseId,
        AssessmentRequest.EvaluationContextDto evaluationContext,
        List<LimitationDto> limitations,
        List<InputUse> inputs,
        List<ValidationIssue> validationIssues,
        List<Candidate> candidates,
        List<Investigation> investigations,
        Coverage coverage,
        Relationships relationships,
        List<LogicalGroup> logicalGroups,
        List<CycleBoundaryDto> cycleBoundaries,
        List<GraphEdge> graphEdges) {

    record LimitationDto(Limitation.Code code, List<String> relatedIds) {
    }

    record NodeRef(String id, String name) {
    }

    record InputUse(ClinicalInputDto input, Mapping mapping, List<String> reachedEdgeIds,
            List<LimitationDto> limitations) {
    }

    record Mapping(MappingStatus status, List<String> graphNodeIds, String subjectScope,
            List<String> restrictions) {
    }

    record ValidationIssue(String inputId, String field, InputValidationIssue.Code code, String message) {
    }

    record Candidate(NodeRef node, CandidateAggregator.CandidateCategory category,
            CandidateAggregator.ContextCategory contextCategory,
            CandidateAggregator.D7_4Presentation presentation, boolean provisional, List<Support> support,
            List<Reasoning> reasoning, List<PolicyRelationship> policyRelationships, String limitationText,
            List<LimitationDto> limitations) {
    }

    record Support(CandidateAggregator.CandidateSupportKind kind, Subject subject, String edgeId,
            String logicalGroupId, List<String> originalInputIds) {
    }

    record Reasoning(Subject subject, List<String> traceIds, List<String> logicalGroupTraceIds) {
    }

    record PolicyRelationship(String edgeId, Subject subject,
            EdgeEvaluationResult.ProcessingStatus processingStatus, String traceId) {
    }

    record Investigation(NodeRef node, Subject subject, List<InvestigationTarget> targets,
            List<LimitationDto> limitations) {
    }

    record InvestigationTarget(String targetNodeId, String edgeId, List<InvestigationRecord> records) {
    }

    record InvestigationRecord(String inputId, RecordClass classification, String explanation,
            List<LimitationDto> limitations) {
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
            List<Member> members, List<Evidence> evidence, List<LimitationDto> limitations) {
    }

    record Member(String memberId, String traceId, EvaluationOutcome outcome) {
    }

    record CycleBoundaryDto(String edgeId, String repeatedNodeId, List<String> nodePath,
            List<String> edgePath) {
    }

    record GraphEdge(String id, KnowledgeGraph.RelationshipType type, NodeRef source, NodeRef target,
            String description, List<Evidence> evidence) {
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
