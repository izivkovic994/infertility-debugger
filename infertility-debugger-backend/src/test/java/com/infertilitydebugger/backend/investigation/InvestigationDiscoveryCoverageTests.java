package com.infertilitydebugger.backend.investigation;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.ClassPathResource;

import com.infertilitydebugger.backend.casemodel.*;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.*;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.GraphLoader;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.graph.SourceRegistry;
import com.infertilitydebugger.backend.mapping.MappingCatalog;
import com.infertilitydebugger.backend.mapping.MappingCatalogLoader;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicy;
import com.infertilitydebugger.backend.reasoning.RelationshipEligibilityPolicyLoader;

import tools.jackson.databind.json.JsonMapper;

class InvestigationDiscoveryCoverageTests {
    private final JsonMapper mapper = JsonMapper.builder().build();
    private KnowledgeGraph graph;
    private InvestigationTargetMappingCatalog catalog;
    private InvestigationDiscoveryCoverageService service;

    @BeforeEach
    void setUp() {
        Path root = Path.of("..").toAbsolutePath().normalize();
        graph = new GraphLoader(mapper).load(root.resolve("fertility-knowledge-graph/fertility-knowledge-graph.json"));
        MappingCatalog v2 = new MappingCatalogLoader(mapper).load(
                new ClassPathResource("mappings/clinical-input-to-graph-v2.json"),
                new ClassPathResource("mappings/clinical-input-to-graph-v2.schema.json"), graph);
        RelationshipEligibilityPolicy eligibility = new RelationshipEligibilityPolicyLoader(mapper).load(
                root.resolve("app-specification/task-011-v1-relationship-eligibility-policy.json"),
                root.resolve("app-specification/task-011-v1-relationship-eligibility-policy.schema.json"), graph);
        catalog = new InvestigationTargetMappingLoader(mapper).load(
                new FileSystemResource(root.resolve("app-specification/investigation-target-mappings-v1.json")),
                new FileSystemResource(root.resolve("app-specification/investigation-target-mappings-v1.schema.json")),
                graph, v2, eligibility, SourceRegistry.load(mapper,
                        root.resolve("fertility-knowledge-graph/data/sources.json")));
        service = new InvestigationDiscoveryCoverageService(catalog, graph);
    }

    @Test void loadsAllMappingsAgainstGraphAndV2IdentityCatalog() {
        assertEquals(14, catalog.entries().size());
        assertTrue(catalog.entries().stream().allMatch(e -> e.resultInterpretationAuthorization()
                == InvestigationTargetMappingCatalog.Authorization.BLOCKED));
        assertTrue(catalog.entries().stream().anyMatch(e -> e.edgeId().equals("E042")
                && e.investigationId().equals("SEMEN_ANALYSIS")
                && e.targetId().equals("MALE_FACTOR_INFERTILITY")));
    }

    @Test void e021AndThyroidEdgesRemainBlocked() {
        for (String id : List.of("E021", "E032", "E033")) {
            var entry = catalog.entries().stream().filter(e -> e.edgeId().equals(id)).findFirst().orElseThrow();
            assertEquals(InvestigationTargetMappingCatalog.Authorization.BLOCKED, entry.discoveryAuthorization());
        }
    }

    @Test void discoversUnperformedApplicableInvestigationButDoesNotInferTarget() {
        ClinicalInput input = input("i1", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED, null);
        var result = service.evaluate(List.of(input),
                List.of(target("OVULATION", Subject.PARTNER_ONE)));
        assertEquals(1, result.records().size());
        assertEquals(InvestigationDiscoveryCoverageService.RecordClass.POTENTIAL_GRAPH_COVERAGE,
                result.records().getFirst().classification());
        assertEquals(List.of("OVULATION_ASSESSMENT"),
                result.minimalAlternatives().getFirst().investigationIds());
    }

    @Test void isolatesPartnersAndDoesNotAssumeCoupleAttribution() {
        var one = input("i1", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED, null);
        var result = service.evaluate(List.of(one),
                List.of(target("OVULATION", Subject.PARTNER_TWO),
                        target("OVULATION", Subject.COUPLE)));
        assertTrue(result.records().isEmpty());
    }

