package com.infertilitydebugger.backend.api;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.api.AssessmentResponse.*;
import com.infertilitydebugger.backend.application.AssessmentExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.CandidateExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.CoverageExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EdgeTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.EvidenceTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.GroupTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InputTrace;
import com.infertilitydebugger.backend.application.AssessmentExplanation.InvestigationExplanation;
import com.infertilitydebugger.backend.application.AssessmentExplanation.Limitation;
import com.infertilitydebugger.backend.application.CandidateCardBuilder.PartnerCard;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidateCategory;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator.CandidateSupportTrace;
import com.infertilitydebugger.backend.reasoning.EdgeEvaluationResult;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator.Criterion;

/**
 * Arranges an existing explanation in the response format. Shared results are written once and
 * referenced by identifier; nothing is evaluated, filtered, reordered by relevance or reworded.
 */
final class AssessmentResponseMapper {

    private final Map<String, NodeRef> nodes;

    AssessmentResponseMapper(KnowledgeGraph graph) {
        this.nodes = graph.nodes().stream().collect(Collectors.toUnmodifiableMap(
                KnowledgeGraph.GraphNode::id, node -> new NodeRef(node.id(), node.name())));
    }

    /** @param evaluationContext the request value, because the case model does not record its absence */
    AssessmentResponse toResponse(AssessmentExplanation explanation,
            AssessmentRequest.EvaluationContextDto evaluationContext) {
        return new Assembly(explanation).response(evaluationContext);
    }

    /** State of one conversion: the labels given to traces and the edges that were referenced. */
    private final class Assembly {
        private final AssessmentExplanation explanation;
        // Results are labelled by identity because equal results can belong to different paths.
        private final Map<EdgeEvaluationResult, String> traceIds = new IdentityHashMap<>();
        private final Map<GroupTrace, String> groupTraceIds = new IdentityHashMap<>();
        private final Set<String> referencedEdges = new HashSet<>();

        Assembly(AssessmentExplanation explanation) {
            this.explanation = explanation;
            for (EdgeTrace trace : explanation.edgeTraces()) {
                if (trace.result() != null) {
                    traceIds.put(trace.result(), "T" + (traceIds.size() + 1));
                }
            }
            for (GroupTrace group : explanation.groupTraces()) {
                groupTraceIds.put(group, "G" + (groupTraceIds.size() + 1));
            }
        }

        AssessmentResponse response(AssessmentRequest.EvaluationContextDto evaluationContext) {
            var inputs = map(explanation.inputs(), this::inputUse);
            var issues = map(explanation.validationIssues(), issue -> new ValidationIssue(issue.inputId(),
                    issue.field(), issue.code(), issue.message()));
            var candidates = map(explanation.candidates(), this::candidate);
            var causes = explanation.causeCoverage();
            var causeCoverage = new CauseCoverageDto(
                    map(causes.supportable(), partner -> causes(partner.subject(), partner.causes())),
                    map(causes.supportable(), partner -> causes(partner.subject(), partner.considerOnly())),
                    nodes(causes.notEvaluated()));
            var further = explanation.furtherInformation();
            var missing = map(further.missingClassifications(), entry -> new MissingClassification(entry.inputId(),
                    entry.subject(), nodes(entry.causes()), nodes(entry.findings()), entry.recognizedValues()));
            var workup = map(further.workupWithoutRecord(), part -> new WorkupPart(node(part.investigationId()),
                    part.subject()));
            var notes = map(further.guidelineNotes(), note -> new GuidelineNote(note.id(), note.subject(),
                    note.sourceReferences()));
            var investigations = map(explanation.investigations(), this::investigation);
            var conflicts = map(explanation.recordConflicts(), conflict -> new InvestigationRecordConflict(
                    node(conflict.investigationId()), conflict.subject(), conflict.inputIds(), conflict.kinds()));
            var coverage = coverage(explanation.coverage());
            var relationships = relationships();
            var logicalGroups = map(explanation.groupTraces(), this::logicalGroup);
            var cycles = map(explanation.cycleBoundaries(), cycle -> new CycleBoundaryDto(
                    edge(cycle.edgeId()), cycle.repeatedNodeId(), cycle.nodePath(), edges(cycle.edgePath())));
            // Last, because the conversions above collect the referenced edges.
            return new AssessmentResponse(explanation.caseId(), evaluationContext,
                    limitations(explanation.limitations()), inputs, issues, candidates, causeCoverage,
                    missing, workup, notes, investigations, conflicts, coverage, relationships,
                    logicalGroups, cycles, graphEdges());
        }

