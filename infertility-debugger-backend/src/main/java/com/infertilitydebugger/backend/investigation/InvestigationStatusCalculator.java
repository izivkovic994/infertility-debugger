package com.infertilitydebugger.backend.investigation;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Answers;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.ResultAssociation;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;

/**
 * Derives the status of a linked investigation from the validated records of a case (Next-Step Prioritization
 * Sections 3.1 and 3.2, Clinical Input Model Section 13.2). It only reads records and never interprets a result.
 * Whether the investigation is relevant is decided before (Section 3).
 *
 * <p>The status Not evaluable belongs to a question without an approved link, so it is not derived here.
 */
public final class InvestigationStatusCalculator {
    private static final List<Subject> PARTNERS = List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO);

    /** {@link #OUTSTANDING} is the only suggestion. */
    public enum Status { OUTSTANDING, RECORD_UNCLEAR, PERFORMED, RESULT_RECORDED, WITHHELD, NOT_APPLICABLE }

    /** In the order in which reasons are returned. */
    public enum Reason {
        RECORDS_CONTRADICT, NO_RECORD, PERFORMANCE_UNKNOWN, PERFORMANCE_NOT_RECORDED, NOT_PERFORMED,
        APPLICABILITY_UNKNOWN, APPLICABILITY_NOT_RECORDED, PARTIAL_RELATED_RESULT, RELATED_RESULT_RECORDED
    }

    public enum ConflictKind { PERFORMANCE, APPLICABILITY, PERFORMED_AND_NOT_APPLICABLE }

    /**
     * The status for one question.
     *
     * @param reasons every reason that applies, for Outstanding, Record unclear and Result recorded
     * @param missingInputKeys the related results without a record, if only a part of them is recorded
     * @param withheldBy the records that withhold the investigation, only for {@link Status#WITHHELD}. The rule
     *        of the link holds the reason and its source.
     */
    public record QuestionStatus(Entry link, Subject subject, Status status, List<Reason> reasons,
            List<String> missingInputKeys, List<String> withheldBy) {
        public QuestionStatus {
            reasons = List.copyOf(reasons);
            missingInputKeys = List.copyOf(missingInputKeys);
            withheldBy = List.copyOf(withheldBy);
        }
    }

    /** A result recorded under another input. It never shows that the investigation was performed. */
    public record RelatedResult(String inputId, ResultAssociation association) {
    }

    /** Contradictory records of one investigation, whether or not a question is open. */
    public record RecordConflict(String investigationId, Subject subject, List<String> inputIds,
            List<ConflictKind> kinds) {
        public RecordConflict {
            inputIds = List.copyOf(inputIds);
            kinds = List.copyOf(kinds);
        }
    }

    private final InvestigationTargetMappingCatalog catalog;
    private final MappingRegistry mapping;
    private final ConditionEvaluator conditions;
    private final List<String> investigationIds;

    public InvestigationStatusCalculator(InvestigationTargetMappingCatalog catalog, MappingRegistry mapping,
            KnowledgeGraph graph, ConditionEvaluator conditions) {
        this.catalog = Objects.requireNonNull(catalog);
        this.mapping = Objects.requireNonNull(mapping);
        this.conditions = Objects.requireNonNull(conditions);
        investigationIds = graph.nodes().stream()
                .filter(node -> node.type() == KnowledgeGraph.NodeType.INVESTIGATION)
                .map(KnowledgeGraph.GraphNode::id).toList();
    }

    /** The status for the question that the link connects to the investigation. The caller decides if it is open. */
    public QuestionStatus status(Entry link, Subject partner, List<ClinicalInput> inputs) {
        requirePartner(partner);
        if (!link.discoveryApproved()) {
            throw new IllegalArgumentException("Not an approved investigation link: " + link.edgeId());
        }
        List<ClinicalInput> records = records(link.investigationId(), partner, inputs);
        boolean contradictory = !conflictKinds(records).isEmpty();
        boolean performed = any(records, InvestigationStatusCalculator::performed);
        Answered answered = answered(link, partner, inputs);
        List<String> withheldBy = withheldBy(link, partner, inputs);

        Status status;
        if (contradictory) status = Status.RECORD_UNCLEAR;
        else if (performed) status = Status.PERFORMED;
        else if (any(records, InvestigationStatusCalculator::notApplicable)) status = Status.NOT_APPLICABLE;
        else if (answered.complete()) status = Status.RESULT_RECORDED;
        else if (!withheldBy.isEmpty()) status = Status.WITHHELD;
        else status = Status.OUTSTANDING;

        boolean partial = !answered.complete() && !answered.missing().isEmpty();
        Set<Reason> reasons = EnumSet.noneOf(Reason.class);
        if (status == Status.OUTSTANDING || status == Status.RECORD_UNCLEAR || status == Status.RESULT_RECORDED) {
            if (contradictory) reasons.add(Reason.RECORDS_CONTRADICT);
            if (records.isEmpty()) {
                reasons.add(Reason.NO_RECORD);
            } else {
                if (any(records, record -> performance(record) == Performance.UNKNOWN)) {
                    reasons.add(Reason.PERFORMANCE_UNKNOWN);
                }
                // An unanswered record beside one with an answer adds nothing.
                if (!performed && records.stream().allMatch(record -> performance(record) == null)) {
                    reasons.add(Reason.PERFORMANCE_NOT_RECORDED);
                }
                if (any(records, record -> performance(record) == Performance.NOT_PERFORMED)) {
                    reasons.add(Reason.NOT_PERFORMED);
                }
                if (any(records, record -> applicability(record) == Applicability.UNKNOWN)) {
                    reasons.add(Reason.APPLICABILITY_UNKNOWN);
                }
                if (records.stream().allMatch(record -> applicability(record) == null)) {
                    reasons.add(Reason.APPLICABILITY_NOT_RECORDED);
                }
            }
            if (partial) reasons.add(Reason.PARTIAL_RELATED_RESULT);
            if (answered.complete()) reasons.add(Reason.RELATED_RESULT_RECORDED);
        }
        return new QuestionStatus(link, partner, status, List.copyOf(reasons),
                reasons.contains(Reason.PARTIAL_RELATED_RESULT) ? answered.missing() : List.of(),
                status == Status.WITHHELD ? withheldBy : List.of());
    }

    /** Whether a result is recorded that answers the question of the link, in its own or in a related record. */
    public boolean resultRecorded(Entry link, Subject partner, List<ClinicalInput> inputs) {
        return answered(link, partner, inputs).complete()
                || status(link, partner, inputs).status() == Status.PERFORMED
                        && any(records(link.investigationId(), partner, inputs),
                                InvestigationStatusCalculator::recordsResult);
    }

    /** @param missing the parts without a record, if another part is recorded */
    private record Answered(boolean complete, List<String> missing) {
    }

    /** Whether related results answer the question of this link. Results of its other questions do not count. */
    private Answered answered(Entry link, Subject partner, List<ClinicalInput> inputs) {
        Set<String> recorded = relatedResults(link.investigationId(), partner, inputs).stream()
                .map(RelatedResult::association).filter(association -> association.edgeId().equals(link.edgeId()))
                .map(ResultAssociation::inputKey).collect(Collectors.toSet());
        List<ResultAssociation> own = catalog.resultAssociations().stream()
                .filter(association -> association.edgeId().equals(link.edgeId())).toList();
        if (own.stream().anyMatch(association -> association.answers() == Answers.COMPLETE
                && recorded.contains(association.inputKey()))) {
            return new Answered(true, List.of());
        }
        List<String> parts = own.stream().filter(association -> association.answers() == Answers.PART)
                .map(ResultAssociation::inputKey).toList();
        if (parts.stream().noneMatch(recorded::contains)) return new Answered(false, List.of());
        List<String> missing = parts.stream().filter(part -> !recorded.contains(part)).toList();
        return new Answered(missing.isEmpty(), missing);
    }

    /** The records of this partner that establish one of the results the link's rule names as low. */
    private List<String> withheldBy(Entry link, Subject partner, List<ClinicalInput> inputs) {
        if (link.withheldWhen() == null) return List.of();
        List<String> low = new ArrayList<>();
        for (String inputKey : link.withheldWhen().anyInputRecordedLow()) {
            List<ClinicalInput> results = inputs.stream().filter(input -> input.attribution().subject() == partner
                    && input.concept().equals(inputKey)).toList();
            if (conditions.recordedLow(results)) results.forEach(result -> low.add(result.id()));
        }
        return low;
    }

    /** Related results of this partner, in the order of the inputs. */
    public List<RelatedResult> relatedResults(String investigationId, Subject partner, List<ClinicalInput> inputs) {
        requirePartner(partner);
        List<RelatedResult> related = new ArrayList<>();
        for (ClinicalInput input : inputs) {
            if (input.attribution().subject() != partner || !hasValueOrFinding(input)) continue;
            catalog.resultAssociations().stream()
                    .filter(association -> association.investigationId().equals(investigationId)
                            && association.inputKey().equals(input.concept()))
                    .forEach(association -> related.add(new RelatedResult(input.id(), association)));
        }
        return List.copyOf(related);
    }

    /** Every contradiction of the case: by partner, then in graph order, with the records in input order. */
    public List<RecordConflict> conflicts(List<ClinicalInput> inputs) {
        List<RecordConflict> conflicts = new ArrayList<>();
        for (Subject partner : PARTNERS) {
            for (String investigationId : investigationIds) {
                List<ClinicalInput> records = records(investigationId, partner, inputs);
                Set<ConflictKind> kinds = conflictKinds(records);
                if (kinds.isEmpty()) continue;
                List<String> concerned = records.stream()
                        .filter(record -> kinds.stream().anyMatch(kind -> concerns(kind, record)))
                        .map(ClinicalInput::id).toList();
                conflicts.add(new RecordConflict(investigationId, partner, concerned, List.copyOf(kinds)));
            }
        }
        return List.copyOf(conflicts);
    }

    /** The records of the investigation for this partner, unchanged and in input order. */
    public List<ClinicalInput> records(String investigationId, Subject partner, List<ClinicalInput> inputs) {
        return inputs.stream().filter(input -> input.attribution().subject() == partner
                && mapping.lookupGraphNodes(input).graphNodeTargets().contains(investigationId)).toList();
    }

    private static Set<ConflictKind> conflictKinds(List<ClinicalInput> records) {
        boolean performed = any(records, InvestigationStatusCalculator::performed);
        boolean notApplicable = any(records, InvestigationStatusCalculator::notApplicable);
        Set<ConflictKind> kinds = EnumSet.noneOf(ConflictKind.class);
        if (performed && any(records, record -> performance(record) == Performance.NOT_PERFORMED)) {
            kinds.add(ConflictKind.PERFORMANCE);
        }
        if (notApplicable && any(records, record -> applicability(record) == Applicability.APPLICABLE)) {
            kinds.add(ConflictKind.APPLICABILITY);
        }
        if (performed && notApplicable) kinds.add(ConflictKind.PERFORMED_AND_NOT_APPLICABLE);
        return kinds;
    }

    private static boolean concerns(ConflictKind kind, ClinicalInput record) {
        return switch (kind) {
            case PERFORMANCE -> performed(record) || performance(record) == Performance.NOT_PERFORMED;
            case APPLICABILITY -> notApplicable(record) || applicability(record) == Applicability.APPLICABLE;
            case PERFORMED_AND_NOT_APPLICABLE -> performed(record) || notApplicable(record);
        };
    }

    /** A given answer decides. Only without one does the record's own content count as evidence (D4). */
    public static boolean performed(ClinicalInput record) {
        if (performance(record) != null) return performance(record) == Performance.PERFORMED;
        InvestigationLifecycle lifecycle = record.investigationLifecycle();
        return recordsResult(record) || lifecycle != null && lifecycle.performedAt() != null;
    }

    /** Whether the investigation's own record contains a result (Clinical Input Model Section 13.2). */
    public static boolean recordsResult(ClinicalInput record) {
        InvestigationLifecycle lifecycle = record.investigationLifecycle();
        return hasValueOrFinding(record)
                || lifecycle != null && lifecycle.resultAvailability() == ResultAvailability.AVAILABLE;
    }

    private static boolean hasValueOrFinding(ClinicalInput input) {
        return input.value() != null || input.state() == InformationState.POSITIVE
                || input.state() == InformationState.NEGATIVE;
    }

    private static boolean notApplicable(ClinicalInput record) {
        return applicability(record) == Applicability.KNOWN_NOT_APPLICABLE;
    }

    private static Applicability applicability(ClinicalInput record) {
        return record.investigationLifecycle() == null ? null : record.investigationLifecycle().applicability();
    }

    private static Performance performance(ClinicalInput record) {
        return record.investigationLifecycle() == null ? null : record.investigationLifecycle().performance();
    }

    private static boolean any(List<ClinicalInput> records, Predicate<ClinicalInput> condition) {
        return records.stream().anyMatch(condition);
    }

    private static void requirePartner(Subject subject) {
        if (!PARTNERS.contains(subject)) throw new IllegalArgumentException("A status needs one partner");
    }
}
