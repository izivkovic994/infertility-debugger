package com.infertilitydebugger.backend.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.InfertilityDebuggerBackendApplication;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.EvidenceReference;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphEdge;

import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Explainability Section 3.6. Each failure test changes one thing in the real resource or graph and uses the
 * loader and the schema of the application startup.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class SourcePassageSelectionTests {
    private static final String RESOURCE = "explanations/source-passage-selection-v1.json";
    private static final String SCHEMA = "explanations/source-passage-selection-v1.schema.json";

    private static final Map<String, String> SHORT = new LinkedHashMap<>();
    static {
        String endometriosis = "Raises consideration of endometriosis only; symptom-based prediction is weak and "
                + "incomplete, and the symptom does not confirm the condition.";
        String tubal = "Risk history only, not demonstrated tubal obstruction. Raises consideration of a tubal factor "
                + "that still requires assessment; it neither establishes tubal damage nor identifies the cause of "
                + "infertility.";
        SHORT.put("E011", "Low or low-normal LH is part of the characteristic profile described; interpret with the "
                + "full evaluation, not alone.");
        SHORT.put("E012", "Normal FSH, usually higher than LH, is part of the characteristic profile described; not a "
                + "stand-alone rule.");
        SHORT.put("E013", "Estradiol below 50 pg/mL is described as characteristic; the source explicitly states that "
                + "no single estradiol value confirms FHA.");
        SHORT.put("E015", "Adult pathway; assess with source-recommended methods and assay-specific reference ranges.");
        SHORT.put("E016", "One possible PCOS feature; it is not sufficient by itself.");
        SHORT.put("E017", "PCOM is one criterion only; PCOM alone must not establish PCOS.");
        SHORT.put("E026", "Result must exceed the applicable upper limit and be interpreted with the source's sampling "
                + "qualification; it does not identify a cause.");
        SHORT.put("E052", endometriosis);
        SHORT.put("E053", endometriosis);
        SHORT.put("E055", "Raises consideration of diminished ovarian reserve only when the AMH result is recorded as "
                + "low for the reported context; no numeric cut-off is applied. It does not predict natural "
                + "conception, does not establish POI and does not by itself explain infertility.");
        SHORT.put("E056", tubal);
        SHORT.put("E057", tubal + " The location and treatment of the ectopic pregnancy are not inferred.");
    }

    @Autowired
    private SourcePassageSelection started;
    @Autowired
    private CauseCoverage coverage;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private ObjectMapper mapper;
    @TempDir
    private Path folder;

    @Test
    void theTwelveRelationshipsHaveTheApprovedText() {
        Map<String, String> actual = new LinkedHashMap<>();
        coverage.supportingRelationships().forEach(edge ->
                actual.put(edge.id(), ShortDescription.of(edge).orElseThrow()));
        assertEquals(SHORT, actual);
        // The complete description is still in the graph.
        coverage.supportingRelationships().forEach(edge ->
                assertTrue(edge.description().contains("Reasoning contribution:")));
    }

    @Test
    void theTwelveRelationshipsHaveTheApprovedEvidence() {
        Map<String, List<Integer>> approved = new LinkedHashMap<>();
        SHORT.keySet().forEach(edgeId -> approved.put(edgeId, List.of(0)));
        approved.put("E013", List.of(0, 1));
        approved.put("E057", List.of(1));
        for (GraphEdge edge : graph.edges()) {
            assertEquals(approved.getOrDefault(edge.id(), List.of()), started.evidenceIndexes(edge.id()), edge.id());
        }
        assertEquals(List.of("SRC-010", "SRC-003"), edge("E013").evidence().stream()
                .map(EvidenceReference::sourceId).toList());
        assertTrue(edge("E013").evidence().get(0).locator().startsWith("PDF p. 10,"));
        assertTrue(edge("E013").evidence().get(1).locator().startsWith("PDF p. 4,"));
        assertEquals("SRC-006", edge("E057").evidence().get(1).sourceId());
        assertTrue(edge("E057").evidence().get(1).locator().startsWith("PDF p. 46,"));
    }

    @Test
    void theResourceHoldsReferencesAndNoText() throws IOException {
        String resource = read(RESOURCE);
        for (GraphEdge edge : graph.edges()) {
            assertFalse(resource.contains(edge.description()));
            edge.evidence().forEach(evidence -> assertFalse(resource.contains(evidence.passageSummary())));
        }
        assertRejected("schema", resource(entries -> ((ObjectNode) entries.get(0).get("evidence").get(0))
                .put("passageSummary", "copied")));
    }

    @Test
    void entriesMustBeExactlyTheSupportingRelationships() throws IOException {
        for (int index = 0; index < SHORT.size(); index++) {
            int removed = index;
            assertRejected(List.copyOf(SHORT.keySet()).get(index) + " has no entry",
                    resource(entries -> entries.remove(removed)));
        }
        for (String other : List.of("E035", "E001", "E024", "E999")) {
            assertRejected(other + " is not a supporting relationship", resource(entries ->
                    entries.add(((ObjectNode) entries.get(0).deepCopy()).put("edgeId", other))));
        }
        assertRejected("E011 has more than one entry", resource(entries -> entries.add(entries.get(0).deepCopy())));
        assertRejected("schema", resource(entries -> ((ObjectNode) entries.get(0)).putArray("evidence")));
    }

    @Test
    void eachReferenceMustMatchExactlyOneCompleteRecord() throws IOException {
        assertRejected("E011 has an entry that matches 0 evidence records", resource(entries ->
                ((ObjectNode) entries.get(0).get("evidence").get(0)).put("locator", "PDF p. 11")));
        assertRejected("E011 has an entry that matches 0 evidence records", resource(entries ->
                ((ObjectNode) entries.get(0).get("evidence").get(0)).put("sourceId", "SRC-003")));

        var first = edge("E011").evidence().getFirst();
        var sameReference = new EvidenceReference(first.sourceId(), "Another document", first.year(),
                first.sourceVersion(), first.locator(), "Another passage", first.status(), null, null, null);
        assertRejected("E011 has an entry that matches 2 evidence records", read(RESOURCE), changed("E011",
                edge -> withEvidence(edge, List.of(first, sameReference))));
        String incomplete = "E011 has a selected record with an empty passage or citation";
        for (String blank : new String[] {null, "", " "}) {
            assertRejected(incomplete, read(RESOURCE), changed("E011", edge -> withEvidence(edge,
                    List.of(evidence(first, first.document(), blank)))));
            assertRejected(incomplete, read(RESOURCE), changed("E011", edge -> withEvidence(edge,
                    List.of(evidence(first, blank, first.passageSummary())))));
        }
    }

    @Test
    void aMalformedDescriptionOfTheTwelveIsRejected() throws IOException {
        String marker = "Reasoning contribution:";
        for (String malformed : List.of("", " ", marker + " Notes.", " " + marker + " Notes.", ". " + marker,
                "No full stop " + marker + " Notes.", "One. " + marker + " Two. " + marker + " Three.")) {
            assertEquals(Optional.empty(), ShortDescription.of(withDescription(edge("E011"), malformed)));
            assertRejected("E011 has a malformed description", read(RESOURCE),
                    changed("E011", edge -> withDescription(edge, malformed)));
        }
        // Without the marker the complete description is used, unchanged.
        String complete = " A complete description. ";
        assertEquals(Optional.of(complete), ShortDescription.of(withDescription(edge("E011"), complete)));
        assertNotNull(load(read(RESOURCE), changed("E011", edge -> withDescription(edge, complete))));
    }

    @Test
    void otherRelationshipsNeverHaveAPartialText() {
        assertEquals(Optional.empty(), ShortDescription.of(edge("E024")));
        assertEquals(Optional.empty(), ShortDescription.of(withDescription(edge("E035"), "No full stop "
                + "Reasoning contribution: Notes.")));
        assertEquals(13, graph.edges().stream().filter(CauseCoverage::isSupportType)
                .filter(edge -> !SHORT.containsKey(edge.id())).count());
    }

    @Test
    void theApplicationDoesNotStartWithAMalformedDescription() throws IOException {
        // E011 is one of the 12 and E035 is not.
        String broken = "One. Reasoning contribution: Two. Reasoning contribution: Three.";
        RuntimeException failure = assertThrows(RuntimeException.class, () -> start("E011", broken));
        StringBuilder messages = new StringBuilder();
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) messages.append(cause.getMessage());
        assertTrue(messages.toString().contains("E011 has a malformed description"), messages.toString());
        start("E035", broken);
    }

    private void start(String edgeId, String description) throws IOException {
        ObjectNode changed = (ObjectNode) mapper.readTree(Files.readString(
                Path.of("..", "fertility-knowledge-graph", "fertility-knowledge-graph.json")));
        for (var edge : changed.get("edges")) {
            if (edge.get("id").asString().equals(edgeId)) ((ObjectNode) edge).put("description", description);
        }
        Path file = folder.resolve(edgeId + ".json");
        Files.writeString(file, mapper.writeValueAsString(changed));
        new SpringApplicationBuilder(InfertilityDebuggerBackendApplication.class).web(WebApplicationType.NONE)
                .run("--app.graph.path=" + file).close();
    }

    private static String read(String resource) throws IOException {
        return new ClassPathResource(resource).getContentAsString(StandardCharsets.UTF_8);
    }

    private String resource(Consumer<ArrayNode> change) throws IOException {
        ObjectNode document = (ObjectNode) mapper.readTree(read(RESOURCE));
        change.accept((ArrayNode) document.get("relationships"));
        return mapper.writeValueAsString(document);
    }

    private SourcePassageSelection load(String resource, List<GraphEdge> relationships) throws IOException {
        return SourcePassageSelection.load(mapper, resource, read(SCHEMA), relationships);
    }

    private void assertRejected(String reason, String resource) {
        assertRejected(reason, resource, coverage.supportingRelationships());
    }

    private void assertRejected(String reason, String resource, List<GraphEdge> relationships) {
        var failure = assertThrows(IllegalStateException.class, () -> load(resource, relationships));
        assertTrue(failure.getMessage().contains(reason), failure.getMessage());
    }

    private GraphEdge edge(String edgeId) {
        return graph.edges().stream().filter(edge -> edge.id().equals(edgeId)).findFirst().orElseThrow();
    }

    private List<GraphEdge> changed(String edgeId, UnaryOperator<GraphEdge> change) {
        List<GraphEdge> relationships = new ArrayList<>(coverage.supportingRelationships());
        relationships.replaceAll(edge -> edge.id().equals(edgeId) ? change.apply(edge) : edge);
        return relationships;
    }

    private static GraphEdge withDescription(GraphEdge edge, String description) {
        return new GraphEdge(edge.id(), edge.source(), edge.target(), edge.type(), description, edge.conditions(),
                edge.conditionOutcomePolicy(), edge.targetDerivation(), edge.evidence());
    }

    private static GraphEdge withEvidence(GraphEdge edge, List<EvidenceReference> evidence) {
        return new GraphEdge(edge.id(), edge.source(), edge.target(), edge.type(), edge.description(),
                edge.conditions(), edge.conditionOutcomePolicy(), edge.targetDerivation(), evidence);
    }

    private static EvidenceReference evidence(EvidenceReference original, String document, String passage) {
        return new EvidenceReference(original.sourceId(), document, original.year(), original.sourceVersion(),
                original.locator(), passage, original.status(), original.doi(), original.pmid(), original.url());
    }
}
