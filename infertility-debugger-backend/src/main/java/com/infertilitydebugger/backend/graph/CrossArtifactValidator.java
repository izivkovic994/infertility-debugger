package com.infertilitydebugger.backend.graph;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.infertilitydebugger.backend.mapping.ClinicalInputValueRules;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.ConditionFieldMapping;
import com.infertilitydebugger.backend.mapping.GraphNodeMapping;
import com.infertilitydebugger.backend.mapping.VocabularyRegistry;

/** Generic startup consistency checks across the graph and machine-readable contract artifacts. */
public final class CrossArtifactValidator {
    private CrossArtifactValidator() {
    }

    public static void validate(KnowledgeGraph graph, MappingCatalog catalog,
            VocabularyRegistry vocabulary, ClinicalInputValueRules valueRules) {
        List<String> errors = new ArrayList<>();
        if (!"3.0.0".equals(graph.metadata().version())
                || !"2.0.0".equals(graph.metadata().schemaVersion())) {
            errors.add("graph content/schema version must be 3.0.0/2.0.0");
        }
        if (!"4.0.0".equals(catalog.catalogVersion())) {
            errors.add("mapping catalog version must be 4.0.0");
        }
        if (!"1.4.0".equals(vocabulary.registryVersion())) {
            errors.add("vocabulary registry version must be 1.4.0");
        }
        validateValueRules(catalog, vocabulary, valueRules, errors);

        Set<String> nodeIds = new HashSet<>();
        for (KnowledgeGraph.GraphNode node : graph.nodes()) {
            if (!nodeIds.add(node.id())) errors.add("duplicate graph node id " + node.id());
        }
        Set<String> edgeIds = new HashSet<>();
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            if (!edgeIds.add(edge.id())) errors.add("duplicate graph edge id " + edge.id());
        }
        Set<String> groupIds = new HashSet<>();
        for (KnowledgeGraph.LogicalGroup group : graph.logicalGroups()) {
            if (!groupIds.add(group.id())) errors.add("duplicate logical-group id " + group.id());
            if (!nodeIds.contains(group.targetNode())) {
                errors.add("logical group " + group.id() + " references unknown target node");
            }
        }
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            if (!nodeIds.contains(edge.source())) errors.add("edge " + edge.id() + " has unknown source");
            if (!nodeIds.contains(edge.target())) errors.add("edge " + edge.id() + " has unknown target");
            validateEvidence(edge, errors);
        }

        for (GraphNodeMapping mapping : catalog.graphNodeMappings()) {
            for (GraphNodeMapping.TargetCondition condition : mapping.targetConditions()) {
                VocabularyRegistry.FieldDefinition definition =
                        vocabulary.definition(mapping.inputKey(), condition.valuePath());
                if (definition == null || !definition.recognizedValues().containsAll(condition.oneOf())) {
                    errors.add("target condition of " + mapping.inputKey() + " is outside recognized vocabulary");
                }
            }
        }

        Set<String> mappingPairs = new HashSet<>();
        for (ConditionFieldMapping mapping : catalog.conditionFieldMappings()) {
            String pair = mapping.edgeId() + "\u0000" + mapping.conditionField();
            if (!mappingPairs.add(pair)) errors.add("duplicate condition mapping pair " + pair);
            KnowledgeGraph.GraphEdge edge = graph.edges().stream()
                    .filter(candidate -> candidate.id().equals(mapping.edgeId())).findFirst().orElse(null);
            if (edge == null) {
                errors.add("mapping references unknown graph edge " + mapping.edgeId());
                continue;
            }
            KnowledgeGraph.Condition condition = edge.conditions() == null ? null
                    : edge.conditions().stream()
                            .filter(candidate -> candidate.field().equals(mapping.conditionField()))
                            .findFirst().orElse(null);
            if (condition == null) {
                errors.add("mapping pair has no graph condition " + pair);
                continue;
            }
            if (mapping.valuePath() != null) {
                if (!isValidJsonPointer(mapping.valuePath())) {
                    errors.add("malformed JSON Pointer " + mapping.valuePath());
                }
                VocabularyRegistry.FieldDefinition definition =
                        vocabulary.definition(mapping.inputKey(), mapping.valuePath());
                if (definition == null) {
                    errors.add("categorical mapping has no vocabulary definition " + mapping.inputKey()
                            + "/" + mapping.valuePath());
                } else {
                    if (!"string".equals(definition.expectedValueType())) {
                        errors.add("categorical mapping value type is incompatible with vocabulary");
                    }
                    if (condition.operator() == KnowledgeGraph.ConditionOperator.ONE_OF) {
                        for (var value : condition.value()) {
                            if (!definition.recognizedValues().contains(value.asString())) {
                                errors.add("graph one_of value '" + value.asString()
                                        + "' is outside recognized vocabulary");
                            }
                        }
                    }
                }
            }
        }
        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            if (edge.conditions() == null) continue;
            for (KnowledgeGraph.Condition condition : edge.conditions()) {
                boolean found = mappingPairs.contains(edge.id() + "\u0000" + condition.field());
                if (!found) errors.add("graph condition has no mapping " + edge.id() + "/" + condition.field());
            }
        }
        if (!errors.isEmpty()) {
            throw new IllegalStateException("Cross-artifact configuration inconsistency: "
                    + String.join("; ", errors));
        }
    }

    /** Every input has one rule, every input with choices has a vocabulary, and no other input has one. */
    private static void validateValueRules(MappingCatalog catalog,
            VocabularyRegistry vocabulary, ClinicalInputValueRules valueRules, List<String> errors) {
        Set<String> inputKeys = new HashSet<>();
        for (GraphNodeMapping mapping : catalog.graphNodeMappings()) {
            String inputKey = mapping.inputKey();
            inputKeys.add(inputKey);
            ClinicalInputValueRules.Rule rule = valueRules.rule(inputKey);
            if (rule == null) {
                errors.add("input has no value rule " + inputKey);
            } else if (rule.form().hasClassification()
                    != (vocabulary.definition(inputKey, ClinicalInputValueRules.CLASSIFICATION_PATH) != null)) {
                errors.add("value rule and vocabulary disagree about choices of " + inputKey);
            }
        }
        for (ClinicalInputValueRules.Rule rule : valueRules.rules()) {
            if (!inputKeys.contains(rule.inputKey())) {
                errors.add("value rule for unknown input " + rule.inputKey());
            }
        }
    }

    private static void validateEvidence(KnowledgeGraph.GraphEdge edge, List<String> errors) {
        Set<String> identities = new HashSet<>();
        for (KnowledgeGraph.EvidenceReference evidence : edge.evidence()) {
            String tuple = evidence.sourceId() + "\u0000" + evidence.document() + "\u0000"
                    + evidence.year() + "\u0000" + evidence.sourceVersion() + "\u0000"
                    + evidence.locator();
            if (!identities.add(tuple)) {
                errors.add("duplicate evidence identity within edge " + edge.id());
            }
        }
    }

    private static boolean isValidJsonPointer(String pointer) {
        if (pointer == null || pointer.isEmpty()) return true;
        if (!pointer.startsWith("/")) return false;
        for (int i = 0; i < pointer.length(); i++) {
            if (pointer.charAt(i) == '~' && (i + 1 >= pointer.length()
                    || (pointer.charAt(i + 1) != '0' && pointer.charAt(i + 1) != '1'))) return false;
        }
        return true;
    }
}
