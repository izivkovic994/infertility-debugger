package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static com.infertilitydebugger.backend.api.ResponseAssertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import com.infertilitydebugger.backend.application.AssessmentExplanation;
import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.application.CandidateCardBuilder;
import com.infertilitydebugger.backend.application.CauseCoverage;
import com.infertilitydebugger.backend.application.ExplanationBuilder;
import com.infertilitydebugger.backend.application.FurtherInformationBuilder;
import com.infertilitydebugger.backend.application.SyntheticAssessments;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.CandidateAggregator;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;
import com.infertilitydebugger.backend.reasoning.LogicalGroupEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEvaluator;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.traversal.CycleBoundary;
import com.infertilitydebugger.backend.traversal.GraphTraversalEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@SpringBootTest
class AssessmentResponseTests {

    private static final Path CONTRACT = Path.of("..", "app-specification", "specifications", "03-backend",
            "rest-api-contract.md");

    @Autowired
    private AssessmentService service;
    @Autowired
    private ExplanationBuilder builder;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private GraphTraversalEngine engine;
    @Autowired
    private LogicalGroupEvaluator groupEvaluator;
    @Autowired
    private RelationshipEvaluator relationships;
    @Autowired
    private ConditionEvaluator conditions;
    @Autowired
    private CandidateAggregator aggregator;
    @Autowired
    private RelationshipEligibilityPolicy policy;
    @Autowired
    private CauseCoverage causes;
    @Autowired
    private CandidateCardBuilder cards;
    @Autowired
    private FurtherInformationBuilder furtherInformation;

    @Test
    void contractExampleProducesTheDocumentedResponse() throws IOException {
        // The example shows graph 2.2.0 until TASK-063 replaces it (REST API contract Section 16). With graph 3.0.0
        // it differs only in the causes that can be evaluated and through the TSH record. Without that record the
        // rest of the example is compared as before.
        String contract = Files.readString(CONTRACT);
        ObjectNode request = (ObjectNode) ApiJson.MAPPER.readTree(example(contract, "### 11.1"));
        ObjectNode documented = (ObjectNode) ApiJson.MAPPER.readTree(example(contract, "### 11.2"));
        ObjectNode withoutTsh = request.deepCopy();
        remove(withoutTsh.at("/partnerOne/inputs"), "/id");
        remove(documented.get("inputs"), "/input/id");
        remove(documented.get("validationIssues"), "/inputId");
        JsonNode shown = documented.remove("causeCoverage");
        ObjectNode comparable = (ObjectNode) assess(withoutTsh.toString());
        assertEquals(List.of("UTERINE_FACTOR_INFERTILITY", "THYROID_DYSFUNCTION"),
                List.of(added(shown, comparable, 0, 1), added(shown, comparable, 0, 0)));
        assertEquals("MALE_FACTOR_INFERTILITY", added(shown, comparable, 1, 0));
        comparable.remove("causeCoverage");
        // An outstanding investigation now gives its reason (contract 7.5). TASK-063 replaces the example.
        ((ObjectNode) documented.at("/investigations/0/targets/0")).putArray("reasons").add("NOT_PERFORMED");
        assertContains(documented, comparable, "");

        // The TSH record now reaches E064. Without a classification nothing is concluded from the number.
        JsonNode response = assess(request.toString());
        assertConsistent(response);
        assertEquals("[\"E064\"]", response.at("/inputs/1/reachedEdgeIds").toString());
        assertEquals("INDETERMINATE", reached(response, "E064").get("outcome").asString());
        assertEquals(List.of("p1-dysmenorrhea", "p1-tsh", "p1-ultrasound", "p2-semen-analysis", "c-duration"),
                response.get("inputs").valueStream().map(use -> use.at("/input/id").asString()).toList());
        assertEquals("2.10", response.at("/inputs/1/input/valueAsRecorded").asString());
        assertEquals("[]", response.get("logicalGroups").toString());
    }

