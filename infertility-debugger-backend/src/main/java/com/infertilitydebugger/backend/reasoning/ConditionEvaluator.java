package com.infertilitydebugger.backend.reasoning;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.HashSet;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;
import com.infertilitydebugger.backend.mapping.ConditionFieldMapping;
import tools.jackson.databind.JsonNode;

/** Implements the graph-driven `present` and `one_of` conditions; all must hold. */
public final class ConditionEvaluator {
    private final MappingRegistry registry;
    private final VocabularyRegistry vocabulary;

    public ConditionEvaluator(MappingRegistry registry) {
        this.registry = Objects.requireNonNull(registry);
        this.vocabulary = null;
    }

    public ConditionEvaluator(MappingRegistry registry, VocabularyRegistry vocabulary) {
        this.registry = Objects.requireNonNull(registry);
        this.vocabulary = Objects.requireNonNull(vocabulary);
    }

    /**
     * Whether the edge has at least one condition and all of them can be executed: supported operators, each
     * mapped to an input. It uses no patient data and gives no outcome.
     */
    public boolean canExecute(KnowledgeGraph.GraphEdge edge) {
        return edge.conditions() != null && !edge.conditions().isEmpty() && edge.conditions().stream()
                .allMatch(condition -> registry.lookupConditionField(edge.id(), condition.field())
                        .filter(mapping -> switch (condition.operator()) {
                            case PRESENT -> true;
                            case ONE_OF -> completePolicy(edge.conditionOutcomePolicy())
                                    && mapping.valuePath() != null && vocabulary != null
                                    && vocabulary.definition(mapping.inputKey(), mapping.valuePath()) != null;
                            default -> false;
                        }).isPresent());
    }

    /** Adds the records it used to {@code contributing}, and the comparisons it used to {@code comparisons}. */
    public EvaluationOutcome evaluate(KnowledgeGraph.GraphEdge edge, Subject subject,
            List<ClinicalInput> inputs, List<ClinicalInput> contributing, List<ClinicalInput> excluded,
            List<RangeComparison> comparisons) {
        if (edge.conditions() == null || edge.conditions().isEmpty()) return EvaluationOutcome.UNSUPPORTED;
        List<EvaluationOutcome> outcomes = new ArrayList<>();
        for (KnowledgeGraph.Condition condition : edge.conditions()) {
            List<ClinicalInput> matching = new ArrayList<>();
            for (ClinicalInput input : inputs) {
                var mapping = registry.lookupConditionField(edge.id(), condition.field(), input.concept());
                if (mapping.isPresent()) {
                    if (input.attribution().subject() == subject) matching.add(input);
                    else excluded.add(input);
                }
            }
            for (ClinicalInput input : matching) {
                if (contributing.stream().noneMatch(existing -> existing.id().equals(input.id()))) {
                    contributing.add(input);
                }
            }
            EvaluationOutcome current;
            if (condition.operator() == KnowledgeGraph.ConditionOperator.PRESENT) {
                current = evaluatePresent(matching);
            } else if (condition.operator() == KnowledgeGraph.ConditionOperator.ONE_OF) {
                current = evaluateOneOf(matching, edge, condition, comparisons);
            } else {
                current = EvaluationOutcome.UNSUPPORTED;
            }
            outcomes.add(current);
        }
        return combine(outcomes);
    }

    /** The records whose classification or range comparison does not meet the condition that reads it. */
    List<ClinicalInput> notMeeting(KnowledgeGraph.GraphEdge edge, Subject subject, List<ClinicalInput> inputs) {
        if (edge.conditions() == null) return List.of();
        List<ClinicalInput> result = new ArrayList<>();
        for (KnowledgeGraph.Condition condition : edge.conditions()) {
            if (condition.operator() != KnowledgeGraph.ConditionOperator.ONE_OF) continue;
            List<ClinicalInput> matching = inputs.stream().filter(input -> input.attribution().subject() == subject
                    && registry.lookupConditionField(edge.id(), condition.field(), input.concept()).isPresent())
                    .toList();
            if (evaluateOneOf(matching, edge, condition, new ArrayList<>()) == EvaluationOutcome.NOT_SATISFIED) {
                matching.stream().filter(input -> !result.contains(input)).forEach(result::add);
            }
        }
        return result;
    }

