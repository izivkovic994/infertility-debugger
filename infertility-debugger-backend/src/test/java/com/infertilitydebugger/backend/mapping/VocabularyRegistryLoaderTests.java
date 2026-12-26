package com.infertilitydebugger.backend.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.graph.CrossArtifactValidator;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;

import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** TASK-058: vocabulary 1.4.0, and the versions that the artifacts must share. */
class VocabularyRegistryLoaderTests {
    private static final String REGISTRY = "clinical-inputs/clinical-input-value-vocabularies-v1.json";
    private static final String SCHEMA = "clinical-inputs/clinical-input-value-vocabularies-v1.schema.json";

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final VocabularyRegistryLoader loader = new VocabularyRegistryLoader(mapper);

    @Test
    void theInconclusiveValuesAreLoadedAsApproved() throws IOException {
        VocabularyRegistry registry = loader.load(text(REGISTRY), text(SCHEMA));
        assertEquals("1.4.0", registry.registryVersion());
        Map.of("history.menstrual_pattern", Set.of("OTHER_OR_AMBIGUOUS"),
                "investigation.tubal_patency_assessment", Set.of("UNCLEAR"),
                "investigation.semen_analysis", Set.of("UNCLEAR"),
                "imaging.uterine_structural_report", Set.of("UNCLEAR")).forEach((inputKey, values) ->
                        assertEquals(values, registry.definition(inputKey, "/classification").inconclusiveValues()));
        for (String analyte : List.of("lh", "fsh", "estradiol", "testosterone", "prolactin", "amh", "tsh")) {
            var definition = registry.definition("lab." + analyte + "_result", "/classification");
            assertEquals(Set.of("LOW", "NORMAL", "RAISED"), definition.recognizedValues());
            assertEquals(Set.of(), definition.inconclusiveValues());
        }
    }

    @Test
    void anUnknownInconclusiveValueFails() throws IOException {
        ObjectNode changed = (ObjectNode) mapper.readTree(text(REGISTRY));
        ((ArrayNode) changed.get("fieldDefinitions").get(0).get("inconclusiveValues")).set(0, "NOT_A_VALUE");
        assertFails("inconclusive value is not a recognized value of history.menstrual_pattern",
                mapper.writeValueAsString(changed), text(SCHEMA));
    }

    @Test
    void anEarlierVersionFails() throws IOException {
        String earlier = text(REGISTRY).replace("\"1.4.0\"", "\"1.2.0\"");
        assertFails("schema errors", earlier, text(SCHEMA));
        assertFails("unsupported or incorrectly owned", earlier, text(SCHEMA).replace("\"1.4.0\"", "\"1.2.0\""));
    }

    /** The loaders accept only their own versions; this check also covers a combination that does not belong together. */
    @Test
    void artifactsOfDifferentVersionsDoNotStartTogether() throws IOException {
        KnowledgeGraph graph = new GraphLoader(mapper).load(Path.of("..", "fertility-knowledge-graph",
                "fertility-knowledge-graph.json"));
        var mappings = new MappingCatalogLoader(mapper);
        MappingCatalog current = mappings.load(text("mappings/clinical-input-to-graph-v2.json"),
                text("mappings/clinical-input-to-graph-v2.schema.json"), graph);
        // Catalog 1.0.0 is kept for tests only.
        MappingCatalog first = mappings.load(text("mappings/clinical-input-to-graph-v1.json"),
                text("mappings/clinical-input-to-graph-v1.schema.json"), graph);
        VocabularyRegistry vocabulary = loader.load(text(REGISTRY), text(SCHEMA));
        CrossArtifactValidator.validate(graph, current, vocabulary, rules());

        ObjectNode earlier = mapper.valueToTree(graph);
        ((ObjectNode) earlier.get("metadata")).put("version", "2.2.0");
        KnowledgeGraph earlierGraph = mapper.treeToValue(earlier, KnowledgeGraph.class);
        assertInconsistent("graph content/schema version", earlierGraph, current, vocabulary);
        assertInconsistent("mapping catalog version must be 4.0.0", graph, first, vocabulary);
        assertInconsistent("vocabulary registry version must be 1.4.0", graph, current,
                new VocabularyRegistry("1.2.0", List.of()));
    }

    private static ClinicalInputValueRules rules() {
        return new ClinicalInputValueRulesLoader(JsonMapper.builder().build()).load(
                new ClassPathResource("clinical-inputs/clinical-input-value-rules-v1.json"),
                new ClassPathResource("clinical-inputs/clinical-input-value-rules-v1.schema.json"));
    }

    private static void assertInconsistent(String message, KnowledgeGraph graph, MappingCatalog catalog,
            VocabularyRegistry vocabulary) {
        var failure = assertThrows(IllegalStateException.class,
                () -> CrossArtifactValidator.validate(graph, catalog, vocabulary, rules()));
        assertTrue(failure.getMessage().contains(message), failure.getMessage());
    }

    private void assertFails(String message, String registry, String schema) {
        var failure = assertThrows(IllegalStateException.class, () -> loader.load(registry, schema));
        assertTrue(failure.getCause().getMessage().contains(message), failure.getCause().getMessage());
    }

    private static String text(String resource) throws IOException {
        return new ClassPathResource(resource).getContentAsString(StandardCharsets.UTF_8);
    }
}