        private InputUse inputUse(InputTrace trace) {
            var mapping = trace.mapping();
            return new InputUse(ClinicalCaseMapper.toDto(trace.input()),
                    new Mapping(mapping.status(), mapping.graphNodeTargets(), mapping.subjectScope(),
                            mapping.restrictions()),
                    edges(trace.reachedEdgeIds()), rangeComparison(trace), limitations(trace.limitations()));
        }

        private static RangeComparisonDto rangeComparison(InputTrace trace) {
            if (trace.rangeComparison() == null) return null;
            var comparison = trace.rangeComparison().comparison();
            return new RangeComparisonDto(comparison.position(), comparison.reason(),
                    comparison.differsFromClassification(), trace.rangeComparison().usedInEvaluation());
        }

        private Candidate candidate(CandidateExplanation candidate) {
            var presentation = candidate.presentation();
            // The contract gives passages for Group 1 only.
            var cards = presentation.category() == CandidateCategory.GROUP_1_GRAPH_SUPPORTED_PROVISIONAL
                    ? candidate.cards() : List.<PartnerCard>of();
            return new Candidate(node(presentation.candidateNodeId()), presentation.category(),
                    presentation.contextCategory(), presentation.d7_4Presentation(), presentation.provisional(),
                    presentation.toConsider(), map(presentation.supportTraces(), this::support),
                    map(presentation.considerationTraces(), this::support), criterion(candidate),
                    map(candidate.notFitting(), result -> new NotFitting(edge(result.edgeId()), result.inputIds())),
                    map(candidate.reasoning(), reasoning -> new Reasoning(reasoning.subject(),
                            map(reasoning.edges(), this::traceId),
                            map(reasoning.groups(), groupTraceIds::get))),
                    map(candidate.policyRelationships(), trace -> new PolicyRelationship(
                            edge(trace.edge().id()), trace.subject(), trace.status(), traceId(trace))),
                    map(cards, card -> new SourceSummary(card.subject(),
                            map(card.passages(), passage -> new Passage(edge(passage.edgeId()),
                                    passage.evidenceIndex())))),
                    cards.stream().filter(card -> !card.connectedCauses().isEmpty())
                            .map(card -> new UnevaluatedConnectedCauses(card.subject(),
                                    map(card.connectedCauses(), connected -> new ConnectedCause(
                                            node(connected.cause().id()), edges(connected.edgeIds()))))).toList(),
                    presentation.limitation(), limitations(candidate.limitations()));
        }

        private Support support(CandidateSupportTrace trace) {
            return new Support(trace.kind(), trace.subject(), edge(trace.edgeId()), trace.logicalGroupId(),
                    ids(trace.originalInputs()));
        }

        /** The format holds one criterion. With the approved policy a counted group applies to one partner only. */
        private static CriterionDto criterion(CandidateExplanation candidate) {
            if (candidate.criteria().isEmpty()) return null;
            if (candidate.criteria().size() > 1) {
                throw new IllegalStateException("A cause with several criteria cannot be returned");
            }
            var partner = candidate.criteria().getFirst();
            var criterion = partner.criterion();
            return new CriterionDto(partner.groupId(), criterion.requiredCount(), criterion.present(),
                    criterion.absent(), criterion.open(), criterion.cannotCount(), criterion.notCounted(),
                    criterion.ageGroup(), criterion.ageInputIds(), criterion.adultMinimumAge());
        }