    /** One condition known to fail decides the conjunction; otherwise the least established outcome remains. */
    private static EvaluationOutcome combine(List<EvaluationOutcome> outcomes) {
        for (EvaluationOutcome outcome : List.of(EvaluationOutcome.NOT_SATISFIED, EvaluationOutcome.UNSUPPORTED,
                EvaluationOutcome.NOT_EVALUABLE, EvaluationOutcome.INDETERMINATE)) {
            if (outcomes.contains(outcome)) return outcome;
        }
        return EvaluationOutcome.SATISFIED;
    }


    private EvaluationOutcome evaluatePresent(List<ClinicalInput> matching) {
        if (matching.isEmpty()) return EvaluationOutcome.INDETERMINATE;
        boolean positive = matching.stream().anyMatch(i -> i.state() == InformationState.POSITIVE);
        boolean negative = matching.stream().anyMatch(i -> i.state() == InformationState.NEGATIVE);
        EvaluationOutcome conditionOutcome;
        if (positive && negative) conditionOutcome = EvaluationOutcome.INDETERMINATE;
        else if (positive) conditionOutcome = EvaluationOutcome.SATISFIED;
        else if (negative) conditionOutcome = EvaluationOutcome.NOT_SATISFIED;
        else if (matching.stream().allMatch(i -> i.state() == InformationState.NOT_APPLICABLE)) {
            conditionOutcome = EvaluationOutcome.NOT_EVALUABLE;
        } else conditionOutcome = EvaluationOutcome.INDETERMINATE;
        return conditionOutcome;
    }

    private EvaluationOutcome evaluateOneOf(List<ClinicalInput> matching,
            KnowledgeGraph.GraphEdge edge, KnowledgeGraph.Condition condition,
            List<RangeComparison> comparisons) {
        if (edge.conditionOutcomePolicy() == null) return EvaluationOutcome.UNSUPPORTED;
        if (!completePolicy(edge.conditionOutcomePolicy())) return EvaluationOutcome.UNSUPPORTED;
        Set<String> qualifying = new HashSet<>();
        for (JsonNode value : condition.value()) {
            if (value.isString()) qualifying.add(value.asString());
        }
        return evaluateOneOf(matching, registry.lookupConditionField(edge.id(), condition.field())
                .map(ConditionFieldMapping::valuePath).orElse(null), qualifying, comparisons);
    }

    /**
     * Whether the records of one laboratory result, taken together, establish that it is low: by classification
     * or, without one, by a comparison below the entered range. Differing records establish nothing.
     */
    public boolean recordedLow(List<ClinicalInput> records) {
        if (records.isEmpty() || vocabulary == null) return false;
        return vocabulary.definitions(records.getFirst().concept()).stream()
                .filter(definition -> definition.recognizedValues().equals(RangeComparison.CLASSIFICATIONS))
                .anyMatch(definition -> recordedAs(records, definition.valuePath(),
                        RangeComparison.Position.BELOW.possibleClassifications()));
    }

    /** Whether the records of one input, taken together, establish one of these classifications. */
    public boolean recordedAs(List<ClinicalInput> records, String valuePath, Set<String> values) {
        return evaluateOneOf(records, valuePath, values, new ArrayList<>()) == EvaluationOutcome.SATISFIED;
    }

