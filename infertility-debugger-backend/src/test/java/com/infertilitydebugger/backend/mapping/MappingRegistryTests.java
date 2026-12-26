package com.infertilitydebugger.backend.mapping;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;
import tools.jackson.databind.json.JsonMapper;

class MappingRegistryTests {

    private static final Path AUTHORITATIVE_GRAPH = Path.of("..", "fertility-knowledge-graph",
            "fertility-knowledge-graph.json");
    private static final String CATALOG_RESOURCE = "mappings/clinical-input-to-graph-v1.json";
    private static final String SCHEMA_RESOURCE = "mappings/clinical-input-to-graph-v1.schema.json";
    private static final String V2_CATALOG_RESOURCE = "mappings/clinical-input-to-graph-v2.json";
    private static final String V2_SCHEMA_RESOURCE = "mappings/clinical-input-to-graph-v2.schema.json";

    private final JsonMapper mapper = JsonMapper.builder().build();
    private MappingCatalogLoader loader;
    private KnowledgeGraph graph;
    private String catalogJson;
    private String schemaJson;
    private MappingRegistry registry;

    @BeforeEach
    void setUp() throws IOException {
        loader = new MappingCatalogLoader(mapper);
        graph = new GraphLoader(mapper).load(AUTHORITATIVE_GRAPH);
        catalogJson = resourceText(CATALOG_RESOURCE);
        schemaJson = resourceText(SCHEMA_RESOURCE);
        registry = new MappingRegistry(loader.load(catalogJson, schemaJson, graph));
    }

    @Test
    void loadsApprovedCatalogWithExpectedCounts() {
        MappingCatalog catalog = loader.load(catalogJson, schemaJson, graph);

        assertEquals("1.0.0", catalog.catalogVersion());
        assertEquals(32, catalog.graphNodeMappings().size());
        assertEquals(22, catalog.graphNodeMappings().stream()
                .filter(mapping -> mapping.status() == MappingStatus.MAPPED).count());
        assertEquals(10, catalog.graphNodeMappings().stream()
                .filter(mapping -> mapping.status() == MappingStatus.UNMAPPED).count());
        assertEquals(2, catalog.conditionFieldMappings().size());
    }

    @Test
    void returnsEveryApprovedMappedTarget() {
        Map<String, String> expected = Map.ofEntries(
                Map.entry("history.menstrual_pattern", "MENSTRUAL_PATTERN"),
                Map.entry("symptom.dysmenorrhea", "DYSMENORRHEA"),
                Map.entry("symptom.deep_dyspareunia", "DEEP_DYSPAREUNIA"),
                Map.entry("symptom.galactorrhea", "GALACTORRHEA"),
                Map.entry("imaging.pcom_report", "POLYCYSTIC_OVARIAN_MORPHOLOGY"),
                Map.entry("lab.lh_result", "LH"),
                Map.entry("lab.fsh_result", "FSH"),
                Map.entry("lab.estradiol_result", "ESTRADIOL"),
                Map.entry("lab.amh_result", "AMH"),
                Map.entry("lab.prolactin_result", "PROLACTIN"),
                Map.entry("lab.tsh_result", "TSH"),
                Map.entry("lab.testosterone_result", "TESTOSTERONE"),
                Map.entry("investigation.thyroid_function_assessment", "THYROID_FUNCTION_ASSESSMENT"),
                Map.entry("investigation.prolactin_measurement", "PROLACTIN_MEASUREMENT"),
                Map.entry("investigation.androgen_assessment", "ANDROGEN_ASSESSMENT"),
                Map.entry("investigation.ovarian_reserve_assessment", "OVARIAN_RESERVE_ASSESSMENT"),
                Map.entry("investigation.ovulation_assessment", "OVULATION_ASSESSMENT"),
                Map.entry("investigation.pelvic_ultrasound", "PELVIC_ULTRASOUND"),
                Map.entry("investigation.tubal_patency_assessment", "TUBAL_PATENCY_ASSESSMENT"),
                Map.entry("investigation.semen_analysis", "SEMEN_ANALYSIS"),
                Map.entry("context.body_weight", "BODY_WEIGHT_CONTEXT"),
                Map.entry("context.reported_diet_exercise_training", "ENERGY_AVAILABILITY_CONTEXT"));

        expected.forEach((key, nodeId) -> {
            GraphNodeLookupResult result = registry.lookupGraphNodes(key);
            assertEquals(MappingStatus.MAPPED, result.status(), key);
            assertEquals(List.of(nodeId), result.graphNodeTargets(), key);
        });
    }

