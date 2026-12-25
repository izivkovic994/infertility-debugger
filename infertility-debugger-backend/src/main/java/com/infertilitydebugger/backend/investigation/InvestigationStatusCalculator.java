package com.infertilitydebugger.backend.investigation;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.ResultAssociation;
import com.infertilitydebugger.backend.mapping.MappingRegistry;

/**
 * Derives the status of a linked investigation from the validated records of a case (Next-Step Prioritization
 * Sections 3.1 and 3.2, Clinical Input Model Section 13.2). It only reads records and never interprets a result.
 *
 * <p>The sixth status, Not evaluable, belongs to a question without an approved link, so it is not derived here.
 */
public final class InvestigationStatusCalculator {
    private static final List<Subject> PARTNERS = List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO);

    public enum Status { OUTSTANDING, APPLICABILITY_QUESTION, RECORD_UNCLEAR, PERFORMED, NOT_APPLICABLE }

    /** In the order in which reasons are returned. */
    public enum Reason {
        RECORDS_CONTRADICT, RELATED_RESULT_RECORDED, PERFORMANCE_UNKNOWN, PERFORMANCE_NOT_RECORDED
    }

    public enum ConflictKind { PERFORMANCE, APPLICABILITY, PERFORMED_AND_NOT_APPLICABLE }

    /** The status for one question. Reasons are given only for {@link Status#RECORD_UNCLEAR}. */
    public record QuestionStatus(Entry link, Subject subject, Status status, List<Reason> reasons) {
        public QuestionStatus { reasons = List.copyOf(reasons); }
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
    private final List<String> investigationIds;

    public InvestigationStatusCalculator(InvestigationTargetMappingCatalog catalog, MappingRegistry mapping,
            KnowledgeGraph graph) {
        this.catalog = Objects.requireNonNull(catalog);
        this.mapping = Objects.requireNonNull(mapping);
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
        boolean related = !relatedResults(link.investigationId(), partner, inputs).isEmpty();
        boolean performed = any(records, InvestigationStatusCalculator::performed);
        boolean performanceUnknown = any(records, record -> performance(record) == Performance.UNKNOWN);
        boolean applicable = any(records, record -> applicability(record) == Applicability.APPLICABLE);
        boolean applicabilityUnknown = any(records, record -> applicability(record) == Applicability.UNKNOWN);
        boolean performanceUnanswered = !performed && records.stream().allMatch(record -> performance(record) == null);

        Status status;
        if (contradictory) status = Status.RECORD_UNCLEAR;
        else if (performed) status = Status.PERFORMED;
        else if (any(records, InvestigationStatusCalculator::notApplicable)) status = Status.NOT_APPLICABLE;
        else if (related || performanceUnknown) status = Status.RECORD_UNCLEAR;
        else if (!applicable || applicabilityUnknown) status = Status.APPLICABILITY_QUESTION;
        else if (performanceUnanswered) status = Status.RECORD_UNCLEAR;
        else status = Status.OUTSTANDING;

        Set<Reason> reasons = EnumSet.noneOf(Reason.class);
        if (status == Status.RECORD_UNCLEAR) {
            if (contradictory) reasons.add(Reason.RECORDS_CONTRADICT);
            if (related) reasons.add(Reason.RELATED_RESULT_RECORDED);
            if (performanceUnknown) reasons.add(Reason.PERFORMANCE_UNKNOWN);
            if (applicable && performanceUnanswered) reasons.add(Reason.PERFORMANCE_NOT_RECORDED);
        }
        return new QuestionStatus(link, partner, status, List.copyOf(reasons));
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
