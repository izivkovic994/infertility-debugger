package com.infertilitydebugger.backend.investigation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Answers;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Indication;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.RelevanceRule;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.ResultAssociation;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.WithheldRule;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Starts the application with the real catalog and schema. Each failure test changes one thing in the real catalog
 * and loads it with the real schema and the loader that startup uses.
 */
@SpringBootTest
class InvestigationResultAssociationTests {
    private static final Path CATALOG = Path.of("..", "app-specification", "investigation-target-mappings-v1.json");
    private static final Path SCHEMA = Path.of("..", "app-specification",
            "investigation-target-mappings-v1.schema.json");

    /** SHA-256 of the 13 entries of catalog version 2.0.0, commit f8c4e4a, written as compact JSON. */
    private static final String ENTRIES_OF_2_0_0 = "52a346d8798ee9ae446f9d7aec272a5fbcbc3683d9d27e5029c66fada77ccc37";

    @Autowired
    private InvestigationTargetMappingCatalog started;
    @Autowired
    private ObjectMapper mapper;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private MappingCatalog mapping;
    @Autowired
    private RelationshipEligibilityPolicy eligibility;
    @Autowired
    private SourceRegistry sources;

    @Test
    void startupLoadsExactlyTheNineApprovedAssociations() {
        assertEquals("2.1.0", started.version());
        assertEquals(List.of(
                new ResultAssociation("lab.prolactin_result", "PROLACTIN_MEASUREMENT", "E025",
                        List.of("SRC-011", "SRC-002"), Answers.COMPLETE,
                        "Does not show that the record of the measurement is complete."),
                new ResultAssociation("imaging.pcom_report", "PELVIC_ULTRASOUND", "E019",
                        List.of("SRC-007"), Answers.COMPLETE,
                        "Does not show that endometriosis or the uterus was assessed."),
                new ResultAssociation("imaging.uterine_structural_report", "PELVIC_ULTRASOUND", "E040",
                        List.of("SRC-003"), Answers.COMPLETE,
                        "Does not show that the ovaries or endometriosis were assessed."),
                new ResultAssociation("lab.testosterone_result", "ANDROGEN_ASSESSMENT", "E018",
                        List.of("SRC-007"), Answers.COMPLETE,
                        "Does not show that the complete androgen assessment was performed."),
                new ResultAssociation("lab.amh_result", "OVARIAN_RESERVE_ASSESSMENT", "E039",
                        List.of("SRC-003"), Answers.COMPLETE,
                        "Does not show that the complete ovarian reserve assessment was performed."),
                new ResultAssociation("lab.tsh_result", "THYROID_FUNCTION_ASSESSMENT", "E032",
                        List.of("SRC-002", "SRC-003"), Answers.COMPLETE,
                        "TSH only. Free T4 is not recorded in this version, and a normal TSH does not exclude every thyroid condition."),
                new ResultAssociation("lab.progesterone_result", "OVULATION_ASSESSMENT", "E058",
                        List.of("SRC-003", "SRC-002"), Answers.COMPLETE,
                        "Does not show whether the sample was taken at the right time in the cycle. The value is not interpreted."),
                new ResultAssociation("lab.fsh_result", "GONADOTROPIN_MEASUREMENT", "E070",
                        List.of("SRC-002", "SRC-007"), Answers.PART,
                        "One of the two results of this test. It is complete only when LH is recorded too."),
                new ResultAssociation("lab.lh_result", "GONADOTROPIN_MEASUREMENT", "E070",
                        List.of("SRC-002", "SRC-007"), Answers.PART,
                        "One of the two results of this test. It is complete only when FSH is recorded too.")),
                started.resultAssociations());
    }