    @Test
    void returnsAllRecognizedUnmappedInputsWithEmptyTargets() {
        List<String> unmapped = List.of(
                "imaging.uterine_structural_report", "person.age", "couple.trying_duration",
                "test.pregnancy_result", "symptom.acne", "symptom.hirsutism",
                "history.chlamydia_treatment", "history.ectopic_pregnancy",
                "lab.progesterone_result", "assessment.antral_follicle_count");

        for (String key : unmapped) {
            GraphNodeLookupResult result = registry.lookupGraphNodes(key);
            assertEquals(MappingStatus.UNMAPPED, result.status(), key);
            assertTrue(result.graphNodeTargets().isEmpty(), key);
            assertFalse(result.restrictions().isEmpty(), key);
        }
    }

    @Test
    void unknownKeysAreOutOfContractAndOldEnergyAliasIsNotRetained() {
        assertEquals(MappingStatus.OUT_OF_CONTRACT,
                registry.lookupGraphNodes("symptom.unspecified").status());
        assertEquals(MappingStatus.OUT_OF_CONTRACT,
                registry.lookupGraphNodes("context.energy_availability").status());
        assertEquals("ENERGY_AVAILABILITY_CONTEXT",
                registry.lookupGraphNodes("context.reported_diet_exercise_training")
                        .graphNodeTargets().getFirst());
    }

    @Test
    void returnsBothConditionFieldMappingsSeparatelyFromNodeLookup() {
        ConditionFieldMapping dysmenorrhea = registry.lookupConditionField("symptom.dysmenorrhea").orElseThrow();
        ConditionFieldMapping deepDyspareunia = registry.lookupConditionField("symptom.deep_dyspareunia")
                .orElseThrow();

        assertEquals("E052", dysmenorrhea.edgeId());
        assertEquals("dysmenorrhea", dysmenorrhea.conditionField());
        assertEquals("present", dysmenorrhea.operator());
        assertEquals("E053", deepDyspareunia.edgeId());
        assertEquals("deep_dyspareunia", deepDyspareunia.conditionField());
        assertEquals("present", deepDyspareunia.operator());
        assertTrue(registry.lookupConditionField("symptom.galactorrhea").isEmpty());
        assertEquals(List.of("DYSMENORRHEA"),
                registry.lookupGraphNodes("symptom.dysmenorrhea").graphNodeTargets());
        assertEquals(MappingStatus.MAPPED,
                registry.lookupGraphNodes("symptom.dysmenorrhea").status());
    }

    @Test
    void catalogSupportsMultipleTargetsWithoutRewritingThem() {
        ObjectNode changed = (ObjectNode) mapper.readTree(catalogJson);
        ArrayNode targets = (ArrayNode) changed.withArray("graphNodeMappings").get(0).get("graphNodeTargets");
        String existingTarget = targets.get(0).asString();
        String additionalTarget = graph.nodes().stream().map(KnowledgeGraph.GraphNode::id)
                .filter(id -> !id.equals(existingTarget)).findFirst().orElseThrow();
        targets.add(additionalTarget);

        MappingRegistry fixtureRegistry = new MappingRegistry(
                loader.load(mapper.writeValueAsString(changed), schemaJson, graph));

        assertEquals(2, fixtureRegistry.lookupGraphNodes("history.menstrual_pattern")
                .graphNodeTargets().size());
        assertEquals(targets.get(0).asString(), fixtureRegistry.lookupGraphNodes("history.menstrual_pattern")
                .graphNodeTargets().get(0));
        assertEquals(targets.get(1).asString(), fixtureRegistry.lookupGraphNodes("history.menstrual_pattern")
                .graphNodeTargets().get(1));
    }

    @Test
    void rejectsMalformedCatalogJsonAndSchemaViolations() {
        MappingCatalogException malformed = assertThrows(MappingCatalogException.class,
                () -> loader.load("{ invalid", schemaJson, graph));
        assertEquals(MappingCatalogException.Category.INVALID_JSON, malformed.category());

        ObjectNode changed = (ObjectNode) mapper.readTree(catalogJson);
        changed.put("catalogVersion", "2.0.0");
        MappingCatalogException schemaFailure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(changed), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.SCHEMA, schemaFailure.category());

