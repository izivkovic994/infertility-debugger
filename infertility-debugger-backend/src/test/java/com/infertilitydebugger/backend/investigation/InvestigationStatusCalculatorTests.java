package com.infertilitydebugger.backend.investigation;

import static com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.ConflictKind.APPLICABILITY;
import static com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.ConflictKind.PERFORMANCE;
import static com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.ConflictKind.PERFORMED_AND_NOT_APPLICABLE;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InputProvenance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleMatrixTests;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleValidator;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution;
import com.infertilitydebugger.backend.casemodel.SubjectAttribution.Subject;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.ConflictKind;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.QuestionStatus;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.RecordConflict;
import com.infertilitydebugger.backend.investigation.InvestigationStatusCalculator.Status;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.ResultAssociation;
import com.infertilitydebugger.backend.mapping.MappingRegistry;
import com.infertilitydebugger.backend.reasoning.ConditionEvaluator;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.StringNode;

/** Uses the real catalog, input mapping and graph. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class InvestigationStatusCalculatorTests {
    private static final String GONADOTROPINS = "investigation.gonadotropin_measurement";
    private static final String RESERVE = "investigation.ovarian_reserve_assessment";
    private static final String ULTRASOUND = "investigation.pelvic_ultrasound";
    private static final String TUBAL = "investigation.tubal_patency_assessment";
    private static final SubjectAttribution ONE = SubjectAttribution.partnerOne();
    private static final SubjectAttribution TWO = SubjectAttribution.partnerTwo();

    /**
     * Written by hand from Next-Step Prioritization 3.1, REST API contract 7.5 and Clinical Input Model 13.2, not
     * from the code. Columns: applicability | performance | does the record hold nothing that shows performance? |
     * number of valid records | status without a related result | with a part of the related results | with a
     * complete related result | while the catalog withholds the test. "nothing" matters only without a performance
     * answer; the test recognizes it by what it may contain, where the rule lists what counts as evidence. The
     * numbers were counted from the approved table in REST API contract 5.7.3.
     *
     * <p>PNR, ANR and so on are the reasons, spelled out in {@link #REASONS}.
     */
    private static final String APPROVED = """
            omitted              | omitted       | nothing   | 9  | OUTSTANDING PNR ANR | OUTSTANDING PNR ANR PART | RESULT_RECORDED PNR ANR FULL | WITHHELD
            omitted              | omitted       | something | 25 | PERFORMED           | PERFORMED                | PERFORMED                    | PERFORMED
            omitted              | PERFORMED     | -         | 40 | PERFORMED           | PERFORMED                | PERFORMED                    | PERFORMED
            omitted              | NOT_PERFORMED | -         | 4  | OUTSTANDING NP ANR  | OUTSTANDING NP ANR PART  | RESULT_RECORDED NP ANR FULL  | WITHHELD
            omitted              | UNKNOWN       | -         | 11 | OUTSTANDING PU ANR  | OUTSTANDING PU ANR PART  | RESULT_RECORDED PU ANR FULL  | WITHHELD
            APPLICABLE           | omitted       | nothing   | 9  | OUTSTANDING PNR     | OUTSTANDING PNR PART     | RESULT_RECORDED PNR FULL     | WITHHELD
            APPLICABLE           | omitted       | something | 25 | PERFORMED           | PERFORMED                | PERFORMED                    | PERFORMED
            APPLICABLE           | PERFORMED     | -         | 40 | PERFORMED           | PERFORMED                | PERFORMED                    | PERFORMED
            APPLICABLE           | NOT_PERFORMED | -         | 4  | OUTSTANDING NP      | OUTSTANDING NP PART      | RESULT_RECORDED NP FULL      | WITHHELD
            APPLICABLE           | UNKNOWN       | -         | 11 | OUTSTANDING PU      | OUTSTANDING PU PART      | RESULT_RECORDED PU FULL      | WITHHELD
            UNKNOWN              | omitted       | nothing   | 9  | OUTSTANDING PNR AU  | OUTSTANDING PNR AU PART  | RESULT_RECORDED PNR AU FULL  | WITHHELD
            UNKNOWN              | omitted       | something | 25 | PERFORMED           | PERFORMED                | PERFORMED                    | PERFORMED
            UNKNOWN              | PERFORMED     | -         | 40 | PERFORMED           | PERFORMED                | PERFORMED                    | PERFORMED
            UNKNOWN              | NOT_PERFORMED | -         | 4  | OUTSTANDING NP AU   | OUTSTANDING NP AU PART   | RESULT_RECORDED NP AU FULL   | WITHHELD
            UNKNOWN              | UNKNOWN       | -         | 11 | OUTSTANDING PU AU   | OUTSTANDING PU AU PART   | RESULT_RECORDED PU AU FULL   | WITHHELD
            KNOWN_NOT_APPLICABLE | omitted       | nothing   | 9  | NOT_APPLICABLE      | NOT_APPLICABLE           | NOT_APPLICABLE               | NOT_APPLICABLE
            KNOWN_NOT_APPLICABLE | NOT_PERFORMED | -         | 6  | NOT_APPLICABLE      | NOT_APPLICABLE           | NOT_APPLICABLE               | NOT_APPLICABLE
            KNOWN_NOT_APPLICABLE | UNKNOWN       | -         | 6  | NOT_APPLICABLE      | NOT_APPLICABLE           | NOT_APPLICABLE               | NOT_APPLICABLE
            """;
    private static final Map<String, String> REASONS = Map.of("NP", "NOT_PERFORMED", "PU", "PERFORMANCE_UNKNOWN",
            "PNR", "PERFORMANCE_NOT_RECORDED", "AU", "APPLICABILITY_UNKNOWN", "ANR", "APPLICABILITY_NOT_RECORDED",
            "PART", "PARTIAL_RELATED_RESULT", "FULL", "RELATED_RESULT_RECORDED");

    @Autowired
    private InvestigationTargetMappingCatalog catalog;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private ConditionEvaluator conditions;

    @Test
    void all288ValidRecordsMatchTheApprovedTable() {
        Map<String, String[]> table = approvedTable();
        assertEquals(18, table.size());
        List<ClinicalInput> valid = validRecords(GONADOTROPINS);
        assertEquals(288, valid.size());
        ClinicalInput fsh = classified("fsh", "lab.fsh_result", "LOW", ONE);
        ClinicalInput lh = classified("lh", "lab.lh_result", "NORMAL", ONE);
        Map<String, Integer> counted = new HashMap<>();
        for (ClinicalInput record : valid) {
            counted.merge(rowOf(record), 1, Integer::sum);
            assertEquals(approved(record, 4), text(status("E070", Subject.PARTNER_ONE, record)), record::toString);
            assertEquals(approved(record, 5), text(status("E070", Subject.PARTNER_ONE, record, fsh)),
                    record::toString);
            assertEquals(approved(record, 6), text(status("E070", Subject.PARTNER_ONE, record, fsh, lh)),
                    record::toString);
            // The same record of an investigation that low FSH withholds.
            ClinicalInput androgen = input("i", "investigation.androgen_assessment", record.state(), record.value(),
                    ONE, record.investigationLifecycle());
            assertEquals(approved(record, 4), text(status("E018", Subject.PARTNER_ONE, androgen)));
            QuestionStatus withheld = status("E018", Subject.PARTNER_ONE, androgen, fsh);
            assertEquals(approved(record, 7), text(withheld), record::toString);
            assertEquals(withheld.status() == Status.WITHHELD ? List.of("fsh") : List.of(), withheld.withheldBy());
            // A complete related result comes before the rule that withholds the test.
            assertEquals(approved(record, 6), text(status("E018", Subject.PARTNER_ONE, androgen, fsh,
                    classified("t", "lab.testosterone_result", "NORMAL", ONE))));
            assertEquals(List.of(), calculator().conflicts(List.of(record, fsh, lh)));
        }
        table.forEach((key, row) -> assertEquals(Integer.parseInt(row[3]), counted.get(key), key));
    }

    /** The approved status and reasons of one record without a related result, separated by spaces. */
    public static String approved(ClinicalInput record) {
        return approved(record, 4);
    }

    private static String approved(ClinicalInput record, int column) {
        return Arrays.stream(approvedTable().get(rowOf(record))[column].split(" "))
                .map(word -> REASONS.getOrDefault(word, word)).collect(java.util.stream.Collectors.joining(" "));
    }

    /** Two records of one investigation: the pairs whose status differs from what one of them gives alone. */
    @Test
    void everyPairOfAnswersFollowsThePrecedence() {
        int pairs = 0;
        for (Applicability a1 : answers(Applicability.values())) for (Performance p1 : answers(Performance.values())) {
            for (Applicability a2 : answers(Applicability.values())) for (Performance p2 : answers(Performance.values())) {
                if (a1 == Applicability.KNOWN_NOT_APPLICABLE && p1 == Performance.PERFORMED
                        || a2 == Applicability.KNOWN_NOT_APPLICABLE && p2 == Performance.PERFORMED) continue;
                List<Applicability> applicability = Arrays.asList(a1, a2);
                List<Performance> performance = Arrays.asList(p1, p2);
                boolean performed = performance.contains(Performance.PERFORMED);
                boolean notApplicable = applicability.contains(Applicability.KNOWN_NOT_APPLICABLE);
                String expected = performed && (performance.contains(Performance.NOT_PERFORMED) || notApplicable)
                        || notApplicable && applicability.contains(Applicability.APPLICABLE) ? "RECORD_UNCLEAR"
                        : performed ? "PERFORMED" : notApplicable ? "NOT_APPLICABLE" : "OUTSTANDING";
                assertEquals(expected, status("E039", Subject.PARTNER_ONE, record("1", RESERVE, ONE, a1, p1),
                        record("2", RESERVE, ONE, a2, p2)).status().name(), applicability + " " + performance);
                pairs++;
            }
        }
        assertEquals(15 * 15, pairs);
    }

    private static <T> List<T> answers(T[] values) {
        List<T> answers = new ArrayList<>(Arrays.asList(values));
        answers.add(null);
        return answers;
    }

    private static Map<String, String[]> approvedTable() {
        Map<String, String[]> table = new HashMap<>();
        APPROVED.lines().map(line -> line.split("\\s*\\|\\s*"))
                .forEach(cells -> table.put(cells[0] + "|" + cells[1] + "|" + cells[2], cells));
        return table;
    }

    private static String rowOf(ClinicalInput record) {
        var life = record.investigationLifecycle();
        String content = life.performance() != null ? "-" : showsNothing(record) ? "nothing" : "something";
        return name(life.applicability()) + "|" + name(life.performance()) + "|" + content;
    }

    /** What a record without a performance answer may contain without showing that the test was done. */
    private static boolean showsNothing(ClinicalInput record) {
        var life = record.investigationLifecycle();
        return record.value() == null && life.performedAt() == null
                && !List.of(InformationState.POSITIVE, InformationState.NEGATIVE).contains(record.state())
                && Arrays.asList(null, ResultAvailability.NO_RESULT_RECORD, ResultAvailability.UNKNOWN)
                        .contains(life.resultAvailability());
    }

    @Test
    void withoutARecordNothingIsAssumed() {
        assertEquals("OUTSTANDING NO_RECORD", text(status("E039", Subject.PARTNER_ONE)));
        assertEquals("RESULT_RECORDED NO_RECORD RELATED_RESULT_RECORDED",
                text(status("E039", Subject.PARTNER_ONE, amh(ONE))));
        // A record without a lifecycle answers neither question.
        assertEquals("OUTSTANDING PERFORMANCE_NOT_RECORDED APPLICABILITY_NOT_RECORDED", text(status("E039", Subject.PARTNER_ONE,
                input("r", RESERVE, InformationState.UNKNOWN, null, ONE, null))));
    }

    @Test
    void aResultInTheOwnRecordShowsPerformanceOnlyWhileTheAnswerIsMissing() {
        JsonNode open = StringNode.valueOf("tubes open");
        ClinicalInput unanswered = input("t", TUBAL, InformationState.POSITIVE, open, ONE,
                new InvestigationLifecycle(Applicability.APPLICABLE, null, null, null));
        assertEquals("PERFORMED", text(status("E041", Subject.PARTNER_ONE, unanswered)));
        assertNull(unanswered.investigationLifecycle().performance());
        assertEquals("OUTSTANDING PERFORMANCE_UNKNOWN", text(status("E041", Subject.PARTNER_ONE,
                input("t", TUBAL, InformationState.POSITIVE, open, ONE,
                        new InvestigationLifecycle(Applicability.APPLICABLE, Performance.UNKNOWN, null, null)))));
        // Without a lifecycle the performance question is unanswered too.
        assertEquals("PERFORMED", text(status("E041", Subject.PARTNER_ONE,
                input("t", TUBAL, InformationState.UNKNOWN, open, ONE, null))));
    }

    @Test
    void aPerformedInvestigationWithoutARecordedResultIsPerformed() {
        for (ResultAvailability availability : Arrays.asList(null, ResultAvailability.NO_RESULT_RECORD,
                ResultAvailability.REPORT_UNAVAILABLE, ResultAvailability.UNKNOWN)) {
            assertEquals("PERFORMED", text(status("E041", Subject.PARTNER_ONE,
                    input("t", TUBAL, InformationState.MISSING_NOT_RECORDED, null, ONE,
                            new InvestigationLifecycle(null, Performance.PERFORMED, availability, null)))));
        }
    }

    @Test
    void positiveAndNegativeAlwaysGiveTheSameStatus() {
        int compared = 0;
        for (ClinicalInput record : validRecords(RESERVE)) {
            if (record.state() != InformationState.POSITIVE) continue;
            ClinicalInput negative = input("i", RESERVE, InformationState.NEGATIVE, record.value(), ONE,
                    record.investigationLifecycle());
            assertEquals(status("E039", Subject.PARTNER_ONE, record), status("E039", Subject.PARTNER_ONE, negative));
            compared++;
        }
        assertTrue(compared > 0);
        for (InformationState state : List.of(InformationState.POSITIVE, InformationState.NEGATIVE)) {
            assertEquals("RESULT_RECORDED NO_RECORD RELATED_RESULT_RECORDED", text(status("E039", Subject.PARTNER_ONE,
                    input("a", "lab.amh_result", state, null, ONE, null))));
        }
    }

    /** Written from Clinical Input Model 13.2: the question each result answers, and whether completely. */
    @Test
    void eachRelatedResultAnswersOnlyItsOwnQuestion() {
        Map<String, String> answers = Map.of("lab.prolactin_result", "E025", "imaging.pcom_report", "E019",
                "imaging.uterine_structural_report", "E040", "lab.testosterone_result", "E018",
                "lab.amh_result", "E039", "lab.tsh_result", "E032", "lab.progesterone_result", "E058",
                "lab.fsh_result", "E070", "lab.lh_result", "E070");
        assertEquals(answers.keySet(), catalog.resultAssociations().stream().map(ResultAssociation::inputKey)
                .collect(java.util.stream.Collectors.toSet()));
        answers.forEach((inputKey, edgeId) -> {
            ClinicalInput result = input("r", inputKey, InformationState.UNKNOWN, StringNode.valueOf("as reported"),
                    ONE, null);
            for (Entry link : catalog.entries()) {
                if (!link.discoveryApproved()) continue;
                QuestionStatus status = status(link.edgeId(), Subject.PARTNER_ONE, result);
                boolean part = edgeId.equals("E070");
                assertEquals(!link.edgeId().equals(edgeId) ? "OUTSTANDING NO_RECORD"
                        : part ? "OUTSTANDING NO_RECORD PARTIAL_RELATED_RESULT"
                        : "RESULT_RECORDED NO_RECORD RELATED_RESULT_RECORDED", text(status), inputKey + link.edgeId());
                // The result stays visible with the investigation, also at its other questions.
                boolean own = catalog.entries().stream().anyMatch(entry -> entry.edgeId().equals(edgeId)
                        && entry.investigationId().equals(link.investigationId()));
                assertEquals(own ? List.of("r") : List.of(), calculator().relatedResults(link.investigationId(),
                        Subject.PARTNER_ONE, List.of(result)).stream().map(related -> related.inputId()).toList());
            }
        });
        // A result without an approved association is not related to anything.
        assertEquals("OUTSTANDING NO_RECORD", text(status("E039", Subject.PARTNER_ONE,
                input("f", "assessment.antral_follicle_count", InformationState.UNKNOWN, StringNode.valueOf("9"), ONE,
                        null))));
    }

    @Test
    void aPartOfTheResultNamesWhatIsMissing() {
        ClinicalInput fsh = classified("fsh", "lab.fsh_result", "NORMAL", ONE);
        ClinicalInput lh = classified("lh", "lab.lh_result", "NORMAL", ONE);
        assertEquals(List.of("lab.lh_result"), status("E070", Subject.PARTNER_ONE, fsh).missingInputKeys());
        assertEquals(List.of("lab.fsh_result"), status("E070", Subject.PARTNER_ONE, lh).missingInputKeys());
        assertEquals(List.of(), status("E070", Subject.PARTNER_ONE).missingInputKeys());
        assertEquals(List.of(), status("E070", Subject.PARTNER_ONE, fsh, lh).missingInputKeys());
        // Unknown is not a result, and the other partner's result completes nothing.
        for (ClinicalInput other : List.of(input("lh", "lab.lh_result", InformationState.UNKNOWN, null, ONE, null),
                classified("lh", "lab.lh_result", "NORMAL", TWO))) {
            assertEquals(List.of("lab.lh_result"),
                    status("E070", Subject.PARTNER_ONE, fsh, other).missingInputKeys());
        }
    }

    /** Amendment Section 3.5. */
    @Test
    void onlyAnEstablishedLowResultOfTheSamePartnerWithholdsATest() {
        for (String inputKey : List.of("lab.fsh_result", "lab.estradiol_result")) {
            ClinicalInput low = classified("low", inputKey, "LOW", ONE);
            ClinicalInput unknown = input("u", inputKey, InformationState.UNKNOWN, null, ONE, null);
            for (Entry link : catalog.entries()) {
                if (!link.discoveryApproved()) continue;
                boolean withheld = List.of("E018", "E019").contains(link.edgeId());
                QuestionStatus status = status(link.edgeId(), Subject.PARTNER_ONE, low);
                assertEquals(withheld ? Status.WITHHELD : Status.OUTSTANDING, status.status(), link.edgeId());
                assertEquals(withheld ? List.of("low") : List.of(), status.withheldBy());
                if (withheld) assertEquals(List.of(), status.reasons());
            }
            assertWithheld(true, below(inputKey));
            assertWithheld(true, low, classified("again", inputKey, "LOW", ONE));
            assertWithheld(false, classified("n", inputKey, "NORMAL", ONE));
            assertWithheld(false, classified("n", inputKey, "RAISED", ONE));
            assertWithheld(false, low, classified("n", inputKey, "NORMAL", ONE));
            assertWithheld(false, low, unknown);
            assertWithheld(false, unknown);
            assertWithheld(false, input("t", inputKey, InformationState.POSITIVE, StringNode.valueOf("low"), ONE, null));
            assertWithheld(false, classified("his", inputKey, "LOW", TWO));
        }
        // One low result is enough, whatever the other one says.
        assertWithheld(true, classified("low", "lab.fsh_result", "LOW", ONE),
                classified("e", "lab.estradiol_result", "NORMAL", ONE));
        assertWithheld(false, classified("lh", "lab.lh_result", "LOW", ONE));
    }

    private void assertWithheld(boolean expected, ClinicalInput... inputs) {
        assertEquals(expected ? Status.WITHHELD : Status.OUTSTANDING,
                status("E019", Subject.PARTNER_ONE, inputs).status(), List.of(inputs)::toString);
    }

    /** The rule belongs to its catalog entry, so it works the same for any other link and result. */
    @Test
    void aSyntheticRuleWithholdsAnotherInvestigation() {
        Entry real = link("E041");
        var rule = new InvestigationTargetMappingCatalog.WithheldRule(List.of("lab.tsh_result"), "synthetic",
                "SRC-003", "p. 1");
        Entry entry = new Entry(real.edgeId(), real.investigationId(), real.targetId(), real.sourceReferences(),
                real.catalogueInclusion(), real.discoveryAuthorization(), real.subjectApplicabilityAuthorization(),
                real.resultInterpretationAuthorization(), null, real.relevanceRule(), null, rule, null);
        for (String value : List.of("LOW", "NORMAL", "RAISED")) {
            var inputs = List.of(classified("t", "lab.tsh_result", value, ONE));
            assertEquals(value.equals("LOW") ? Status.WITHHELD : Status.OUTSTANDING,
                    calculator().status(entry, Subject.PARTNER_ONE, inputs).status());
            assertEquals(Status.OUTSTANDING, calculator().status(real, Subject.PARTNER_ONE, inputs).status());
        }
    }

    private static ClinicalInput classified(String id, String concept, String value, SubjectAttribution subject) {
        return input(id, concept, InformationState.POSITIVE, tools.jackson.databind.json.JsonMapper.builder().build()
                .createObjectNode().put("classification", value), subject, null);
    }

    /** Below its entered range and without a classification. The numbers have no medical meaning. */
    private static ClinicalInput below(String concept) {
        var json = tools.jackson.databind.json.JsonMapper.builder().build();
        return new ClinicalInput("b", concept, InformationState.POSITIVE,
                ClinicalInput.decimalValue(new java.math.BigDecimal("1")), ONE,
                new InputProvenance(InputProvenance.Origin.OTHER, null, null, null, null), "synthetic",
                json.createObjectNode().put("low", 2).put("high", 3).put("unit", "synthetic"));
    }

    @Test
    void theAssociationsComeFromTheCatalog() {
        var without = new InvestigationTargetMappingCatalog("test", "1", "graph", "3.0.0", catalog.entries());
        assertEquals("OUTSTANDING NO_RECORD", text(new InvestigationStatusCalculator(without, mapping, graph, conditions)
                .status(link("E039"), Subject.PARTNER_ONE, List.of(amh(ONE)))));
    }

    @Test
    void aRelatedInputWithoutAResultIsNotARelatedResult() {
        for (InformationState state : List.of(InformationState.UNKNOWN, InformationState.MISSING_NOT_RECORDED,
                InformationState.NOT_ASSESSED, InformationState.NOT_APPLICABLE)) {
            assertEquals("OUTSTANDING NO_RECORD", text(status("E039", Subject.PARTNER_ONE,
                    input("a", "lab.amh_result", state, null, ONE, null))));
        }
    }

    @Test
    void notApplicableStandsBesideARelatedResultThatStaysVisible() {
        ClinicalInput notApplicable = record("n", RESERVE, ONE, Applicability.KNOWN_NOT_APPLICABLE, null);
        assertEquals("NOT_APPLICABLE", text(status("E039", Subject.PARTNER_ONE, notApplicable, amh(ONE))));
        assertEquals(1, calculator().relatedResults("OVARIAN_RESERVE_ASSESSMENT", Subject.PARTNER_ONE,
                List.of(notApplicable, amh(ONE))).size());
    }

    @Test
    void contradictionsAreUnclearAndNamedByKind() {
        ClinicalInput performed = record("p", RESERVE, ONE, null, Performance.PERFORMED);
        ClinicalInput notPerformed = record("n", RESERVE, ONE, null, Performance.NOT_PERFORMED);
        ClinicalInput applicable = record("a", RESERVE, ONE, Applicability.APPLICABLE, null);
        ClinicalInput notApplicable = record("x", RESERVE, ONE, Applicability.KNOWN_NOT_APPLICABLE, null);
        ClinicalInput unknown = record("u", RESERVE, ONE, Applicability.UNKNOWN, Performance.UNKNOWN);
        ClinicalInput byResult = input("r", RESERVE, InformationState.NEGATIVE, null, ONE, null);

        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT NOT_PERFORMED APPLICABILITY_NOT_RECORDED", List.of("p", "n"), List.of(PERFORMANCE),
                performed, notPerformed);
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT NOT_PERFORMED APPLICABILITY_NOT_RECORDED", List.of("n", "r"), List.of(PERFORMANCE),
                notPerformed, byResult);
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT PERFORMANCE_NOT_RECORDED", List.of("a", "x"),
                List.of(APPLICABILITY), applicable, notApplicable);
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT", List.of("p", "x"),
                List.of(PERFORMED_AND_NOT_APPLICABLE), performed, notApplicable);
        // Every kind and reason together; the unknown record is not part of the contradiction.
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT PERFORMANCE_UNKNOWN NOT_PERFORMED APPLICABILITY_UNKNOWN RELATED_RESULT_RECORDED",
                List.of("p", "n", "a", "x"),
                List.of(PERFORMANCE, APPLICABILITY, PERFORMED_AND_NOT_APPLICABLE),
                performed, unknown, notPerformed, amh(ONE), applicable, notApplicable);
    }

    private void assertConflict(String status, List<String> inputIds, List<ConflictKind> kinds,
            ClinicalInput... inputs) {
        assertEquals(status, text(status("E039", Subject.PARTNER_ONE, inputs)));
        assertEquals(List.of(new RecordConflict("OVARIAN_RESERVE_ASSESSMENT", Subject.PARTNER_ONE, inputIds, kinds)),
                calculator().conflicts(List.of(inputs)));
    }

    @Test
    void unknownIsNotAContradiction() {
        ClinicalInput unknown = record("u", RESERVE, ONE, Applicability.UNKNOWN, Performance.UNKNOWN);
        assertCombined("PERFORMED", unknown, record("p", RESERVE, ONE, null, Performance.PERFORMED));
        assertCombined("NOT_APPLICABLE", unknown, record("x", RESERVE, ONE, Applicability.KNOWN_NOT_APPLICABLE, null));
        assertCombined("OUTSTANDING PERFORMANCE_UNKNOWN NOT_PERFORMED APPLICABILITY_UNKNOWN", unknown,
                record("n", RESERVE, ONE, Applicability.APPLICABLE, Performance.NOT_PERFORMED));
        // An unanswered record beside an answer adds nothing.
        assertCombined("OUTSTANDING PERFORMANCE_UNKNOWN",
                record("u", RESERVE, ONE, null, Performance.UNKNOWN),
                record("a", RESERVE, ONE, Applicability.APPLICABLE, null));
        assertCombined("OUTSTANDING NOT_PERFORMED", record("n", RESERVE, ONE, null, Performance.NOT_PERFORMED),
                record("a", RESERVE, ONE, Applicability.APPLICABLE, null));
        assertCombined("OUTSTANDING NOT_PERFORMED APPLICABILITY_UNKNOWN", record("q", RESERVE, ONE, Applicability.UNKNOWN, null),
                record("n", RESERVE, ONE, Applicability.APPLICABLE, Performance.NOT_PERFORMED));
    }

    private void assertCombined(String expected, ClinicalInput... inputs) {
        assertEquals(expected, text(status("E039", Subject.PARTNER_ONE, inputs)));
        assertEquals(List.of(), calculator().conflicts(List.of(inputs)));
    }

    /** Every pair of valid records, in both orders, with a repeated record and with another date. */
    @Test
    void orderDuplicatesAndDatesChangeNothing() {
        List<ClinicalInput> valid = validRecords(RESERVE);
        for (ClinicalInput first : valid) {
            for (ClinicalInput second : valid) {
                String expected = text(status("E039", Subject.PARTNER_ONE, first, second));
                List<ConflictKind> kinds = kinds(first, second);
                assertEquals(expected, text(status("E039", Subject.PARTNER_ONE, second, first)));
                assertEquals(kinds, kinds(second, first));
                assertEquals(expected, text(status("E039", Subject.PARTNER_ONE, first, second, first)));
                assertEquals(kinds, kinds(first, second, first));
                ClinicalInput later = redated(second);
                assertEquals(expected, text(status("E039", Subject.PARTNER_ONE, first, later)));
                assertEquals(kinds, kinds(first, later));
                assertEquals(!kinds.isEmpty(), expected.contains("RECORDS_CONTRADICT"));
            }
        }
        List<ClinicalInput> several = new ArrayList<>(List.of(
                record("n", RESERVE, ONE, Applicability.APPLICABLE, Performance.NOT_PERFORMED), amh(ONE),
                record("u", RESERVE, ONE, null, Performance.UNKNOWN),
                record("x", RESERVE, ONE, Applicability.KNOWN_NOT_APPLICABLE, null)));
        for (int i = 0; i < several.size(); i++) {
            Collections.rotate(several, 1);
            assertEquals("RECORD_UNCLEAR RECORDS_CONTRADICT PERFORMANCE_UNKNOWN NOT_PERFORMED RELATED_RESULT_RECORDED",
                    text(status("E039", Subject.PARTNER_ONE, several.toArray(ClinicalInput[]::new))));
        }
    }

    private List<ConflictKind> kinds(ClinicalInput... inputs) {
        return calculator().conflicts(List.of(inputs)).stream().flatMap(conflict -> conflict.kinds().stream()).toList();
    }

    private static ClinicalInput redated(ClinicalInput record) {
        var life = record.investigationLifecycle();
        Instant date = Instant.parse("2030-01-01T00:00:00Z");
        return new ClinicalInput(record.id(), record.concept(), record.state(), record.value(), record.attribution(),
                new InputProvenance(InputProvenance.Origin.OTHER, null, null, date, null), null, null, null,
                new InvestigationLifecycle(life.applicability(), life.performance(), life.resultAvailability(),
                        life.performedAt() == null ? null : date));
    }

    @Test
    void onePartnersRecordsAndResultsNeverAffectTheOther() {
        ClinicalInput mine = record("n", RESERVE, ONE, Applicability.APPLICABLE, Performance.NOT_PERFORMED);
        for (ClinicalInput record : validRecords(RESERVE)) {
            for (SubjectAttribution other : List.of(TWO, SubjectAttribution.couple(),
                    SubjectAttribution.unresolved())) {
                ClinicalInput theirs = input("o", RESERVE, record.state(), record.value(), other,
                        record.investigationLifecycle());
                assertEquals("OUTSTANDING NOT_PERFORMED", text(status("E039", Subject.PARTNER_ONE, mine, theirs, amh(other))));
                assertEquals(List.of(), calculator().conflicts(List.of(mine, theirs)));
            }
        }
        assertEquals("RESULT_RECORDED NO_RECORD RELATED_RESULT_RECORDED",
                text(status("E039", Subject.PARTNER_TWO, mine, amh(TWO))));
        for (Subject subject : List.of(Subject.COUPLE, Subject.UNRESOLVED)) {
            assertThrows(IllegalArgumentException.class, () -> status("E039", subject));
        }
    }

    @Test
    void eachQuestionOfASharedInvestigationHasItsOwnStatus() {
        ClinicalInput performed = record("p", ULTRASOUND, ONE, null, Performance.PERFORMED);
        ClinicalInput pcom = input("m", "imaging.pcom_report", InformationState.POSITIVE, null, ONE, null);
        for (String edgeId : List.of("E019", "E043")) {
            QuestionStatus status = status(edgeId, Subject.PARTNER_ONE, performed);
            assertEquals("PERFORMED", text(status));
            assertEquals(edgeId, status.link().edgeId());
            // The report answers only the question it names, and establishes performance for none.
            assertEquals(edgeId.equals("E019") ? "RESULT_RECORDED NOT_PERFORMED RELATED_RESULT_RECORDED"
                    : "OUTSTANDING NOT_PERFORMED", text(status(edgeId, Subject.PARTNER_ONE, pcom,
                    record("n", ULTRASOUND, ONE, Applicability.APPLICABLE, Performance.NOT_PERFORMED))));
        }
        assertEquals(2, List.of("E019", "E043").stream()
                .map(edgeId -> status(edgeId, Subject.PARTNER_ONE, performed).link().targetId()).distinct().count());
    }

    @Test
    void aQuestionWithoutAnApprovedLinkGetsNoStatusHere() {
        for (String edgeId : List.of("E002", "E040")) {
            assertThrows(IllegalArgumentException.class, () -> status(edgeId, Subject.PARTNER_ONE));
        }
    }

    @Test
    void conflictsNeedNoQuestionAndNoApprovedLink() {
        String thyroid = "investigation.thyroid_function_assessment";
        List<ClinicalInput> inputs = List.of(
                record("s1", "investigation.semen_analysis", TWO, null, Performance.PERFORMED),
                record("s2", "investigation.semen_analysis", TWO, null, Performance.NOT_PERFORMED),
                record("t1", thyroid, ONE, Applicability.APPLICABLE, null),
                record("t2", thyroid, ONE, Applicability.KNOWN_NOT_APPLICABLE, null));
        assertEquals(List.of(
                new RecordConflict("THYROID_FUNCTION_ASSESSMENT", Subject.PARTNER_ONE, List.of("t1", "t2"),
                        List.of(APPLICABILITY)),
                new RecordConflict("SEMEN_ANALYSIS", Subject.PARTNER_TWO, List.of("s1", "s2"),
                        List.of(PERFORMANCE))), calculator().conflicts(inputs));
    }

    private InvestigationStatusCalculator calculator() {
        return new InvestigationStatusCalculator(catalog, mapping, graph, conditions);
    }

    private QuestionStatus status(String edgeId, Subject partner, ClinicalInput... inputs) {
        return calculator().status(link(edgeId), partner, List.of(inputs));
    }

    private Entry link(String edgeId) {
        return catalog.entries().stream().filter(entry -> entry.edgeId().equals(edgeId)).findFirst().orElseThrow();
    }

    private static String text(QuestionStatus status) {
        StringBuilder text = new StringBuilder(status.status().name());
        status.reasons().forEach(reason -> text.append(' ').append(reason));
        return text.toString();
    }

    private static List<ClinicalInput> validRecords(String concept) {
        return InvestigationLifecycleMatrixTests.combinations(concept).stream()
                .filter(InvestigationLifecycleMatrixTests.Combination::approved)
                .map(InvestigationLifecycleMatrixTests.Combination::input).toList();
    }

    private static ClinicalInput amh(SubjectAttribution subject) {
        return input("amh", "lab.amh_result", InformationState.UNKNOWN, StringNode.valueOf("0.6"), subject, null);
    }

    private static ClinicalInput record(String id, String concept, SubjectAttribution subject,
            Applicability applicability, Performance performance) {
        ClinicalInput record = input(id, concept, applicability == Applicability.KNOWN_NOT_APPLICABLE
                ? InformationState.NOT_APPLICABLE : InformationState.MISSING_NOT_RECORDED, null, subject,
                new InvestigationLifecycle(applicability, performance, null, null));
        assertEquals(List.of(), new InvestigationLifecycleValidator().validate(record));
        return record;
    }

    private static ClinicalInput input(String id, String concept, InformationState state, JsonNode value,
            SubjectAttribution subject, InvestigationLifecycle lifecycle) {
        return new ClinicalInput(id, concept, state, value, subject,
                new InputProvenance(InputProvenance.Origin.OTHER, null, null, null, null), null, null, null, lifecycle);
    }

    private static String name(Enum<?> value) {
        return value == null ? "omitted" : value.name();
    }
}
