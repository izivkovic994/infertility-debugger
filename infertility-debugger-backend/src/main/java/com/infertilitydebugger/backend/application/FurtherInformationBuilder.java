package com.infertilitydebugger.backend.application;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

import com.infertilitydebugger.backend.application.FurtherInformation.GuidelineNote;
import com.infertilitydebugger.backend.application.FurtherInformation.MissingClassification;
import com.infertilitydebugger.backend.application.FurtherInformation.WorkupPart;
import com.infertilitydebugger.backend.casemodel.ClinicalCase;
import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.CoupleContext;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.Partner;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphNode;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry.FieldDefinition;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.EvaluationOutcome;
import com.infertilitydebugger.backend.reasoning.RangeComparison;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;
import com.infertilitydebugger.backend.traversal.TraversalResult;

import tools.jackson.core.JsonPointer;
import tools.jackson.databind.node.JsonNodeFactory;
import tools.jackson.databind.node.ObjectNode;

/** Derives the further information of a finished assessment. It names no input, relationship or cause. */
public final class FurtherInformationBuilder {
    private static final List<Subject> PARTNERS = List.of(Subject.PARTNER_ONE, Subject.PARTNER_TWO);

    private final KnowledgeGraph graph;
    private final RelationshipEligibilityPolicy policy;
    private final VocabularyRegistry vocabulary;
    private final ConditionEvaluator conditions;
    private final GraphTraversalEngine engine;
    private final InvestigationStatusCalculator calculator;
    private final GuidelineNotes notes;
    private final CauseCoverage causes;
    private final Set<String> causeIds;
    private final Set<String> coupleTargets;

    public FurtherInformationBuilder(KnowledgeGraph graph, RelationshipEligibilityPolicy policy,
            VocabularyRegistry vocabulary, ConditionEvaluator conditions, GraphTraversalEngine engine,
            InvestigationStatusCalculator calculator, CauseCoverage causes, GuidelineNotes notes) {
        this.graph = Objects.requireNonNull(graph);
        this.policy = Objects.requireNonNull(policy);
        this.vocabulary = Objects.requireNonNull(vocabulary);
        this.conditions = Objects.requireNonNull(conditions);
        this.engine = Objects.requireNonNull(engine);
        this.calculator = Objects.requireNonNull(calculator);
        this.notes = Objects.requireNonNull(notes);
        this.causes = Objects.requireNonNull(causes);
        this.causeIds = causes.causes().stream().map(GraphNode::id).collect(Collectors.toSet());
        this.coupleTargets = policy.unresolvedCoupleCandidatePolicies().stream()
                .map(RelationshipEligibilityPolicy.EdgePolicy::targetNodeId).collect(Collectors.toSet());
    }

    public FurtherInformation build(AssessmentResult assessment) {
        return new FurtherInformation(missingClassifications(assessment), workupWithoutRecord(assessment),
                guidelineNotes(assessment));
    }

    /**
     * Amendment Section 5.2. An entry is named if a choice the recorded facts still allow would change the
     * outcome of a relationship to a cause or finding, or withhold a suggested test. The graph conditions and
     * the mapping catalog decide this for each choice. Those outcomes are only compared, and never returned.
     */
    private List<MissingClassification> missingClassifications(AssessmentResult assessment) {
        List<MissingClassification> missing = new ArrayList<>();
        for (ClinicalInput input : assessment.clinicalCase().allInputs()) {
            if (!PARTNERS.contains(input.attribution().subject())) continue;
            for (FieldDefinition field : vocabulary.definitions(input.concept())) {
                if (!isUnclassified(input, field)) continue;
                Set<String> concerned = new HashSet<>();
                for (String choice : possibleChoices(input, field)) {
                    concerned.addAll(concerned(assessment, input, field, choice));
                }
                concerned.removeIf(id -> coupleTargets.contains(id) || causeIds.contains(id)
                        && !causes.canEvaluate(id, input.attribution().subject()));
                if (concerned.isEmpty()) continue;
                missing.add(new MissingClassification(input.id(), input.attribution().subject(),
                        graph.nodes().stream().filter(node -> concerned.contains(node.id())
                                && causes.canEvaluate(node.id(), input.attribution().subject())).toList(),
                        graph.nodes().stream().filter(node -> concerned.contains(node.id())
                                && !causeIds.contains(node.id())).toList(),
                        List.copyOf(field.recognizedValues())));
            }
        }
        return missing;
    }