    @Test void unknownApplicabilityAndPerformedAvailableNeedClarification() {
        var unknown = input("i1", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.UNKNOWN, null, null, null), InformationState.UNKNOWN, null);
        var available = input("i2", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.PERFORMED,
                        ResultAvailability.AVAILABLE, Instant.parse("2026-01-01T00:00:00Z")),
                InformationState.POSITIVE, mapper.createObjectNode().put("reported", "original"));
        var result = service.evaluate(List.of(unknown, available),
                List.of(target("OVULATION", Subject.PARTNER_ONE)));
        assertEquals(2, result.records().size());
        assertTrue(result.records().stream().allMatch(r -> r.classification()
                == InvestigationDiscoveryCoverageService.RecordClass.REQUIRES_CLARIFICATION));
        assertTrue(result.minimalAlternatives().isEmpty());
    }

    @Test void unknownApplicabilityIsNeverPotentialCoverageEvenWhenNotPerformed() {
        var unknownApplicability = input("i1", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.UNKNOWN, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED, null);
        var result = service.evaluate(List.of(unknownApplicability),
                List.of(target("OVULATION", Subject.PARTNER_ONE)));
        assertEquals(InvestigationDiscoveryCoverageService.RecordClass.REQUIRES_CLARIFICATION,
                result.records().getFirst().classification());
        assertTrue(result.minimalAlternatives().isEmpty());
    }

    @Test void rejectsInvalidLifecycleCombinations() {
        var invalid = input("i1", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.AVAILABLE, null), InformationState.NOT_ASSESSED, null);
        assertThrows(IllegalArgumentException.class, () -> service.evaluate(List.of(invalid), List.of()));
    }

    @Test void rejectsPerformedWithoutResultRecordMarkedNotPerformed() {
        var invalid = input("i", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED,
                mapper.createObjectNode().put("result", "retained"));
        assertThrows(IllegalArgumentException.class, () -> service.evaluate(List.of(invalid), List.of()));
    }

    @Test void validatesEveryLifecycleCombinationAndOmissionDistinction() {
        var validator = new InvestigationLifecycleValidator();
        var attribution = SubjectAttribution.partnerOne();
        var provenance = new InputProvenance(InputProvenance.Origin.PATIENT_REPORTED, "test", null,
                Instant.parse("2026-01-02T00:00:00Z"), null);
        for (ResultAvailability availability : ResultAvailability.values()) {
            var lifecycle = new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                    availability, null);
            var input = new ClinicalInput("x", "investigation.ovulation_assessment", InformationState.NOT_ASSESSED,
                    null, attribution, provenance, null, null, null, lifecycle);
            if (availability == ResultAvailability.NO_RESULT_RECORD) {
                assertTrue(validator.validate(input).isEmpty());
            } else {
                assertFalse(validator.validate(input).isEmpty(),
                        "NOT_PERFORMED plus " + availability + " is invalid");
            }
        }
        var omitted = new ClinicalInput("x", "investigation.ovulation_assessment", InformationState.NOT_ASSESSED,
                null, attribution, provenance);
        var explicitUnknown = new ClinicalInput("x", "investigation.ovulation_assessment", InformationState.UNKNOWN,
                null, attribution, provenance, null, null, null,
                new InvestigationLifecycle(Applicability.UNKNOWN, Performance.UNKNOWN, ResultAvailability.UNKNOWN, null));
        assertNull(omitted.investigationLifecycle());
        assertEquals(Applicability.UNKNOWN, explicitUnknown.investigationLifecycle().applicability());
        var notApplicable = new ClinicalInput("x", "investigation.ovulation_assessment", InformationState.NOT_APPLICABLE,
                null, attribution, provenance, null, null, null,
                new InvestigationLifecycle(Applicability.KNOWN_NOT_APPLICABLE, null,
                        ResultAvailability.NO_RESULT_RECORD, null));
        assertTrue(validator.validate(notApplicable).isEmpty());
    }

    @Test void availableRequiresRecordAndKnownNotApplicableRejectsResult() {
        var availableWithoutValue = input("x", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.PERFORMED,
                        ResultAvailability.AVAILABLE, null), InformationState.POSITIVE, null);
        assertThrows(IllegalArgumentException.class,
                () -> service.evaluate(List.of(availableWithoutValue), List.of()));
        var inapplicableWithValue = input("y", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.KNOWN_NOT_APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NEGATIVE,
                mapper.createObjectNode().put("raw", "kept"));
        assertThrows(IllegalArgumentException.class, () -> service.evaluate(List.of(inapplicableWithValue), List.of()));
    }

    @Test void performedWithNoResultRecordRemainsClarification() {
        var record = input("i", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, Instant.parse("2026-01-02T00:00:00Z")),
                InformationState.NOT_ASSESSED, null);
        var result = service.evaluate(List.of(record),
                List.of(target("OVULATION", Subject.PARTNER_ONE)));
        assertEquals(InvestigationDiscoveryCoverageService.RecordClass.REQUIRES_CLARIFICATION,
                result.records().getFirst().classification());
        assertEquals(record.id(), result.records().getFirst().inputId());
        assertEquals(record.provenance(), result.records().getFirst().provenance());
    }

    @Test void multipleInvestigationsCanCoverSameTargetAndOneCanCoverSeveralTargets() {
        var ultrasound = input("u", "PELVIC_ULTRASOUND", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED, null);
        var ovulation = input("o", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED, null);
        var targets = List.of(
                target("OVULATION", Subject.PARTNER_ONE),
                target("POLYCYSTIC_OVARIAN_MORPHOLOGY", Subject.PARTNER_ONE));
        var result = service.evaluate(List.of(ultrasound, ovulation), targets);
        assertTrue(result.records().stream().anyMatch(r -> r.mapping().investigationId().equals("PELVIC_ULTRASOUND")
                && r.mapping().targetId().equals("POLYCYSTIC_OVARIAN_MORPHOLOGY")));
        assertTrue(result.records().stream().anyMatch(r -> r.mapping().investigationId().equals("OVULATION_ASSESSMENT")
                && r.mapping().targetId().equals("OVULATION")));
    }

    @Test void allBlockedInterpretationsPreventExistingInterpretedCoverage() {
        var performed = input("i", "OVULATION_ASSESSMENT", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.PERFORMED,
                        ResultAvailability.AVAILABLE, Instant.parse("2026-01-02T00:00:00Z")),
                InformationState.POSITIVE, mapper.createObjectNode().put("raw", "preserved"));
        var result = service.evaluate(List.of(performed),
                List.of(target("OVULATION", Subject.PARTNER_ONE)));
        assertEquals(InvestigationDiscoveryCoverageService.RecordClass.REQUIRES_CLARIFICATION,
                result.records().getFirst().classification());
        assertTrue(result.minimalAlternatives().isEmpty());
    }

    @Test void equalSizeGraphCoverageAlternativesRemainTied() {
        var approved = InvestigationTargetMappingCatalog.Authorization.APPROVED;
        var blocked = InvestigationTargetMappingCatalog.Authorization.BLOCKED;
        var synthetic = new InvestigationTargetMappingCatalog("test", "1", "fertility-knowledge-graph", "2.0.0",
                List.of(
                        new InvestigationTargetMappingCatalog.Entry("X1", "PELVIC_ULTRASOUND", "OVULATION",
                                List.of("SRC-003"), approved, approved, approved, blocked),
                        new InvestigationTargetMappingCatalog.Entry("X2", "SEMEN_ANALYSIS",
                                "POLYCYSTIC_OVARIAN_MORPHOLOGY", List.of("SRC-003"), approved, approved, approved, blocked),
                        new InvestigationTargetMappingCatalog.Entry("X3", "OVULATION_ASSESSMENT", "OVULATION",
                                List.of("SRC-003"), approved, approved, approved, blocked),
                        new InvestigationTargetMappingCatalog.Entry("X4", "TUBAL_PATENCY_ASSESSMENT",
                                "POLYCYSTIC_OVARIAN_MORPHOLOGY", List.of("SRC-003"), approved, approved, approved, blocked)));
        var syntheticService = new InvestigationDiscoveryCoverageService(synthetic, graph);
        List<ClinicalInput> inputs = List.of(
                potential("a", "PELVIC_ULTRASOUND"), potential("b", "SEMEN_ANALYSIS"),
                potential("c", "OVULATION_ASSESSMENT"), potential("d", "TUBAL_PATENCY_ASSESSMENT"));
        var result = syntheticService.evaluate(inputs, List.of(
                target("OVULATION", Subject.PARTNER_ONE),
                target("POLYCYSTIC_OVARIAN_MORPHOLOGY", Subject.PARTNER_ONE)));
        assertEquals(4, result.minimalAlternatives().size());
        assertTrue(result.minimalAlternatives().stream().allMatch(a -> a.investigationIds().size() == 2));
    }

    @Test void unresolvedTargetStatusAndProvenanceAreRetainedThroughCoverage() {
        var target = InvestigationDiscoveryCoverageService.Target.unresolved("OVULATION", Subject.PARTNER_ONE,
                List.of("input-history-1"), List.of("E001"));
        var input = potential("investigation-1", "OVULATION_ASSESSMENT");
        var result = service.evaluate(List.of(input), List.of(target));
        assertEquals(target, result.records().getFirst().target());
        assertEquals(List.of("input-history-1"), result.minimalAlternatives().getFirst()
                .targetTraces().getFirst().upstreamInputIds());
        assertEquals(List.of("E001"), result.minimalAlternatives().getFirst()
                .targetTraces().getFirst().upstreamEdgeIds());
    }

    private ClinicalInput potential(String id, String node) {
        return input(id, node, SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED, null);
    }

    private InvestigationDiscoveryCoverageService.Target target(String id, Subject subject) {
        return InvestigationDiscoveryCoverageService.Target.unresolved(id, subject,
                List.of("upstream-" + id), List.of("upstream-edge-" + id));
    }

    @Test void e042KeepsActualSpecimenProvider() {
        var input = input("s", "SEMEN_ANALYSIS", SubjectAttribution.partnerTwo(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.NOT_PERFORMED,
                        ResultAvailability.NO_RESULT_RECORD, null), InformationState.NOT_ASSESSED, null);
        var result = service.evaluate(List.of(input),
                List.of(target("MALE_FACTOR_INFERTILITY", Subject.PARTNER_TWO)));
        assertEquals(Subject.PARTNER_TWO, result.records().getFirst().subject());
        assertEquals("E042", result.records().getFirst().mapping().edgeId());
    }

    @Test void noAutomaticRepeatForUnavailableReport() {
        var input = input("i", "PELVIC_ULTRASOUND", SubjectAttribution.partnerOne(),
                new InvestigationLifecycle(Applicability.APPLICABLE, Performance.PERFORMED,
                        ResultAvailability.REPORT_UNAVAILABLE, null), InformationState.MISSING_NOT_RECORDED, null);
        var result = service.evaluate(List.of(input),
                List.of(target("ENDOMETRIOSIS", Subject.PARTNER_ONE)));
        assertEquals(InvestigationDiscoveryCoverageService.RecordClass.REQUIRES_CLARIFICATION,
                result.records().getFirst().classification());
        assertTrue(result.minimalAlternatives().isEmpty());
    }

    private ClinicalInput input(String id, String concept, SubjectAttribution attribution,
            InvestigationLifecycle lifecycle, InformationState state, tools.jackson.databind.JsonNode value) {
        return new ClinicalInput(id, concept, state, value, attribution,
                new InputProvenance(InputProvenance.Origin.PATIENT_REPORTED, "test", null,
                        Instant.parse("2026-01-02T00:00:00Z"), null), null, null, null, lifecycle);
    }
}
