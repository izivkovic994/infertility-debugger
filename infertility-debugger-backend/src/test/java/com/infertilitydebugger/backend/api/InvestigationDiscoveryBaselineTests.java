package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Discovery;
import com.infertilitydebugger.backend.investigation.InvestigationDiscoveryService.Question;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;

import tools.jackson.databind.JsonNode;

/** For the approved open questions of every TASK-041 case, discovery gives the complete approved result. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class InvestigationDiscoveryBaselineTests {
    @Autowired
    private InvestigationTargetMappingCatalog catalog;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private RelationshipEligibilityPolicy policy;

    @TestFactory
    Stream<DynamicTest> theApprovedResultIsDiscovered() {
        var cases = RegressionBaseline.APPROVED.get("cases");
        assertEquals(35, cases.size());
        return cases.properties().stream().map(approved -> DynamicTest.dynamicTest(approved.getKey(),
                () -> check(RegressionBaseline.stored(approved.getKey()), approved.getValue())));
    }

    private static List<ClinicalInput> inputs(byte[] request) {
        return ClinicalCaseMapper.toCase(new AssessmentRequestReader().read(request)).allInputs();
    }

    private void check(JsonNode stored, JsonNode approved) {
        JsonNode targets = approved.has("unresolvedTargetsAfter") ? approved.get("unresolvedTargetsAfter")
                : stored.at("/response/coverage/unresolvedTargets");
        List<Question> open = new ArrayList<>();
        List<Question> withoutLink = new ArrayList<>();
        for (JsonNode target : targets) {
            Question question = new Question(target.at("/node/id").asString(),
                    Subject.valueOf(target.get("subject").asString()));
            open.add(question);
            if (!target.get("discoverable").asBoolean()) withoutLink.add(question);
        }
        byte[] request = stored.get("request").toString().getBytes(StandardCharsets.UTF_8);
        List<ClinicalInput> inputs = inputs(request);
        Discovery discovery = new InvestigationDiscoveryService(catalog, policy, graph,
                new InvestigationStatusCalculator(catalog, mapping, graph)).discover(open, inputs);

        // Every record is returned as submitted, and no input is changed.
        assertEquals(inputs(request), inputs);
        discovery.investigations().forEach(investigation -> assertEquals(inputs.stream()
                .filter(input -> input.attribution().subject() == investigation.subject() && input.concept()
                        .equals("investigation." + investigation.investigationId().toLowerCase(Locale.ROOT)))
                .toList(), investigation.records()));
        assertEquals(withoutLink, discovery.notEvaluable());
        List<String> expected = new ArrayList<>();
        for (JsonNode line : approved.get("investigationsAfter")) {
            expected.add(String.join(" ", line.get("investigation").asString(), line.get("subject").asString(),
                    line.get("target").asString(), line.get("edgeId").asString(), line.get("status").asString(),
                    line.get("reasons").toString()));
        }
        List<String> actual = discovery.investigations().stream().flatMap(investigation -> investigation.questions()
                .stream().map(question -> String.join(" ", investigation.investigationId(),
                        investigation.subject().name(), question.link().targetId(), question.link().edgeId(),
                        question.status().name(), ApiJson.MAPPER.valueToTree(question.reasons()).toString()))).toList();
        assertEquals(expected.stream().sorted().toList(), actual.stream().sorted().toList());

        List<String> alternatives = new ArrayList<>();
        for (JsonNode alternative : stored.at("/response/coverage/alternatives")) {
            TreeSet<String> edges = new TreeSet<>();
            alternative.get("coveringEdges").forEach(edge ->
                    edges.add(edge.get("edgeId").asString() + " " + edge.get("subject").asString()));
            alternatives.add(alternative.get("investigationIds") + " " + edges + " " + alternative.get("tied"));
        }
        assertEquals(alternatives, discovery.alternatives().stream().map(alternative ->
                ApiJson.MAPPER.valueToTree(alternative.investigationIds()) + " "
                        + new TreeSet<>(alternative.covering().stream().map(status ->
                                status.link().edgeId() + " " + status.subject()).toList())
                        + " " + alternative.tied()).toList());
    }
}