    private static boolean isUnclassified(ClinicalInput input, FieldDefinition field) {
        if (input.state() != InformationState.POSITIVE) return false;
        if (input.value() == null) return true;
        var recorded = input.value().at(field.valuePath());
        return recorded.isMissingNode() || recorded.isNull();
    }

    /** A range comparison leaves only the classifications it can stand for. */
    private static Set<String> possibleChoices(ClinicalInput input, FieldDefinition field) {
        if (!field.recognizedValues().equals(RangeComparison.CLASSIFICATIONS)) return field.recognizedValues();
        RangeComparison comparison = RangeComparison.of(input);
        return comparison.position() == RangeComparison.Position.NOT_COMPARED ? field.recognizedValues()
                : comparison.position().possibleClassifications();
    }

    private Set<String> concerned(AssessmentResult assessment, ClinicalInput input, FieldDefinition field,
            String choice) {
        Subject partner = input.attribution().subject();
        // Other unclassified records of the same result would otherwise keep the condition undecided.
        ClinicalCase classified = withRecords(assessment.clinicalCase(), record ->
                record.attribution().subject() == partner && record.concept().equals(input.concept())
                        && isUnclassified(record, field) && possibleChoices(record, field).contains(choice)
                                ? classified(record, field, choice) : record);
        Map<String, Set<EvaluationOutcome>> before = outcomes(assessment.traversal(), partner);
        Map<String, Set<EvaluationOutcome>> after = outcomes(engine.traverse(classified), partner);
        Set<String> concerned = new HashSet<>();
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            if (CauseCoverage.isSupportType(edge)
                    && !Objects.equals(before.get(edge.id()), after.get(edge.id()))) {
                concerned.add(edge.target());
            }
        }
        for (QuestionStatus question : questions(assessment, partner)) {
            if (question.status() == Status.OUTSTANDING && calculator.status(question.link(), partner,
                    classified.allInputs()).status() == Status.WITHHELD) {
                concerned.add(question.link().targetId());
            }
        }
        return concerned;
    }

    private static Map<String, Set<EvaluationOutcome>> outcomes(TraversalResult traversal, Subject partner) {
        return traversal.evaluatedEdges().stream().filter(result -> result.evaluatedSubject() == partner)
                .collect(Collectors.groupingBy(result -> result.edgeId(),
                        Collectors.mapping(result -> result.outcome(), Collectors.toSet())));
    }

    private static ClinicalInput classified(ClinicalInput input, FieldDefinition field, String choice) {
        ObjectNode value = input.value() instanceof ObjectNode recorded ? recorded.deepCopy()
                : JsonNodeFactory.instance.objectNode();
        JsonPointer path = JsonPointer.compile(field.valuePath());
        ObjectNode parent = path.head().matches() ? value : value.withObject(path.head());
        parent.put(path.last().getMatchingProperty(), choice);
        return new ClinicalInput(input.id(), input.concept(), input.state(), value, input.attribution(),
                input.provenance(), input.unit(), input.referenceRange(), input.classificationProvenance(),
                input.investigationLifecycle(), input.valueAsRecorded());
    }

    private static ClinicalCase withRecords(ClinicalCase original, UnaryOperator<ClinicalInput> change) {
        return new ClinicalCase(original.id(),
                new Partner(original.partnerOne().slot(), original.partnerOne().id(),
                        original.partnerOne().inputs().stream().map(change).toList()),
                new Partner(original.partnerTwo().slot(), original.partnerTwo().id(),
                        original.partnerTwo().inputs().stream().map(change).toList()),
                new CoupleContext(original.coupleContext().inputs().stream().map(change).toList()),
                original.unresolvedInputs().stream().map(change).toList(), original.evaluationContext());
    }

    /**
     * Amendment Section 6.2: the investigations that the graph connects to the couple-level target, each for the
     * partner whose result it needs. A related result counts as a record.
     */
    private List<WorkupPart> workupWithoutRecord(AssessmentResult assessment) {
        List<ClinicalInput> inputs = assessment.clinicalCase().allInputs();
        Set<WorkupPart> parts = new LinkedHashSet<>();
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            var edgePolicy = policy.forEdge(edge.id());
            if (!coupleTargets.contains(edge.target()) || !CauseCoverage.isSupportType(edge)
                    || !isInvestigation(edge.source())) continue;
            for (Subject partner : PARTNERS) {
                if (policy.permitsInput(edgePolicy, partner, Subject.COUPLE)
                        && calculator.records(edge.source(), partner, inputs).stream()
                                .noneMatch(FurtherInformationBuilder::isRecord)
                        && calculator.relatedResults(edge.source(), partner, inputs).isEmpty()) {
                    parts.add(new WorkupPart(edge.source(), partner));
                }
            }
        }
        return List.copyOf(parts);
    }

    private boolean isInvestigation(String nodeId) {
        return graph.nodes().stream().anyMatch(node -> node.id().equals(nodeId)
                && node.type() == KnowledgeGraph.NodeType.INVESTIGATION);
    }

    /** An entry that only says "not recorded" is no record. An explicit Unknown is one. */
    private static boolean isRecord(ClinicalInput input) {
        return input.state() != InformationState.MISSING_NOT_RECORDED || input.value() != null
                || input.investigationLifecycle() != null;
    }

    /** Amendment Section 6.3. */
    private List<GuidelineNote> guidelineNotes(AssessmentResult assessment) {
        List<GuidelineNote> shown = new ArrayList<>();
        for (Subject partner : PARTNERS) {
            for (GuidelineNotes.Note note : notes.notes()) {
                if (policy.appliesTo(note.edgeId(), partner) && applies(note, partner, assessment)) {
                    shown.add(new GuidelineNote(note.id(), partner, note.sourceReferences()));
                }
            }
        }
        return shown;
    }

    private boolean applies(GuidelineNotes.Note note, Subject partner, AssessmentResult assessment) {
        List<ClinicalInput> own = assessment.clinicalCase().allInputs().stream()
                .filter(input -> input.attribution().subject() == partner).toList();
        var recorded = note.recorded();
        if (recorded != null && !conditions.recordedAs(own.stream()
                .filter(input -> input.concept().equals(recorded.inputKey())).toList(), recorded.valuePath(),
                recorded.anyOf())) return false;
        if (own.stream().anyMatch(input -> note.withoutRecordOf().contains(input.concept()) && isRecord(input))) {
            return false;
        }
        if (note.whileSuggested() && questions(assessment, partner).stream().noneMatch(question ->
                question.link().edgeId().equals(note.edgeId()) && question.status() == Status.OUTSTANDING)) {
            return false;
        }
        return note.relevantThrough() == null || assessment.investigations().relevantLinks().stream()
                .anyMatch(link -> link.subject() == partner && link.link().edgeId().equals(note.edgeId())
                        && link.edgeIds().contains(note.relevantThrough()));
    }

    private static List<QuestionStatus> questions(AssessmentResult assessment, Subject partner) {
        return assessment.investigations().investigations().stream()
                .filter(investigation -> investigation.subject() == partner)
                .flatMap(investigation -> investigation.questions().stream()).toList();
    }
}
