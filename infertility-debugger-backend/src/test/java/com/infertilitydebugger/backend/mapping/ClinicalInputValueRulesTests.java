package com.infertilitydebugger.backend.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.graph.CrossArtifactValidator;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** TASK-069: the value rules, their sources, and their agreement with the other artifacts. */
class ClinicalInputValueRulesTests {
    private static final String RULES = "clinical-inputs/clinical-input-value-rules-v1.json";
    private static final String SCHEMA = "clinical-inputs/clinical-input-value-rules-v1.schema.json";

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final ClinicalInputValueRulesLoader loader = new ClinicalInputValueRulesLoader(mapper);

    /** A unit is taken from a registered source, or is marked as added by the Project Owner. */
    @Test
    void everyLaboratoryUnitStatesWhereItComesFrom() throws IOException {
        Set<String> registered = new HashSet<>();
        mapper.readTree(Path.of("..", "fertility-knowledge-graph", "data", "sources.json").toFile())
                .findValues("source_id").forEach(id -> registered.add(id.asString()));
        List<String> added = new ArrayList<>();
        for (JsonNode rule : mapper.readTree(text(RULES)).get("inputs")) {
            if (!rule.get("form").asString().equals("LABORATORY")) continue;
            for (JsonNode unit : rule.get("units")) {
                boolean owner = unit.path("addedByProjectOwner").asBoolean(false);
                assertEquals(owner, !unit.has("sources"), unit::toString);
                if (owner) added.add(rule.get("inputKey").asString() + " " + unit.get("unit").asString());
                unit.path("sources").forEach(source ->
                        assertTrue(registered.contains(source.get("sourceReference").asString()), source::toString));
            }
        }
        assertEquals(List.of("lab.lh_result mIU/mL", "lab.estradiol_result pmol/L", "lab.testosterone_result nmol/L"),
                added.stream().sorted((a, b) -> order(a) - order(b)).toList());
    }

    private static int order(String unit) {
        return List.of("lab.lh_result mIU/mL", "lab.estradiol_result pmol/L", "lab.testosterone_result nmol/L")
                .indexOf(unit);
    }

    @Test
    void anInvalidFileFails() throws IOException {
        String rules = text(RULES);
        for (String[] change : new String[][] {{"\"rulesVersion\": \"1.0.0\"", "\"rulesVersion\": \"0.9.0\""},
                {"\"form\": \"TEXT\"", "\"form\": \"ANYTHING\""}, {"\"minimum\": 10, ", ""},
                {"\"form\": \"TEXT\"", "\"form\": \"TEXT\", \"minimum\": 1"}}) {
            assertTrue(rules.contains(change[0]));
            assertThrows(IllegalStateException.class,
                    () -> loader.load(rules.replace(change[0], change[1]), text(SCHEMA)), change[1]);
        }
        assertThrows(IllegalArgumentException.class, () -> loader.load(
                rules.replace("\"inputKey\": \"symptom.acne\"", "\"inputKey\": \"symptom.hirsutism\""), text(SCHEMA)));
    }

    @Test
    void everyInputNeedsItsOwnRule() throws IOException {
        KnowledgeGraph graph = new GraphLoader(mapper).load(Path.of("..", "fertility-knowledge-graph",
                "fertility-knowledge-graph.json"));
        MappingCatalog catalog = new MappingCatalogLoader(mapper).load(
                text("mappings/clinical-input-to-graph-v2.json"),
                text("mappings/clinical-input-to-graph-v2.schema.json"), graph);
        VocabularyRegistry vocabulary = new VocabularyRegistryLoader(mapper).load(
                text("clinical-inputs/clinical-input-value-vocabularies-v1.json"),
                text("clinical-inputs/clinical-input-value-vocabularies-v1.schema.json"));
        for (String[] change : new String[][] {
                {"symptom.acne", "symptom.other", "input has no value rule symptom.acne"},
                {"symptom.acne", "symptom.other", "value rule for unknown input symptom.other"}}) {
            var rules = loader.load(text(RULES).replace(change[0], change[1]), text(SCHEMA));
            var failure = assertThrows(IllegalStateException.class,
                    () -> CrossArtifactValidator.validate(graph, catalog, vocabulary, rules));
            assertTrue(failure.getMessage().contains(change[2]), failure.getMessage());
        }
        var withoutChoices = loader.load(text(RULES).replace(
                "{\"inputKey\": \"context.weight_change\", \"form\": \"CLASSIFICATION\"}",
                "{\"inputKey\": \"context.weight_change\", \"form\": \"TEXT\"}"), text(SCHEMA));
        var failure = assertThrows(IllegalStateException.class,
                () -> CrossArtifactValidator.validate(graph, catalog, vocabulary, withoutChoices));
        assertTrue(failure.getMessage().contains("disagree about choices of context.weight_change"));
    }

    private static String text(String resource) throws IOException {
        return new ClassPathResource(resource).getContentAsString(StandardCharsets.UTF_8);
    }
}
