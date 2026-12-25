package com.infertilitydebugger.backend.investigation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.RelatedResult;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;

/**
 * Finds the investigations linked to the open questions of a case and their graph coverage (Next-Step
 * Prioritization Sections 8.1 and 9). It starts from the questions, so an investigation without a record is
 * included. It neither opens questions nor interprets results, and coverage is not a clinical test panel.
 */
public final class InvestigationDiscoveryService {

    /** A question that is open in the case for one partner. */
    public record Question(String targetId, Subject subject) {
        public Question {
            Objects.requireNonNull(targetId);
            if (subject != Subject.PARTNER_ONE && subject != Subject.PARTNER_TWO) {
                throw new IllegalArgumentException("An open question belongs to one partner");
            }
        }
    }

    /**
     * One investigation for one partner. Each question has its own status; the records and related results
     * are facts about the investigation and are listed once.
     */
    public record Investigation(String investigationId, Subject subject, List<QuestionStatus> questions,
            List<ClinicalInput> records, List<RelatedResult> relatedResults) {
        public Investigation {
            questions = List.copyOf(questions);
            records = List.copyOf(records);
            relatedResults = List.copyOf(relatedResults);
        }
    }

    /** One of the smallest combinations that cover every question with an approved link. */
    public record CoverageAlternative(List<String> investigationIds, List<QuestionStatus> covering, boolean tied) {
        public CoverageAlternative {
            investigationIds = List.copyOf(investigationIds);
            covering = List.copyOf(covering);
        }

        public List<String> coveredTargetIds() {
            return covering.stream().map(status -> status.link().targetId()).distinct().sorted().toList();
        }
    }

    /**
     * @param notEvaluable open questions without an approved link for their partner; no investigation is named
     * @param alternatives empty when no combination of Outstanding investigations covers every linked question
     */
    public record Discovery(List<Investigation> investigations, List<Question> notEvaluable,
            List<CoverageAlternative> alternatives) {
        public Discovery {
            investigations = List.copyOf(investigations);
            notEvaluable = List.copyOf(notEvaluable);
            alternatives = List.copyOf(alternatives);
        }
    }

    private final InvestigationTargetMappingCatalog catalog;
    private final RelationshipEligibilityPolicy policy;
    private final KnowledgeGraph graph;
    private final InvestigationStatusCalculator calculator;

    public InvestigationDiscoveryService(InvestigationTargetMappingCatalog catalog,
            RelationshipEligibilityPolicy policy, KnowledgeGraph graph, InvestigationStatusCalculator calculator) {
        this.catalog = Objects.requireNonNull(catalog);
        this.policy = Objects.requireNonNull(policy);
        this.graph = Objects.requireNonNull(graph);
        this.calculator = Objects.requireNonNull(calculator);
    }

    /**
     * The order of the investigations is partner, then catalog order. It implies no priority.
     *
     * @throws IllegalArgumentException for a question that names no graph concept, which is an error and
     *         not a question that is Not evaluable
     */
    public Discovery discover(List<Question> openQuestions, List<ClinicalInput> inputs) {
        Set<Question> questions = new LinkedHashSet<>(openQuestions);
        for (Question question : questions) {
            if (graph.nodes().stream().noneMatch(node -> node.id().equals(question.targetId()))) {
                throw new IllegalArgumentException("Open question for an unknown graph concept");
            }
        }
        Set<Question> linked = new LinkedHashSet<>();
        List<Investigation> investigations = new ArrayList<>();
        for (Subject partner : List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO)) {
            Map<String, List<QuestionStatus>> byInvestigation = new LinkedHashMap<>();
            for (Entry link : catalog.entries()) {
                Question question = new Question(link.targetId(), partner);
                if (!questions.contains(question) || !link.discoveryApproved()
                        || !policy.appliesTo(link.edgeId(), partner)) continue;
                linked.add(question);
                byInvestigation.computeIfAbsent(link.investigationId(), id -> new ArrayList<>())
                        .add(calculator.status(link, partner, inputs));
            }
            byInvestigation.forEach((id, statuses) -> investigations.add(new Investigation(id, partner, statuses,
                    calculator.records(id, partner, inputs), calculator.relatedResults(id, partner, inputs))));
        }
        return new Discovery(investigations, questions.stream().filter(question -> !linked.contains(question)).toList(),
                alternatives(linked, investigations));
    }

    /** Only Outstanding investigations count. Investigation nodes are counted, never weighted. */
    private static List<CoverageAlternative> alternatives(Set<Question> linked, List<Investigation> investigations) {
        List<QuestionStatus> outstanding = investigations.stream()
                .flatMap(investigation -> investigation.questions().stream())
                .filter(status -> status.status() == Status.OUTSTANDING).toList();
        List<String> ids = List.copyOf(new TreeSet<>(outstanding.stream()
                .map(status -> status.link().investigationId()).toList()));
        for (int size = 1; size <= ids.size() && !linked.isEmpty(); size++) {
            Map<List<String>, List<QuestionStatus>> complete = new LinkedHashMap<>();
            for (List<String> selected : combinations(ids, size)) {
                List<QuestionStatus> covering = outstanding.stream()
                        .filter(status -> selected.contains(status.link().investigationId())).toList();
                boolean coversAll = linked.stream().allMatch(question -> covering.stream()
                        .anyMatch(status -> status.link().targetId().equals(question.targetId())
                                && status.subject() == question.subject()));
                if (coversAll) complete.put(selected, covering);
            }
            if (!complete.isEmpty()) {
                return complete.entrySet().stream().map(entry -> new CoverageAlternative(
                        entry.getKey(), entry.getValue(), complete.size() > 1)).toList();
            }
        }
        return List.of();
    }

    private static List<List<String>> combinations(List<String> ids, int size) {
        if (size == 0) return List.of(List.of());
        List<List<String>> combinations = new ArrayList<>();
        for (int first = 0; first <= ids.size() - size; first++) {
            for (List<String> rest : combinations(ids.subList(first + 1, ids.size()), size - 1)) {
                List<String> combination = new ArrayList<>(List.of(ids.get(first)));
                combination.addAll(rest);
                combinations.add(combination);
            }
        }
        return combinations;
    }
}