    /** Version 2.1.0 adds one indication and changes nothing else in the entries. */
    @Test
    void theThirteenEntriesAreTheApprovedOnes() throws Exception {
        ObjectNode catalog = catalog();
        JsonNode indication = entry(catalog, "E025").remove("indicatedBy");
        assertEquals(new Indication("E060", "SRC-003", "PDF p. 4, printed p. 1030"), new Indication(
                indication.path("edgeId").asString(), indication.path("sourceReference").asString(),
                indication.path("locator").asString()));
        var entries = catalog.path("entries");
        assertEquals(13, entries.size());
        assertEquals(ENTRIES_OF_2_0_0, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(mapper.writeValueAsString(entries).getBytes(StandardCharsets.UTF_8))));
    }

    @Test
    void anUnknownInputFails() {
        assertFails("unknown input", catalog -> association(catalog, 0).put("inputKey", "lab.not_an_input"));
    }

    @Test
    void aMissingEdgeFails() {
        assertFails("unknown graph edge E999", catalog -> association(catalog, 0).put("edgeId", "E999"));
    }

    @Test
    void anEdgeOfAnotherInvestigationFails() {
        assertFails("edge of another investigation: E018",
                catalog -> association(catalog, 0).put("edgeId", "E018"));
    }

    @Test
    void anEdgeWithoutApprovedDiscoveryFails() {
        assertFails("edge without approved discovery: E018", catalog -> entry(catalog, "E018")
                .put("subjectApplicabilityAuthorization", "BLOCKED"));
    }

    @Test
    void aRelationshipThatOnlyGivesContextKeepsItsRelatedResult() {
        assertEquals(RelevanceRule.NONE, started("E040").relevanceRule());
        assertFalse(started("E040").discoveryApproved());
        assertTrue(started.resultAssociations().stream().anyMatch(row -> row.edgeId().equals("E040")));
    }

    @Test
    void theRulesOfTheCatalogAreLoadedAsApproved() {
        assertEquals(Map.of("E002", RelevanceRule.NONE, "E040", RelevanceRule.NONE,
                "E025", RelevanceRule.LISTED_CAUSE, "E032", RelevanceRule.LISTED_CAUSE,
                "E058", RelevanceRule.CONDITION, "E069", RelevanceRule.CONDITION, "E070", RelevanceRule.CONDITION),
                started.entries().stream().filter(entry -> entry.relevanceRule() != RelevanceRule.OPEN_CAUSE)
                        .collect(Collectors.toMap(Entry::edgeId, Entry::relevanceRule)));
        var withheld = new WithheldRule(List.of("lab.fsh_result", "lab.estradiol_result"),
                "FSH or estradiol is recorded as low. The source asks for this evaluation when FSH and estradiol "
                        + "are normal.", "SRC-003", "PDF p. 4, printed p. 1030");
        for (Entry entry : started.entries()) {
            boolean feature = Set.of("E018", "E019").contains(entry.edgeId());
            assertEquals(feature ? "LG006" : null, entry.missingFeatureOfGroup(), entry.edgeId());
            assertEquals(feature ? withheld : null, entry.withheldWhen(), entry.edgeId());
            assertEquals(entry.edgeId().equals("E025") ? new Indication("E060", "SRC-003", "PDF p. 4, printed p. 1030")
                    : null, entry.indicatedBy(), entry.edgeId());
        }
    }

    @Test
    void rulesThatDoNotFitTheGraphOrTheInputsFail() {
        assertFails("Discovery and relevance rule contradict each other E039",
                catalog -> entry(catalog, "E039").put("relevanceRule", "NONE"));
        assertFails("Discovery and relevance rule contradict each other E002",
                catalog -> entry(catalog, "E002").put("relevanceRule", "OPEN_CAUSE"));
        assertFails("Relevance by condition needs a graph condition E039",
                catalog -> entry(catalog, "E039").put("relevanceRule", "CONDITION"));
        assertFails("unknown counted group: LG999",
                catalog -> entry(catalog, "E018").put("missingFeatureOfGroup", "LG999"));
        assertFails("unknown counted group: LG001",
                catalog -> entry(catalog, "E018").put("missingFeatureOfGroup", "LG001"));
        assertFails("unknown input lab.not_an_input", catalog -> ((ArrayNode) entry(catalog, "E018")
                .path("withheldWhen").path("anyInputRecordedLow")).add("lab.not_an_input"));
        assertFails("unregistered source SRC-999", catalog -> ((ObjectNode) entry(catalog, "E018")
                .path("withheldWhen")).put("sourceReference", "SRC-999"));
        assertFails("schema errors", catalog -> entry(catalog, "E018").put("relevanceRule", "ALWAYS"));
        assertFails("schema errors", catalog -> association(catalog, 0).put("answers", "MAYBE"));
    }

    /** The relationship must exist, support the same target and hold the cited passage. */
    @Test
    void anIndicationThatDoesNotFitTheGraphFails() {
        assertFails("Indication by unknown graph edge E999", catalog -> indication(catalog).put("edgeId", "E999"));
        // E056 supports another cause. E031 ends at hyperprolactinemia, but does not support it.
        for (String edge : List.of("E056", "E031")) {
            assertFails("does not support HYPERPROLACTINEMIA: " + edge,
                    catalog -> indication(catalog).put("edgeId", edge));
        }
        assertFails("without this passage in the evidence of E060",
                catalog -> indication(catalog).put("sourceReference", "SRC-002"));
        assertFails("without this passage in the evidence of E060",
                catalog -> indication(catalog).put("locator", "PDF p. 5"));
        assertFails("An indication does not fit the relevance rule of E043", catalog -> entry(catalog, "E043")
                .set("indicatedBy", indication(catalog)));
        assertFails("schema errors", catalog -> indication(catalog).remove("locator"));
    }

    private static ObjectNode indication(ObjectNode catalog) {
        return (ObjectNode) entry(catalog, "E025").path("indicatedBy");
    }

    @Test
    void anUnregisteredSourceFails() {
        assertFails("unregistered source SRC-999",
                catalog -> ((ArrayNode) association(catalog, 0).path("sourceReferences")).add("SRC-999"));
    }

    @Test
    void aRepeatedPairFailsEvenWithAnotherEdgeAndLimitation() {
        assertFails("Duplicate result association lab.prolactin_result -> PROLACTIN_MEASUREMENT",
                catalog -> association(catalog, 1).put("inputKey", "lab.prolactin_result")
                        .put("investigationId", "PROLACTIN_MEASUREMENT").put("edgeId", "E068")
                        .put("limitation", "Another text."));
    }

    @Test
    void anEarlierVersionIsRejectedByTheSchemaAndByTheLoader() throws IOException {
        ObjectNode old = catalog();
        old.put("version", "1.2.0").remove("resultAssociations");
        assertTrue(assertThrows(IllegalStateException.class, () -> load(old, Files.readString(SCHEMA)))
                .getMessage().contains("schema errors"));

        // Also when the outdated file comes together with a schema that accepts it.
        ObjectNode oldSchema = (ObjectNode) mapper.readTree(Files.readString(SCHEMA));
        ((ObjectNode) oldSchema.path("properties").path("version")).put("const", "1.2.0");
        ((ObjectNode) oldSchema.path("properties")).remove("resultAssociations");
        ArrayNode required = (ArrayNode) oldSchema.path("required");
        required.remove(required.size() - 1);
        assertEquals("Investigation mapping version must be 2.1.0", assertThrows(IllegalStateException.class,
                () -> load(old, oldSchema.toString())).getMessage());
    }

    private void assertFails(String message, Consumer<ObjectNode> change) {
        ObjectNode changed = catalog();
        change.accept(changed);
        var failure = assertThrows(IllegalStateException.class, () -> load(changed, read(SCHEMA)));
        assertTrue(failure.getMessage().contains(message), failure.getMessage());
    }

    private InvestigationTargetMappingCatalog load(ObjectNode catalog, String schema) {
        return new InvestigationTargetMappingLoader(mapper).load(resource(catalog.toString()), resource(schema),
                graph, mapping, eligibility, sources);
    }

    private ObjectNode catalog() {
        return (ObjectNode) mapper.readTree(read(CATALOG));
    }

    private Entry started(String edgeId) {
        return started.entries().stream().filter(entry -> entry.edgeId().equals(edgeId)).findFirst().orElseThrow();
    }

    private static ObjectNode entry(ObjectNode catalog, String edgeId) {
        return (ObjectNode) catalog.path("entries").valueStream()
                .filter(entry -> edgeId.equals(entry.path("edgeId").asString())).findFirst().orElseThrow();
    }

    private static ObjectNode association(ObjectNode catalog, int index) {
        return (ObjectNode) catalog.path("resultAssociations").get(index);
    }

    private static ByteArrayResource resource(String json) {
        return new ByteArrayResource(json.getBytes(StandardCharsets.UTF_8));
    }

    private static String read(Path file) {
        try {
            return Files.readString(file);
        } catch (IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        }
    }
}
