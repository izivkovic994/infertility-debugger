package com.infertilitydebugger.backend.investigation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.function.Consumer;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ByteArrayResource;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.ResultAssociation;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;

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

    /** SHA-256 of the 14 entries of catalog version 1.1.0, commit 9cbaf46, written as compact JSON. */
    private static final String ENTRIES_OF_1_1_0 = "5bb06798c6f34ba3afb142f1ae83ab6d0f8efc9918fa1d053f9ef67e1dfcf481";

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
    void startupLoadsExactlyTheFiveApprovedAssociations() {
        assertEquals("1.2.0", started.version());
        assertEquals(List.of(
                new ResultAssociation("lab.prolactin_result", "PROLACTIN_MEASUREMENT", "E024", List.of("SRC-011"),
                        "Does not show that the record of the measurement is complete."),
                new ResultAssociation("imaging.pcom_report", "PELVIC_ULTRASOUND", "E019", List.of("SRC-007"),
                        "Does not show that endometriosis or the uterus was assessed."),
                new ResultAssociation("imaging.uterine_structural_report", "PELVIC_ULTRASOUND", "E040",
                        List.of("SRC-003"), "Does not show that the ovaries or endometriosis were assessed."),
                new ResultAssociation("lab.testosterone_result", "ANDROGEN_ASSESSMENT", "E018", List.of("SRC-007"),
                        "Does not show that the complete androgen assessment was performed."),
                new ResultAssociation("lab.amh_result", "OVARIAN_RESERVE_ASSESSMENT", "E039", List.of("SRC-003"),
                        "Does not show that the complete ovarian reserve assessment was performed.")),
                started.resultAssociations());
    }

    @Test
    void theFourteenEntriesAreIdenticalToVersion110() throws Exception {
        var entries = catalog().path("entries");
        assertEquals(14, entries.size());
        assertEquals(ENTRIES_OF_1_1_0, HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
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
        // E021 starts at the same investigation as E018, but its discovery is blocked.
        assertFails("edge without approved discovery: E021",
                catalog -> association(catalog, 3).put("edgeId", "E021"));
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
                        .put("investigationId", "PROLACTIN_MEASUREMENT").put("edgeId", "E025")
                        .put("limitation", "Another text."));
    }

    @Test
    void version110IsRejectedByTheSchemaAndByTheLoader() throws IOException {
        ObjectNode old = catalog();
        old.put("version", "1.1.0").remove("resultAssociations");
        assertTrue(assertThrows(IllegalStateException.class, () -> load(old, Files.readString(SCHEMA)))
                .getMessage().contains("schema errors"));

        // Also when the outdated file comes together with a schema that accepts it.
        ObjectNode oldSchema = (ObjectNode) mapper.readTree(Files.readString(SCHEMA));
        ((ObjectNode) oldSchema.path("properties").path("version")).put("const", "1.1.0");
        ((ObjectNode) oldSchema.path("properties")).remove("resultAssociations");
        ArrayNode required = (ArrayNode) oldSchema.path("required");
        required.remove(required.size() - 1);
        assertEquals("Investigation mapping version must be 1.2.0", assertThrows(IllegalStateException.class,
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