        ObjectNode mappedWithoutTarget = (ObjectNode) mapper.readTree(catalogJson);
        ((ArrayNode) mappedWithoutTarget.withArray("graphNodeMappings").get(0)
                .get("graphNodeTargets")).removeAll();
        MappingCatalogException emptyTargets = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(mappedWithoutTarget), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.SCHEMA, emptyTargets.category());

        ObjectNode unmappedWithTarget = (ObjectNode) mapper.readTree(catalogJson);
        ArrayNode unmappedTargets = (ArrayNode) unmappedWithTarget.withArray("graphNodeMappings")
                .get(22).get("graphNodeTargets");
        unmappedTargets.add(graph.nodes().getFirst().id());
        MappingCatalogException targetOnUnmapped = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(unmappedWithTarget), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.SCHEMA, targetOnUnmapped.category());
    }

    @Test
    void rejectsDuplicateKeysAndUnexpectedCatalogCounts() {
        ObjectNode duplicate = (ObjectNode) mapper.readTree(catalogJson);
        duplicate.withArray("graphNodeMappings").get(1);
        ((ObjectNode) duplicate.withArray("graphNodeMappings").get(1))
                .put("inputKey", "history.menstrual_pattern");
        MappingCatalogException duplicateFailure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(duplicate), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.STRUCTURE, duplicateFailure.category());

        ObjectNode missingEntry = (ObjectNode) mapper.readTree(catalogJson);
        missingEntry.withArray("graphNodeMappings").remove(0);
        MappingCatalogException countFailure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(missingEntry), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.STRUCTURE, countFailure.category());
    }

    @Test
    void rejectsUnknownGraphNodeAndEdgeConditionReferences() {
        ObjectNode nodeFixture = (ObjectNode) mapper.readTree(catalogJson);
        ArrayNode changedTargets = (ArrayNode) nodeFixture.withArray("graphNodeMappings")
                .get(0).get("graphNodeTargets");
        changedTargets.removeAll();
        changedTargets.add("NO_SUCH_NODE");
        MappingCatalogException nodeFailure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(nodeFixture), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.GRAPH_REFERENCE, nodeFailure.category());

        ObjectNode edgeFixture = (ObjectNode) mapper.readTree(catalogJson);
        ((ObjectNode) edgeFixture.withArray("conditionFieldMappings").get(0)).put("edgeId", "E999");
        MappingCatalogException edgeFailure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(edgeFixture), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.GRAPH_REFERENCE, edgeFailure.category());
    }

    @Test
    void rejectsConditionFieldsOrOperatorsThatDoNotMatchGraph() {
        ObjectNode fieldFixture = (ObjectNode) mapper.readTree(catalogJson);
        ((ObjectNode) fieldFixture.withArray("conditionFieldMappings").get(0))
                .put("conditionField", "wrong_field");
        MappingCatalogException fieldFailure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(fieldFixture), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.GRAPH_REFERENCE, fieldFailure.category());

        ObjectNode operatorFixture = (ObjectNode) mapper.readTree(catalogJson);
        ((ObjectNode) operatorFixture.withArray("conditionFieldMappings").get(0))
                .put("operator", "absent");
        MappingCatalogException operatorFailure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(operatorFixture), schemaJson, graph));
        assertEquals(MappingCatalogException.Category.SCHEMA, operatorFailure.category());
    }

    @Test
    void lookupDoesNotEvaluateInformationStatesOrMutateClinicalInput() {
        ClinicalInput input = new ClinicalInput("input-1", "symptom.dysmenorrhea",
                InformationState.POSITIVE, mapper.readTree("{\"reported\":true}"),
                SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.PATIENT_REPORTED,
                        "reported", null, Instant.parse("2026-01-01T00:00:00Z"), null));
        JsonNode originalValue = input.value();
        ClinicalInput conflictingRecord = new ClinicalInput("input-2", "symptom.dysmenorrhea",
                InformationState.NEGATIVE, mapper.readTree("{\"reported\":false}"),
                SubjectAttribution.partnerTwo(),
                new InputProvenance(InputProvenance.Origin.PATIENT_REPORTED,
                        "separately reported", null, Instant.parse("2026-01-02T00:00:00Z"), null));
        JsonNode conflictingValue = conflictingRecord.value();
        List<ClinicalInput> records = List.of(input, conflictingRecord);
        ConditionFieldMapping lookup = registry.lookupConditionField(input.concept()).orElseThrow();
        registry.lookupGraphNodes(input.concept());
        registry.lookupConditionField(conflictingRecord.concept());

        assertEquals("E052", lookup.edgeId());
        assertEquals(2, records.size());
        assertEquals(InformationState.POSITIVE, input.state());
        assertEquals(InformationState.NEGATIVE, conflictingRecord.state());
        assertEquals(SubjectAttribution.partnerOne(), input.attribution());
        assertEquals(SubjectAttribution.partnerTwo(), conflictingRecord.attribution());
        assertEquals(originalValue, input.value());
        assertEquals(conflictingValue, conflictingRecord.value());
        assertEquals("present", lookup.operator());
    }

    @Test
    void v2LoadsTheApprovedCounts() throws IOException {
        MappingCatalog catalog = loader.load(resourceText(V2_CATALOG_RESOURCE), resourceText(V2_SCHEMA_RESOURCE), graph);

        assertEquals("4.0.0", catalog.catalogVersion());
        assertEquals(36, catalog.graphNodeMappings().size());
        assertEquals(29, catalog.graphNodeMappings().stream()
                .filter(mapping -> mapping.status() == MappingStatus.MAPPED).count());
    }

    @Test
    void anEarlierV2VersionIsRejectedByTheSchemaAndByTheLoader() throws IOException {
        String earlier = resourceText(V2_CATALOG_RESOURCE).replace("\"catalogVersion\": \"4.0.0\"",
                "\"catalogVersion\": \"2.2.0\"");
        String v2Schema = resourceText(V2_SCHEMA_RESOURCE);
        assertThrows(MappingCatalogException.class, () -> loader.load(earlier, v2Schema, graph));
        MappingCatalogException failure = assertThrows(MappingCatalogException.class,
                () -> loader.load(earlier, v2Schema.replace("\"4.0.0\"", "\"2.2.0\""), graph));
        assertEquals(MappingCatalogException.Category.STRUCTURE, failure.category());
    }

    @Test
    void v2CountFailureReportsTheV2ConditionFieldExpectation() throws IOException {
        ObjectNode changed = (ObjectNode) mapper.readTree(resourceText(V2_CATALOG_RESOURCE));
        changed.withArray("conditionFieldMappings").remove(0);
        String v2Schema = resourceText(V2_SCHEMA_RESOURCE);

        MappingCatalogException failure = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(changed), v2Schema, graph));

        assertEquals(MappingCatalogException.Category.STRUCTURE, failure.category());
        assertTrue(failure.getMessage().contains("and 25 condition-field entries; got 36"), failure.getMessage());
        assertTrue(failure.getMessage().contains("and 24 condition-field entries"), failure.getMessage());
    }

    @Test
    void v2ValuePathMustBePresentExactlyForCategoricalConditions() throws IOException {
        String v2Catalog = resourceText(V2_CATALOG_RESOURCE);
        String v2Schema = resourceText(V2_SCHEMA_RESOURCE);
        assertEquals(25, loader.load(v2Catalog, v2Schema, graph).conditionFieldMappings().size());

        ObjectNode categoricalWithoutPath = (ObjectNode) mapper.readTree(v2Catalog);
        conditionMapping(categoricalWithoutPath, "E001").remove("valuePath");
        MappingCatalogException missingPath = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(categoricalWithoutPath), v2Schema, graph));
        assertEquals(MappingCatalogException.Category.GRAPH_REFERENCE, missingPath.category());

        ObjectNode presentWithPath = (ObjectNode) mapper.readTree(v2Catalog);
        conditionMapping(presentWithPath, "E052").put("valuePath", "/classification");
        MappingCatalogException unexpectedPath = assertThrows(MappingCatalogException.class,
                () -> loader.load(mapper.writeValueAsString(presentWithPath), v2Schema, graph));
        assertEquals(MappingCatalogException.Category.GRAPH_REFERENCE, unexpectedPath.category());
    }

    private static ObjectNode conditionMapping(ObjectNode catalog, String edgeId) {
        for (JsonNode entry : catalog.withArray("conditionFieldMappings")) {
            if (edgeId.equals(entry.path("edgeId").asString())) return (ObjectNode) entry;
        }
        throw new AssertionError("no condition mapping for " + edgeId);
    }

    private String resourceText(String path) throws IOException {
        try (var input = new ClassPathResource(path).getInputStream()) {
            return new String(input.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
    }
}