        private Investigation investigation(InvestigationExplanation investigation) {
            return new Investigation(node(investigation.investigationId()), investigation.subject(),
                    map(investigation.questions(), question -> new InvestigationTarget(question.link().targetId(),
                            edge(question.link().edgeId()), question.status(), question.reasons(),
                            question.missingInputKeys(), withheld(question), relevance(investigation, question))),
                    map(investigation.records(), record -> new InvestigationRecord(record.input().id(),
                            limitations(record.limitations()))),
                    map(investigation.relatedResults(), related -> new RelatedResult(related.inputId(),
                            edge(related.association().edgeId()))),
                    limitations(investigation.limitations()));
        }

        private static Withheld withheld(QuestionStatus question) {
            if (question.status() != Status.WITHHELD) return null;
            var rule = question.link().withheldWhen();
            return new Withheld(rule.reason(), question.withheldBy(), rule.sourceReference(), rule.locator());
        }

        private List<Relevance> relevance(InvestigationExplanation investigation, QuestionStatus question) {
            return investigation.relevantLinks().stream()
                    .filter(link -> link.link().edgeId().equals(question.link().edgeId()))
                    .map(link -> new Relevance(switch (link.relevance()) {
                        // The candidate itself says whether the cause is supported or to consider.
                        case SUPPORTED_CAUSE, CAUSE_TO_CONSIDER -> RelevanceRule.OPEN_CAUSE;
                        case LISTED_CAUSE -> RelevanceRule.LISTED_CAUSE;
                        case CONDITION -> RelevanceRule.CONDITION;
                        case PARTNER_EVALUATION -> RelevanceRule.PARTNER_EVALUATION;
                    }, edges(link.edgeIds()))).toList();
        }

        private Coverage coverage(CoverageExplanation coverage) {
            return new Coverage(
                    map(coverage.unresolvedTargets(), unresolved -> new UnresolvedTargetDto(
                            node(unresolved.targetId()), unresolved.subject(),
                            unresolved.bases().stream().sorted().toList(), unresolved.discoverable(),
                            unresolved.upstreamInputIds(), edges(unresolved.upstreamEdgeIds()))),
                    map(coverage.alternatives(), alternative -> new Alternative(
                            alternative.investigationIds(), alternative.coveredTargetIds(),
                            map(alternative.covering(), covering -> new CoveringEdge(
                                    edge(covering.link().edgeId()), covering.subject())), alternative.tied())),
                    limitations(coverage.limitations()));
        }

        private Relationships relationships() {
            List<ReachedRelationship> reached = new ArrayList<>();
            Map<Subject, List<String>> notReached = new LinkedHashMap<>();
            for (Subject subject : List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO, Subject.COUPLE)) {
                notReached.put(subject, new ArrayList<>());
            }
            for (EdgeTrace trace : explanation.edgeTraces()) {
                if (trace.result() == null) {
                    notReached.get(trace.subject()).add(trace.edge().id());
                } else {
                    reached.add(reached(trace));
                }
            }
            return new Relationships(reached, notReached.entrySet().stream()
                    .map(entry -> new NotReached(entry.getKey(), entry.getValue())).toList());
        }

        private ReachedRelationship reached(EdgeTrace trace) {
            EdgeEvaluationResult result = trace.result();
            var path = trace.path();
            return new ReachedRelationship(traceId(trace), edge(trace.edge().id()), trace.subject(),
                    trace.status(), result.outcome(), result.conditionOutcome(), result.eligibilityDisposition(),
                    ids(path.originalInputs()), ids(result.contributingInputs()), ids(result.excludedInputs()),
                    map(result.inputTraces(), input -> new InputApplicability(input.input().id(),
                            input.applicabilityDisposition())),
                    path.availability(), path.nodePath(), edges(path.edgePath()),
                    trace.upstream() == null ? null : traceId(trace.upstream()),
                    result.derivedConceptResult() == null ? null : result.derivedConceptResult().targetConcept(),
                    result.explanation(), limitations(trace.limitations()));
        }