    private static void remove(JsonNode records, String idPath) {
        var items = (tools.jackson.databind.node.ArrayNode) records;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (items.get(i).at(idPath).asString().equals("p1-tsh")) items.remove(i);
        }
    }

    /** A cause of this partner that the example does not list yet. */
    private static String added(JsonNode shown, JsonNode response, int partner, int index) {
        List<String> before = texts(shown.at("/supportable/" + partner + "/causes"), "id");
        List<String> now = texts(response.at("/causeCoverage/supportable/" + partner + "/causes"), "id");
        assertTrue(now.containsAll(before));
        List<String> added = now.stream().filter(id -> !before.contains(id)).toList();
        assertEquals(partner == 0 ? 2 : 1, added.size());
        return added.get(index);
    }

    @Test
    void derivedConceptsAndUpstreamTracesAreReturned() {
        JsonNode response = assess(caseOf(menstrual("m1", "OLIGOMENORRHEA", ONE)));

        assertConsistent(response);
        JsonNode e001 = reached(response, "E001");
        JsonNode e016 = reached(response, "E016");
        assertEquals("OVULATORY_DYSFUNCTION", e001.get("derivedConceptId").asString());
        assertEquals(e001.get("traceId"), e016.get("upstreamTraceId"));
        assertEquals("AUTHORIZED_DERIVED_INTERMEDIATE", e016.get("availability").asString());
        assertEquals("[\"E001\"]", e016.get("edgePath").toString());
        assertTrue(e001.get("upstreamTraceId").isNull());
    }

    @Test
    void actualOutcomesStayDistinguishable() {
        JsonNode response = assess(caseOf(dysmenorrhea("a", "POSITIVE", ONE), dysmenorrhea("b", "UNKNOWN", TWO),
                menstrual("m", "REGULAR", ONE), lab("t", "2.1")));

        assertConsistent(response);
        assertEquals(List.of("EVALUATED SATISFIED", "EVALUATED NOT_EVALUABLE"),
                response.at("/relationships/reached").valueStream()
                        .filter(trace -> trace.get("edgeId").asString().equals("E052"))
                        .map(trace -> trace.get("processingStatus").asString() + " "
                                + trace.get("outcome").asString()).toList());
        assertTrue(response.at("/relationships/reached").valueStream()
                .anyMatch(trace -> trace.get("processingStatus").asString().equals("RELEVANT_BUT_UNRESOLVED")
                        && trace.get("outcome").asString().equals("UNSUPPORTED")));
        assertTrue(response.at("/relationships/reached").valueStream()
                .anyMatch(trace -> trace.get("outcome").asString().equals("INDETERMINATE")));
        assertTrue(response.at("/relationships/notReached/2/edgeIds").valueStream()
                .anyMatch(edge -> edge.asString().equals("E052")));
    }

    @Test
    void logicalGroupKeepsItsUnreachedMemberWithoutATrace() {
        AssessmentExplanation explanation = SyntheticAssessments.logicalGroup(graph, service, builder);
        JsonNode response = map(explanation);

        assertConsistent(response);
        // The group itself, and the counted group it belongs to.
        assertEquals(2, explanation.groupTraces().size());
        assertEquals(List.of("LG001", "LG006"), texts(response.get("logicalGroups"), "groupId"));
        assertEquals("SATISFIED", response.at("/logicalGroups/1/members/0/outcome").asString());
        assertEquals(explanation.groupTraces().getFirst().group().result().outcome().name(),
                response.at("/logicalGroups/0/outcome").asString());
        assertEquals(List.of("E014"), texts(response.at("/relationships/reached"), "edgeId"));
        assertTrue(response.at("/relationships/notReached/0/edgeIds").valueStream()
                .anyMatch(edge -> edge.asString().equals("E015")));
        JsonNode group = response.at("/logicalGroups/0");
        assertEquals("LG001", group.get("groupId").asString());
        assertEquals("PARTNER_ONE", group.get("subject").asString());
        assertEquals("PCOS", group.at("/target/id").asString());
        assertEquals("T1", group.at("/members/0/traceId").asString());
        assertEquals("E015", group.at("/members/1/memberId").asString());
        assertTrue(group.at("/members/1/traceId").isNull());
        assertFalse(group.get("evidence").isEmpty());
        JsonNode pcos = response.get("candidates").valueStream()
                .filter(candidate -> candidate.at("/node/id").asString().equals("PCOS")).findFirst().orElseThrow();
        assertEquals("[\"G1\",\"G2\"]", pcos.at("/reasoning/0/logicalGroupTraceIds").toString());
        assertTrue(texts(response.get("graphEdges"), "id").contains("E015"));
    }

    @Test
    void equalResultsOfDifferentPathsKeepSeparateTraces() {
        JsonNode response = map(SyntheticAssessments.equalResults(graph, service, builder));

        assertConsistent(response);
        assertEquals("[\"T1\",\"T2\"]", response.at("/candidates/0/reasoning/0/traceIds").toString());
        assertEquals(List.of("[\"E006\",\"E007\"]", "[\"E071\",\"E007\"]"),
                response.at("/relationships/reached").valueStream()
                        .map(trace -> trace.get("edgePath").toString()).toList());
        assertEquals(1, response.at("/candidates/0/support").size());
    }

    @Test
    void cycleBoundariesAreReturnedWithTheirEdges() {
        AssessmentExplanation plain = service.assess(ClinicalCaseMapper.toCase(
                new AssessmentRequestReader().read(bytes(caseOf(dysmenorrhea("a", "POSITIVE", ONE))))));
        JsonNode response = map(new AssessmentExplanation(plain.caseId(), plain.evaluationContext(), plain.inputs(),
                plain.validationIssues(), plain.candidates(), plain.causeCoverage(), plain.investigations(),
                plain.recordConflicts(), plain.coverage(), plain.edgeTraces(), plain.groupTraces(),
                List.of(new CycleBoundary("E002", "PCOS", List.of("PCOS", "X"), List.of("E001"))),
                plain.furtherInformation(), plain.limitations()));

        assertConsistent(response);
        assertEquals("[{\"edgeId\":\"E002\",\"repeatedNodeId\":\"PCOS\",\"nodePath\":[\"PCOS\",\"X\"],"
                + "\"edgePath\":[\"E001\"]}]", response.get("cycleBoundaries").toString());
    }

    @Test
    void equallySmallCoverageAlternativesAreAllTied() {
        JsonNode response = map(SyntheticAssessments.tiedCoverage(graph, mapping, engine, relationships, groupEvaluator,
                aggregator, policy, conditions, builder));

        assertConsistent(response);
        assertEquals(List.of("[\"PELVIC_ULTRASOUND\"]", "[\"TUBAL_PATENCY_ASSESSMENT\"]"),
                response.at("/coverage/alternatives").valueStream()
                        .map(alternative -> alternative.get("investigationIds").toString()).toList());
        assertTrue(response.at("/coverage/alternatives").valueStream()
                .allMatch(alternative -> alternative.get("tied").asBoolean()));
    }

    @Test
    void unregisteredEvidenceIsReportedWithoutChangingTheAssessment(@TempDir Path directory) throws IOException {
        Path empty = Files.writeString(directory.resolve("sources.json"), "{\"sources\":[]}");
        JsonNode registered = map(SyntheticAssessments.equalResults(graph, service, builder));
        JsonNode unregistered = map(SyntheticAssessments.equalResults(graph, service,
                new ExplanationBuilder(graph, mapping, SourceRegistry.load(ApiJson.MAPPER, empty),
                        causes, cards, furtherInformation)));

        assertTrue(unregistered.at("/graphEdges/0/evidence/0/registry").isNull());
        assertEquals("SOURCE_NOT_REGISTERED",
                unregistered.at("/graphEdges/0/evidence/0/limitations/0/code").asString());
        assertEquals(texts(registered.at("/relationships/reached"), "outcome"),
                texts(unregistered.at("/relationships/reached"), "outcome"));
        assertEquals(texts(registered.get("candidates"), "category"),
                texts(unregistered.get("candidates"), "category"));
    }

    @Test
    void localSourceLocationsAreNotReturned() {
        String response = assess(caseOf(dysmenorrhea("a", "POSITIVE", ONE))).toString();

        assertTrue(response.contains("\"locationRecorded\":true"));
        assertFalse(response.contains("localLocations"));
        assertFalse(response.contains(".pdf"));
    }

    @Test
    void repeatedAssessmentsAreWrittenIdentically() {
        String body = caseOf(dysmenorrhea("z", "POSITIVE", ONE), dysmenorrhea("a", "NEGATIVE", ONE),
                dysmenorrhea("k", "UNKNOWN", ONE), menstrual("m", "OLIGOMENORRHEA", ONE),
                notPerformed("u", "investigation.pelvic_ultrasound", ONE));
        String first = assess(body).toString();
        for (int run = 0; run < 5; run++) {
            assertEquals(first, assess(body).toString());
        }
        assertTrue(first.contains("[\"z\",\"a\",\"k\"]"));
        assertTrue(first.contains("[\"INDETERMINATE_RELATIONSHIP\",\"GROUP_2_CANDIDATE\"]"), first);
    }

    private JsonNode assess(String body) {
        AssessmentRequest request = new AssessmentRequestReader().read(bytes(body));
        new AssessmentRequestValidator(service).validate(request);
        return map(service.assess(ClinicalCaseMapper.toCase(request)), request.evaluationContext());
    }

    private JsonNode map(AssessmentExplanation explanation) {
        return map(explanation, null);
    }

    private JsonNode map(AssessmentExplanation explanation, AssessmentRequest.EvaluationContextDto context) {
        return ApiJson.MAPPER.readTree(ApiJson.MAPPER.writeValueAsBytes(
                new AssessmentResponseMapper(graph).toResponse(explanation, context)));
    }

    private static JsonNode reached(JsonNode response, String edgeId) {
        return response.at("/relationships/reached").valueStream()
                .filter(trace -> trace.get("edgeId").asString().equals(edgeId)).findFirst().orElseThrow();
    }

    private static String example(String contract, String heading) {
        int start = contract.indexOf("```json", contract.indexOf(heading)) + "```json".length();
        return contract.substring(start, contract.indexOf("```", start));
    }
}
