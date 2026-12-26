package com.infertilitydebugger.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ConfigurableApplicationContext;

import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.EdgeMemberReference;
import com.infertilitydebugger.backend.graph.KnowledgeGraph.LogicalGroupMemberReference;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class GraphSnapshotTests {

    private static final Path AUTHORITATIVE_GRAPH = Path.of("..", "fertility-knowledge-graph",
            "fertility-knowledge-graph.json");
    private static final Path AUTHORITATIVE_REGISTRY = Path.of("..", "fertility-knowledge-graph", "data",
            "sources.json");

    @Autowired
    private KnowledgeGraph graph;

    private final JsonMapper mapper = JsonMapper.builder().build();

    @Test
    void integratedLoaderPreservesTheCompleteApprovedSnapshot() throws IOException {
        KnowledgeGraph authoritativeModel = mapper.readValue(
                Files.readString(AUTHORITATIVE_GRAPH), KnowledgeGraph.class);

        assertEquals(authoritativeModel, graph,
                "validated Spring graph bean must preserve every schema-defined graph property");
        assertEquals("3.0.0", graph.metadata().version());
        assertEquals("2.0.0", graph.metadata().schemaVersion());
        assertEquals(54, graph.nodes().size());
        assertEquals(59, graph.edges().size());
        assertEquals(2, graph.logicalGroups().size());
        assertEquals(85, graph.edges().stream().mapToInt(edge -> edge.evidence().size()).sum());
        assertEquals(3, graph.logicalGroups().stream().mapToInt(group -> group.evidence().size()).sum());
    }

    @Test
    void integratedSnapshotHasUniqueIdentifiersAndResolvedDirectedReferences() {
        Set<String> nodeIds = graph.nodes().stream().map(KnowledgeGraph.GraphNode::id)
                .collect(java.util.stream.Collectors.toSet());
        Set<String> edgeIds = graph.edges().stream().map(KnowledgeGraph.GraphEdge::id)
                .collect(java.util.stream.Collectors.toSet());
        Set<String> groupIds = graph.logicalGroups().stream().map(KnowledgeGraph.LogicalGroup::id)
                .collect(java.util.stream.Collectors.toSet());
        assertEquals(graph.nodes().size(), nodeIds.size());
        assertEquals(graph.edges().size(), edgeIds.size());
        assertEquals(graph.logicalGroups().size(), groupIds.size());

        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            assertTrue(nodeIds.contains(edge.source()), edge.id() + " source resolves");
            assertTrue(nodeIds.contains(edge.target()), edge.id() + " target resolves");
        }
        for (KnowledgeGraph.LogicalGroup group : graph.logicalGroups()) {
            assertTrue(nodeIds.contains(group.targetNode()), group.id() + " target resolves");
            for (var member : group.members()) {
                if (member instanceof EdgeMemberReference(String refId)) {
                    assertTrue(edgeIds.contains(refId), group.id() + " edge member resolves");
                } else if (member instanceof KnowledgeGraph.LogicalGroupMemberReference(String refId)) {
                    assertTrue(groupIds.contains(refId), group.id() + " group member resolves");
                }
            }
        }
    }

    @Test
    void integratedSnapshotRetainsE052E053AndLogicalGroupMembership() {
        KnowledgeGraph.GraphEdge e052 = graph.edges().stream().filter(edge -> edge.id().equals("E052"))
                .findFirst().orElseThrow();
        KnowledgeGraph.GraphEdge e053 = graph.edges().stream().filter(edge -> edge.id().equals("E053"))
                .findFirst().orElseThrow();
        assertEquals("dysmenorrhea", e052.conditions().getFirst().field());
        assertEquals(KnowledgeGraph.ConditionOperator.PRESENT, e052.conditions().getFirst().operator());
        assertEquals("deep_dyspareunia", e053.conditions().getFirst().field());
        assertEquals(KnowledgeGraph.ConditionOperator.PRESENT, e053.conditions().getFirst().operator());

        KnowledgeGraph.LogicalGroup group = graph.logicalGroups().getFirst();
        assertEquals("LG001", group.id());
        assertEquals(KnowledgeGraph.GroupOperator.OR, group.operator());
        assertEquals(new EdgeMemberReference("E014"), group.members().get(0));
        assertEquals(new EdgeMemberReference("E015"), group.members().get(1));

        KnowledgeGraph.LogicalGroup counted = graph.logicalGroups().get(1);
        assertEquals("LG006", counted.id());
        assertEquals(KnowledgeGraph.GroupOperator.AT_LEAST, counted.operator());
        assertEquals(2, counted.requiredCount());
        assertEquals("PCOS", counted.targetNode());
        assertEquals(List.of(new LogicalGroupMemberReference("LG001"), new EdgeMemberReference("E016"),
                new EdgeMemberReference("E017")), counted.members());
        assertEquals(22, graph.edges().stream()
                .filter(edge -> edge.conditions() != null && !edge.conditions().isEmpty()).count());
    }

    @Test
    void allEvidenceReferencesResolveAgainstTheElevenEntryRegistryWithoutOpeningSources() throws IOException {
        JsonNode registry = mapper.readTree(Files.readString(AUTHORITATIVE_REGISTRY));
        Set<String> registryIds = new HashSet<>();
        for (JsonNode source : registry.path("sources")) {
            assertTrue(registryIds.add(source.path("source_id").asString()), "registry IDs are unique");
        }
        assertEquals(11, registryIds.size());

        for (KnowledgeGraph.GraphEdge edge : graph.edges()) {
            for (KnowledgeGraph.EvidenceReference evidence : edge.evidence()) {
                assertTrue(registryIds.contains(evidence.sourceId()), edge.id() + " evidence registry reference");
            }
        }
        for (KnowledgeGraph.LogicalGroup group : graph.logicalGroups()) {
            for (KnowledgeGraph.EvidenceReference evidence : group.evidence()) {
                assertTrue(registryIds.contains(evidence.sourceId()), group.id() + " evidence registry reference");
            }
        }
    }

    @Test
    void validatedStartupDoesNotRequireLocalPdfsOrReachableExternalUrls() throws IOException {
        Path temporaryRegistry = Files.createTempFile("unavailable-graph-sources-", ".json");
        ObjectNode registry = (ObjectNode) mapper.readTree(Files.readString(AUTHORITATIVE_REGISTRY));
        for (JsonNode sourceNode : registry.withArray("sources")) {
            ObjectNode source = (ObjectNode) sourceNode;
            ObjectNode availability = (ObjectNode) source.get("source_material_availability");
            availability.put("status", "UNAVAILABLE");
            ((ArrayNode) availability.get("local_locations")).removeAll();
            source.put("url", "https://unreachable.invalid/source");
        }
        Files.writeString(temporaryRegistry, mapper.writeValueAsString(registry));

        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(
                InfertilityDebuggerBackendApplication.class)
                .web(WebApplicationType.NONE)
                .run("--app.graph.registry-path=" + temporaryRegistry)) {
            assertEquals(54, context.getBean(KnowledgeGraph.class).nodes().size());
        } finally {
            Files.deleteIfExists(temporaryRegistry);
        }
    }
}
