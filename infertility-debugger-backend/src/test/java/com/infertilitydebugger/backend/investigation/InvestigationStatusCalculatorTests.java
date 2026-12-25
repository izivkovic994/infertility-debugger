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
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.Entry;
import com.infertilitydebugger.backend.investigation.InvestigationTargetMappingCatalog.ResultAssociation;
import com.infertilitydebugger.backend.mapping.MappingRegistry;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.StringNode;

/** Uses the real catalog, input mapping and graph. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class InvestigationStatusCalculatorTests {
    private static final String RESERVE = "investigation.ovarian_reserve_assessment";
    private static final String ULTRASOUND = "investigation.pelvic_ultrasound";
    private static final String TUBAL = "investigation.tubal_patency_assessment";
    private static final SubjectAttribution ONE = SubjectAttribution.partnerOne();
    private static final SubjectAttribution TWO = SubjectAttribution.partnerTwo();

    /**
     * Written by hand from Next-Step Prioritization 3.1 and Clinical Input Model 13.2, not from the code. Columns:
     * applicability | performance | does the record hold nothing that shows performance? | number of valid records |
     * status | status with a related result. "nothing" matters only without a performance answer; the test
     * recognizes it by what it may contain, where the rule lists what counts as evidence. The numbers were
     * counted from the approved table in REST API contract 5.7.3.
     */
    private static final String APPROVED = """
            omitted              | omitted       | nothing   | 9  | APPLICABILITY_QUESTION                   | RECORD_UNCLEAR RELATED_RESULT_RECORDED
            omitted              | omitted       | something | 25 | PERFORMED                                | PERFORMED
            omitted              | PERFORMED     | -         | 40 | PERFORMED                                | PERFORMED
            omitted              | NOT_PERFORMED | -         | 4  | APPLICABILITY_QUESTION                   | RECORD_UNCLEAR RELATED_RESULT_RECORDED
            omitted              | UNKNOWN       | -         | 11 | RECORD_UNCLEAR PERFORMANCE_UNKNOWN       | RECORD_UNCLEAR RELATED_RESULT_RECORDED PERFORMANCE_UNKNOWN
            APPLICABLE           | omitted       | nothing   | 9  | RECORD_UNCLEAR PERFORMANCE_NOT_RECORDED  | RECORD_UNCLEAR RELATED_RESULT_RECORDED PERFORMANCE_NOT_RECORDED
            APPLICABLE           | omitted       | something | 25 | PERFORMED                                | PERFORMED
            APPLICABLE           | PERFORMED     | -         | 40 | PERFORMED                                | PERFORMED
            APPLICABLE           | NOT_PERFORMED | -         | 4  | OUTSTANDING                              | RECORD_UNCLEAR RELATED_RESULT_RECORDED
            APPLICABLE           | UNKNOWN       | -         | 11 | RECORD_UNCLEAR PERFORMANCE_UNKNOWN       | RECORD_UNCLEAR RELATED_RESULT_RECORDED PERFORMANCE_UNKNOWN
            UNKNOWN              | omitted       | nothing   | 9  | APPLICABILITY_QUESTION                   | RECORD_UNCLEAR RELATED_RESULT_RECORDED
            UNKNOWN              | omitted       | something | 25 | PERFORMED                                | PERFORMED
            UNKNOWN              | PERFORMED     | -         | 40 | PERFORMED                                | PERFORMED
            UNKNOWN              | NOT_PERFORMED | -         | 4  | APPLICABILITY_QUESTION                   | RECORD_UNCLEAR RELATED_RESULT_RECORDED
            UNKNOWN              | UNKNOWN       | -         | 11 | RECORD_UNCLEAR PERFORMANCE_UNKNOWN       | RECORD_UNCLEAR RELATED_RESULT_RECORDED PERFORMANCE_UNKNOWN
            KNOWN_NOT_APPLICABLE | omitted       | nothing   | 9  | NOT_APPLICABLE                           | NOT_APPLICABLE
            KNOWN_NOT_APPLICABLE | NOT_PERFORMED | -         | 6  | NOT_APPLICABLE                           | NOT_APPLICABLE
            KNOWN_NOT_APPLICABLE | UNKNOWN       | -         | 6  | NOT_APPLICABLE                           | NOT_APPLICABLE
            """;

    @Autowired
    private InvestigationTargetMappingCatalog catalog;
    @Autowired
    private MappingRegistry mapping;
    @Autowired
    private KnowledgeGraph graph;

    @Test
    void all288ValidRecordsMatchTheApprovedTableWithAndWithoutARelatedResult() {
        Map<String, String[]> table = approvedTable();
        assertEquals(18, table.size());
        List<ClinicalInput> valid = validRecords(RESERVE);
        assertEquals(288, valid.size());
        Map<String, Integer> counted = new HashMap<>();
        for (ClinicalInput record : valid) {
            String key = rowOf(record);
            String[] row = table.get(key);
            counted.merge(key, 1, Integer::sum);
            assertEquals(row[4], text(status("E039", Subject.PARTNER_ONE, record)), record::toString);
            assertEquals(row[5], text(status("E039", Subject.PARTNER_ONE, record, amh(ONE))), record::toString);
            assertEquals(List.of(), calculator().conflicts(List.of(record, amh(ONE))));
        }
        table.forEach((key, row) -> assertEquals(Integer.parseInt(row[3]), counted.get(key), key));
    }

    /** The approved status and reasons of one record, separated by spaces. */
    public static String approved(ClinicalInput record, boolean withRelatedResult) {
        return approvedTable().get(rowOf(record))[withRelatedResult ? 5 : 4];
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
        assertEquals("APPLICABILITY_QUESTION", text(status("E039", Subject.PARTNER_ONE)));
        assertEquals("RECORD_UNCLEAR RELATED_RESULT_RECORDED",
                text(status("E039", Subject.PARTNER_ONE, amh(ONE))));
        // A record without a lifecycle answers neither question.
        assertEquals("APPLICABILITY_QUESTION", text(status("E039", Subject.PARTNER_ONE,
                input("r", RESERVE, InformationState.UNKNOWN, null, ONE, null))));
    }

    @Test
    void aResultInTheOwnRecordShowsPerformanceOnlyWhileTheAnswerIsMissing() {
        JsonNode open = StringNode.valueOf("tubes open");
        ClinicalInput unanswered = input("t", TUBAL, InformationState.POSITIVE, open, ONE,
                new InvestigationLifecycle(Applicability.APPLICABLE, null, null, null));
        assertEquals("PERFORMED", text(status("E041", Subject.PARTNER_ONE, unanswered)));
        assertNull(unanswered.investigationLifecycle().performance());
        assertEquals("RECORD_UNCLEAR PERFORMANCE_UNKNOWN", text(status("E041", Subject.PARTNER_ONE,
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
            assertEquals("RECORD_UNCLEAR RELATED_RESULT_RECORDED", text(status("E039", Subject.PARTNER_ONE,
                    input("a", "lab.amh_result", state, null, ONE, null))));
        }
    }

    @Test
    void eachApprovedAssociationMakesOnlyItsOwnInvestigationUnclear() {
        assertEquals(5, catalog.resultAssociations().size());
        for (ResultAssociation association : catalog.resultAssociations()) {
            ClinicalInput result = input("r", association.inputKey(), InformationState.UNKNOWN,
                    StringNode.valueOf("as reported"), ONE, null);
            for (Entry link : catalog.entries()) {
                if (!link.discoveryApproved()) continue;
                boolean own = link.investigationId().equals(association.investigationId());
                assertEquals(own ? "RECORD_UNCLEAR RELATED_RESULT_RECORDED" : "APPLICABILITY_QUESTION",
                        text(status(link.edgeId(), Subject.PARTNER_ONE, result)));
                assertEquals(own ? List.of(new InvestigationStatusCalculator.RelatedResult("r", association))
                        : List.of(), calculator().relatedResults(link.investigationId(), Subject.PARTNER_ONE,
                                List.of(result)));
            }
        }
        // A result without an approved association is not related to anything.
        assertEquals("APPLICABILITY_QUESTION", text(status("E039", Subject.PARTNER_ONE,
                input("f", "lab.fsh_result", InformationState.UNKNOWN, StringNode.valueOf("9"), ONE, null))));
    }

    @Test
    void theAssociationsComeFromTheCatalog() {
        var without = new InvestigationTargetMappingCatalog("test", "1", "graph", "2.2.0", catalog.entries());
        assertEquals("APPLICABILITY_QUESTION", text(new InvestigationStatusCalculator(without, mapping, graph)
                .status(link("E039"), Subject.PARTNER_ONE, List.of(amh(ONE)))));
    }

    @Test
    void aRelatedInputWithoutAResultIsNotARelatedResult() {
        for (InformationState state : List.of(InformationState.UNKNOWN, InformationState.MISSING_NOT_RECORDED,
                InformationState.NOT_ASSESSED, InformationState.NOT_APPLICABLE)) {
            assertEquals("APPLICABILITY_QUESTION", text(status("E039", Subject.PARTNER_ONE,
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

        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT", List.of("p", "n"), List.of(PERFORMANCE),
                performed, notPerformed);
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT", List.of("n", "r"), List.of(PERFORMANCE),
                notPerformed, byResult);
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT PERFORMANCE_NOT_RECORDED", List.of("a", "x"),
                List.of(APPLICABILITY), applicable, notApplicable);
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT", List.of("p", "x"),
                List.of(PERFORMED_AND_NOT_APPLICABLE), performed, notApplicable);
        // Every kind and reason together; the unknown record is not part of the contradiction.
        assertConflict("RECORD_UNCLEAR RECORDS_CONTRADICT RELATED_RESULT_RECORDED PERFORMANCE_UNKNOWN",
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
        assertCombined("RECORD_UNCLEAR PERFORMANCE_UNKNOWN", unknown,
                record("n", RESERVE, ONE, Applicability.APPLICABLE, Performance.NOT_PERFORMED));
        // An unanswered record beside an answer adds nothing.
        assertCombined("RECORD_UNCLEAR PERFORMANCE_UNKNOWN",
                record("u", RESERVE, ONE, null, Performance.UNKNOWN),
                record("a", RESERVE, ONE, Applicability.APPLICABLE, null));
        assertCombined("OUTSTANDING", record("n", RESERVE, ONE, null, Performance.NOT_PERFORMED),
                record("a", RESERVE, ONE, Applicability.APPLICABLE, null));
        assertCombined("APPLICABILITY_QUESTION", record("q", RESERVE, ONE, Applicability.UNKNOWN, null),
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
            assertEquals("RECORD_UNCLEAR RECORDS_CONTRADICT RELATED_RESULT_RECORDED PERFORMANCE_UNKNOWN",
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
                assertEquals("OUTSTANDING", text(status("E039", Subject.PARTNER_ONE, mine, theirs, amh(other))));
                assertEquals(List.of(), calculator().conflicts(List.of(mine, theirs)));
            }
        }
        assertEquals("RECORD_UNCLEAR RELATED_RESULT_RECORDED",
                text(status("E039", Subject.PARTNER_TWO, mine, amh(TWO))));
        for (Subject subject : List.of(Subject.COUPLE, Subject.UNRESOLVED)) {
            assertThrows(IllegalArgumentException.class, () -> status("E039", subject));
        }
    }

    @Test
    void eachQuestionOfASharedInvestigationHasItsOwnStatus() {
        ClinicalInput performed = record("p", ULTRASOUND, ONE, null, Performance.PERFORMED);
        ClinicalInput pcom = input("m", "imaging.pcom_report", InformationState.POSITIVE, null, ONE, null);
        for (String edgeId : List.of("E019", "E040", "E043")) {
            QuestionStatus status = status(edgeId, Subject.PARTNER_ONE, performed);
            assertEquals("PERFORMED", text(status));
            assertEquals(edgeId, status.link().edgeId());
            // The report prevents a suggestion for every question, and establishes performance for none.
            assertEquals("RECORD_UNCLEAR RELATED_RESULT_RECORDED", text(status(edgeId, Subject.PARTNER_ONE, pcom,
                    record("n", ULTRASOUND, ONE, Applicability.APPLICABLE, Performance.NOT_PERFORMED))));
        }
        assertEquals(3, List.of("E019", "E040", "E043").stream()
                .map(edgeId -> status(edgeId, Subject.PARTNER_ONE, performed).link().targetId()).distinct().count());
    }

    @Test
    void aQuestionWithoutAnApprovedLinkGetsNoStatusHere() {
        for (String edgeId : List.of("E021", "E032", "E033")) {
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
        return new InvestigationStatusCalculator(catalog, mapping, graph);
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