    private EvaluationOutcome evaluateOneOf(List<ClinicalInput> matching, String valuePath, Set<String> qualifying,
            List<RangeComparison> comparisons) {
        if (matching.isEmpty()) return EvaluationOutcome.INDETERMINATE;

        boolean positive = matching.stream().anyMatch(i -> i.state() == InformationState.POSITIVE);
        boolean negative = matching.stream().anyMatch(i -> i.state() == InformationState.NEGATIVE);
        if (positive && negative) return EvaluationOutcome.INDETERMINATE;

        if (matching.stream().anyMatch(i -> i.state() == InformationState.UNKNOWN
                || i.state() == InformationState.MISSING_NOT_RECORDED
                || i.state() == InformationState.NOT_ASSESSED)) {
            return EvaluationOutcome.INDETERMINATE;
        }
        if (matching.stream().allMatch(i -> i.state() == InformationState.NOT_APPLICABLE)) {
            boolean conflictingClassification = matching.stream()
                    .anyMatch(ConditionEvaluator::carriesClassification);
            return conflictingClassification
                    ? EvaluationOutcome.INDETERMINATE : EvaluationOutcome.NOT_EVALUABLE;
        }
        if (!positive) return EvaluationOutcome.INDETERMINATE;

        var definition = valuePath == null || vocabulary == null
                ? null : vocabulary.definition(matching.getFirst().concept(), valuePath);
        // One entry per record: its classification, or every value its range comparison can stand for.
        List<Set<String>> recorded = new ArrayList<>();
        boolean malformedType = false;
        boolean missingValue = false;
        for (ClinicalInput input : matching) {
            if (input.state() != InformationState.POSITIVE) continue;
            if (valuePath == null || vocabulary == null) {
                malformedType = true;
                continue;
            }
            try {
                JsonNode selected = resolvePointer(input.value(), valuePath);
                if (selected == null || selected.isMissingNode()) {
                    RangeComparison comparison = RangeComparison.of(input);
                    if (definition != null && definition.recognizedValues().equals(RangeComparison.CLASSIFICATIONS)
                            && comparison.position() != RangeComparison.Position.NOT_COMPARED) {
                        recorded.add(comparison.position().possibleClassifications());
                        if (!comparisons.contains(comparison)) comparisons.add(comparison);
                    } else {
                        missingValue = true;
                    }
                } else if (!selected.isString()) {
                    malformedType = true;
                } else {
                    recorded.add(Set.of(selected.asString()));
                }
            } catch (IllegalArgumentException exception) {
                malformedType = true;
            }
        }
        if (contradictory(recorded)) return EvaluationOutcome.INDETERMINATE;
        if (malformedType) return EvaluationOutcome.UNSUPPORTED;
        if (missingValue || recorded.isEmpty()) return EvaluationOutcome.INDETERMINATE;

        Set<String> possible = new HashSet<>();
        recorded.forEach(possible::addAll);
        if (definition == null || !definition.recognizedValues().containsAll(possible)) {
            return EvaluationOutcome.UNSUPPORTED;
        }
        if (qualifying.containsAll(possible)) return EvaluationOutcome.SATISFIED;
        boolean open = possible.stream().anyMatch(value -> qualifying.contains(value)
                || definition.inconclusiveValues().contains(value));
        return open ? EvaluationOutcome.INDETERMINATE : EvaluationOutcome.NOT_SATISFIED;
    }

    /** Two records contradict each other if no value can be true for both. */
    private static boolean contradictory(List<Set<String>> recorded) {
        return recorded.stream().anyMatch(one -> recorded.stream().anyMatch(other ->
                Collections.disjoint(one, other)));
    }

    private static boolean carriesClassification(ClinicalInput input) {
        JsonNode value = input.value();
        return value != null && value.isObject() && value.hasNonNull("classification");
    }

    private boolean completePolicy(JsonNode policy) {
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

    private JsonNode resolvePointer(JsonNode value, String pointer) {
        if (pointer == null || pointer.isEmpty()) return value;
        if (!pointer.startsWith("/")) throw new IllegalArgumentException("invalid RFC 6901 pointer");
        JsonNode current = value;
        if (current == null) return null;
        for (String encoded : pointer.substring(1).split("/", -1)) {
            String token = encoded.replace("~1", "/").replace("~0", "~");
            if (encoded.contains("~")) {
                for (int i = 0; i < encoded.length(); i++) {
                    if (encoded.charAt(i) == '~'
                            && (i + 1 >= encoded.length()
                                    || (encoded.charAt(i + 1) != '0' && encoded.charAt(i + 1) != '1'))) {
                        throw new IllegalArgumentException("invalid RFC 6901 escape");
                    }
                }
            }
            if (current.isObject()) current = current.get(token);
            else if (current.isArray()) {
                try {
                    current = current.get(Integer.parseInt(token));
                } catch (NumberFormatException | IndexOutOfBoundsException exception) {
                    return null;
                }
            } else return null;
            if (current == null) return null;
        }
        return current;
    }
}
