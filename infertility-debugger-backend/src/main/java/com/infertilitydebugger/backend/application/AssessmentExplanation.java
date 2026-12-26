package com.infertilitydebugger.backend.application;

import java.util.List;
import java.util.Objects;

import com.infertilitydebugger.backend.application.AssessmentResult.LaboratoryComparison;
import com.infertilitydebugger.backend.application.AssessmentResult.NotFittingResult;
import com.infertilitydebugger.backend.application.AssessmentResult.PartnerGroupResult;
import com.infertilitydebugger.backend.application.AssessmentResult.UnresolvedTarget;
import com.infertilitydebugger.backend.application.CandidateCardBuilder.PartnerCard;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.EvaluationContext;
import com.infertilitydebugger.backend.casemodel.InputValidationIssue;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.CoverageAlternative;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.RelevantLink;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.RecordConflict;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.RelatedResult;
import com.infertilitydebugger.backend.mapping.GraphNodeLookupResult;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.Criterion;
import com.infertilitydebugger.backend.traversal.CycleBoundary;
import com.infertilitydebugger.backend.traversal.TraversalWorkItem;

/**
 * Complete traceable explanation of one assessment. It wraps the component results unchanged and
 * reports limitations as codes; doctor-facing wording is not defined here.
 */
public record AssessmentExplanation(
        String caseId,
        EvaluationContext evaluationContext,
        List<InputTrace> inputs,
        List<InputValidationIssue> validationIssues,
        List<CandidateExplanation> candidates,
        CausesExplanation causeCoverage,
        List<InvestigationExplanation> investigations,
        List<RecordConflict> recordConflicts,
        CoverageExplanation coverage,
        List<EdgeTrace> edgeTraces,
        List<GroupTrace> groupTraces,
        List<CycleBoundary> cycleBoundaries,
        FurtherInformation furtherInformation,
        List<Limitation> limitations) {

    public AssessmentExplanation {
        Objects.requireNonNull(caseId);
        inputs = List.copyOf(inputs);
        validationIssues = List.copyOf(validationIssues);
        candidates = List.copyOf(candidates);
        Objects.requireNonNull(causeCoverage);
        investigations = List.copyOf(investigations);
        recordConflicts = List.copyOf(recordConflicts);
        Objects.requireNonNull(coverage);
        edgeTraces = List.copyOf(edgeTraces);
        groupTraces = List.copyOf(groupTraces);
        cycleBoundaries = List.copyOf(cycleBoundaries);
        Objects.requireNonNull(furtherInformation);
        limitations = List.copyOf(limitations);
    }

    /**
     * One original input, retained even when it is unmapped or was not used by any path.
     *
     * @param rangeComparison beside the record and never part of it, or null if it is no laboratory result
     */
    public record InputTrace(ClinicalInput input, GraphNodeLookupResult mapping, List<String> reachedEdgeIds,
            LaboratoryComparison rangeComparison, List<Limitation> limitations) {
        public InputTrace {
            Objects.requireNonNull(input);
            Objects.requireNonNull(mapping);
            reachedEdgeIds = List.copyOf(reachedEdgeIds);
            limitations = List.copyOf(limitations);
        }
    }

    /**
     * One edge for one subject and path. An unreached edge has no path and no result, so it is never
     * mistaken for an unsupported or evaluated edge.
     *
     * @param path the path and inputs that reached the edge, or null if it was not reached
     * @param result the unmodified evaluation, or null if the edge was not reached
     * @param upstream the trace that established a derived source concept, or null
     */
    public record EdgeTrace(KnowledgeGraph.GraphEdge edge, Subject subject,
            EdgeEvaluationResult.ProcessingStatus status, TraversalWorkItem path,
            EdgeEvaluationResult result, EdgeTrace upstream, List<EvidenceTrace> evidence,
            List<Limitation> limitations) {
        public EdgeTrace {
            Objects.requireNonNull(edge);
            Objects.requireNonNull(subject);
            Objects.requireNonNull(status);
            if ((path == null) != (result == null) || (result == null)
                    != (status == EdgeEvaluationResult.ProcessingStatus.NOT_REACHED_OR_NOT_RELEVANT)) {
                throw new IllegalArgumentException("path and result must be present exactly for reached edges");
            }
            evidence = List.copyOf(evidence);
            limitations = List.copyOf(limitations);
        }

        /** The approved short text, or null if the relationship has none. */
        public String shortDescription() {
            return ShortDescription.of(edge).orElse(null);
        }
    }

    public record GroupTrace(PartnerGroupResult group, List<EdgeTrace> reachedMembers,
            List<EvidenceTrace> evidence, List<Limitation> limitations) {
        public GroupTrace {
            Objects.requireNonNull(group);
            reachedMembers = List.copyOf(reachedMembers);
            evidence = List.copyOf(evidence);
            limitations = List.copyOf(limitations);
        }
    }

    /**
     * The embedded citation as recorded in the graph with the registry's entry for its source.
     *
     * @param source the registry entry, or null if the source is not registered
     */
    public record EvidenceTrace(KnowledgeGraph.EvidenceReference reference,
            SourceRegistry.SourceRecord source, List<Limitation> limitations) {
        public EvidenceTrace {
            Objects.requireNonNull(reference);
            limitations = List.copyOf(limitations);
        }
    }

    /**
     * @param reasoning each subject's own results, never combined across subjects
     * @param policyRelationships the relationships behind a policy-presented couple candidate
     * @param cards the card content of each partner, only for Group 1 and for a cause to consider
     * @param criteria the counted criteria of the cause, for each partner with a reached member
     * @param notFitting recorded results that do not support this cause. They are not evidence against it.
     */
    public record CandidateExplanation(CandidateAggregator.CandidatePresentation presentation,
            List<SubjectReasoning> reasoning, List<EdgeTrace> policyRelationships, List<PartnerCard> cards,
            List<PartnerCriterion> criteria, List<NotFittingResult> notFitting, List<Limitation> limitations) {
        public CandidateExplanation {
            Objects.requireNonNull(presentation);
            reasoning = List.copyOf(reasoning);
            policyRelationships = List.copyOf(policyRelationships);
            cards = List.copyOf(cards);
            criteria = List.copyOf(criteria);
            notFitting = List.copyOf(notFitting);
            limitations = List.copyOf(limitations);
        }
    }

    /** Not satisfied means that the criterion is not met on the recorded findings. It excludes nothing. */
    public record PartnerCriterion(Subject subject, String groupId, EvaluationOutcome outcome,
            Criterion criterion) {
        public PartnerCriterion {
            Objects.requireNonNull(subject);
            Objects.requireNonNull(groupId);
            Objects.requireNonNull(outcome);
            Objects.requireNonNull(criterion);
        }
    }

    public record SubjectReasoning(Subject subject, List<EdgeTrace> edges, List<GroupTrace> groups) {
        public SubjectReasoning {
            Objects.requireNonNull(subject);
            edges = List.copyOf(edges);
            groups = List.copyOf(groups);
        }
    }

    /** Which causes this version can evaluate. It says nothing about the case. */
    public record CausesExplanation(List<PartnerCauses> supportable, List<KnowledgeGraph.GraphNode> notEvaluated) {
        public CausesExplanation {
            supportable = List.copyOf(supportable);
            notEvaluated = List.copyOf(notEvaluated);
        }
    }

    /**
     * @param causes the causes that can find support
     * @param considerOnly the causes that a result can only raise for consideration
     */
    public record PartnerCauses(Subject subject, List<KnowledgeGraph.GraphNode> causes,
            List<KnowledgeGraph.GraphNode> considerOnly) {
        public PartnerCauses {
            Objects.requireNonNull(subject);
            causes = List.copyOf(causes);
            considerOnly = List.copyOf(considerOnly);
        }
    }

    /**
     * One investigation for one partner. It is a suggestion only for a question whose status is Outstanding.
     *
     * @param questions one status for each open question, never merged
     * @param records every record of the investigation for this partner, also when none answers a question
     * @param relatedResults results recorded elsewhere, which are not results of this investigation
     */
    /** @param relevantLinks why each question is relevant. A question can have several reasons. */
    public record InvestigationExplanation(String investigationId, Subject subject, List<QuestionStatus> questions,
            List<RelevantLink> relevantLinks, List<InvestigationRecord> records,
            List<RelatedResult> relatedResults, List<Limitation> limitations) {
        public InvestigationExplanation {
            Objects.requireNonNull(investigationId);
            Objects.requireNonNull(subject);
            questions = List.copyOf(questions);
            relevantLinks = List.copyOf(relevantLinks);
            records = List.copyOf(records);
            relatedResults = List.copyOf(relatedResults);
            limitations = List.copyOf(limitations);
        }
    }

    /** The original record keeps applicability, performance, availability and result state separate. */
    public record InvestigationRecord(ClinicalInput input, List<Limitation> limitations) {
        public InvestigationRecord {
            Objects.requireNonNull(input);
            limitations = List.copyOf(limitations);
        }
    }

    public record CoverageExplanation(List<UnresolvedTarget> unresolvedTargets,
            List<CoverageAlternative> alternatives, List<Limitation> limitations) {
        public CoverageExplanation {
            unresolvedTargets = List.copyOf(unresolvedTargets);
            alternatives = List.copyOf(alternatives);
            limitations = List.copyOf(limitations);
        }
    }

    /** A limitation code with the identifiers it concerns. */
    public record Limitation(Code code, List<String> relatedIds) {
        public Limitation {
            Objects.requireNonNull(code);
            relatedIds = List.copyOf(relatedIds);
        }

        static Limitation of(Code code, String... relatedIds) {
            return new Limitation(code, List.of(relatedIds));
        }

        public enum Code {
            // Whole assessment
            PROVISIONAL_DECISION_SUPPORT_ONLY,
            EVIDENCE_SOURCES_NOT_OPENED,
            NO_APPROVED_EVIDENCE_CERTAINTY_CLASSIFICATION,
            // Inputs
            INPUT_UNMAPPED,
            INPUT_OUT_OF_CONTRACT,
            SUBJECT_UNRESOLVED,
            INFORMATION_NOT_ESTABLISHED,
            // Relationships and groups
            RELATIONSHIP_INDETERMINATE,
            RELATIONSHIP_UNSUPPORTED,
            RELATIONSHIP_NOT_EVALUABLE,
            DIFFERING_RECORDS_INDETERMINATE,
            GROUP_MEMBER_NOT_REACHED,
            // Evidence
            EVIDENCE_METADATA_INCOMPLETE,
            SOURCE_NOT_REGISTERED,
            SOURCE_REGISTRY_ENTRY_INCOMPLETE,
            SOURCE_LOCATION_NOT_RECORDED,
            // Investigations and coverage
            APPLICABILITY_UNKNOWN,
            PERFORMANCE_UNKNOWN,
            REPORT_UNAVAILABLE,
            RESULT_INTERPRETATION_NOT_APPROVED,
            TIMING_NOT_RECORDED,
            NOT_AN_INSTRUCTION_TO_ORDER,
            GRAPH_COVERAGE_IS_NOT_CLINICAL_OPTIMALITY,
            TARGET_WITHOUT_APPROVED_INVESTIGATION,
            NO_COMPLETE_COVERAGE_COMBINATION
        }
    }
}