        private LogicalGroup logicalGroup(GroupTrace trace) {
            var result = trace.group().result();
            return new LogicalGroup(groupTraceIds.get(trace), result.groupId(), trace.group().subject(),
                    node(result.targetNodeId()), result.operator(), result.description(), result.outcome(),
                    result.criterion() == null ? null : result.criterion().requiredCount(),
                    map(result.memberEvaluations(), member -> {
                        String memberId = member.memberReference().refId();
                        boolean isEdge = member.memberReference() instanceof KnowledgeGraph.EdgeMemberReference;
                        if (isEdge) edge(memberId);
                        return new Member(memberId, isEdge ? RefType.EDGE : RefType.LOGICAL_GROUP,
                                traceIds.get(member.edgeResult()), member.memberOutcome(),
                                countsAs(result.criterion(), memberId));
                    }),
                    map(trace.evidence(), this::evidence), limitations(trace.limitations()));
        }

        private static CountsAs countsAs(Criterion criterion, String memberId) {
            return criterion == null ? null : criterion.present().contains(memberId) ? CountsAs.PRESENT
                    : criterion.absent().contains(memberId) ? CountsAs.ABSENT
                    : criterion.cannotCount().contains(memberId) ? CountsAs.CANNOT_COUNT
                    : criterion.open().contains(memberId) ? CountsAs.OPEN : null;
        }

        private List<GraphEdge> graphEdges() {
            Map<String, GraphEdge> definitions = new LinkedHashMap<>();
            explanation.edgeTraces().stream()
                    .filter(trace -> referencedEdges.contains(trace.edge().id()))
                    .sorted(Comparator.comparing(trace -> trace.edge().id()))
                    .forEach(trace -> definitions.computeIfAbsent(trace.edge().id(), id -> {
                        KnowledgeGraph.GraphEdge edge = trace.edge();
                        return new GraphEdge(id, edge.type(), node(edge.source()), node(edge.target()),
                                edge.description(), trace.shortDescription(), map(trace.evidence(), this::evidence));
                    }));
            return List.copyOf(definitions.values());
        }

        private Evidence evidence(EvidenceTrace trace) {
            var reference = trace.reference();
            return new Evidence(reference.sourceId(), reference.document(), reference.year(),
                    reference.sourceVersion(), reference.locator(), reference.passageSummary(),
                    reference.status(), reference.doi(), reference.pmid(), reference.url(),
                    registry(trace.source()), limitations(trace.limitations()));
        }

        /** States whether a local location is recorded, but never which one. */
        private Registry registry(SourceRegistry.SourceRecord source) {
            return source == null ? null : new Registry(source.title(), source.sourceVersion(),
                    source.publicationYear(), source.url(), source.doi(), source.availability(),
                    source.recordedStatus(), !source.localLocations().isEmpty(), source.missingFields());
        }

        private String traceId(EdgeTrace trace) {
            return traceIds.get(trace.result());
        }

        private String edge(String edgeId) {
            if (edgeId != null) {
                referencedEdges.add(edgeId);
            }
            return edgeId;
        }

        private List<String> edges(List<String> edgeIds) {
            referencedEdges.addAll(edgeIds);
            return edgeIds;
        }
    }

    private AssessmentResponse.PartnerCauses causes(Subject partner, List<KnowledgeGraph.GraphNode> causes) {
        return new AssessmentResponse.PartnerCauses(partner, nodes(causes));
    }

    private List<NodeRef> nodes(List<KnowledgeGraph.GraphNode> graphNodes) {
        return map(graphNodes, node -> node(node.id()));
    }

    private NodeRef node(String nodeId) {
        return nodes.get(nodeId);
    }

    /** Uses the ordered inputs, because the corresponding identifier sets have no defined order. */
    private static List<String> ids(List<ClinicalInput> inputs) {
        return inputs.stream().map(ClinicalInput::id).distinct().toList();
    }

    private static List<LimitationDto> limitations(List<Limitation> limitations) {
        return map(limitations, limitation -> new LimitationDto(limitation.code(), limitation.relatedIds()));
    }

    private static <T, R> List<R> map(List<T> items, Function<? super T, ? extends R> mapper) {
        return items.stream().<R>map(mapper).toList();
    }
}
