package com.infertilitydebugger.backend.casemodel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Applicability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.Performance;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle.ResultAvailability;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycleValidator.Rule;
import org.junit.jupiter.api.Test;

/** Checks the validator against the approved table, which is written here independently of its rules. */
public class InvestigationLifecycleMatrixTests {

    /**
     * REST API contract 5.7.3: performance | availability | states with a value | states without a value |
     * states without a value for KNOWN_NOT_APPLICABLE | performedAt allowed (never for KNOWN_NOT_APPLICABLE).
     */
    private static final String APPROVED = """
            omitted       | omitted            | PNU | PNUMA | MAX | yes
            omitted       | AVAILABLE          | PNU | -     | -   | yes
            omitted       | REPORT_UNAVAILABLE | -   | -     | -   | no
            omitted       | NO_RESULT_RECORD   | -   | UMA   | MAX | yes
            omitted       | UNKNOWN            | -   | UMA   | MAX | yes
            PERFORMED     | omitted            | PNU | PNUMA | -   | yes
            PERFORMED     | AVAILABLE          | PNU | -     | -   | yes
            PERFORMED     | REPORT_UNAVAILABLE | -   | UMA   | -   | yes
            PERFORMED     | NO_RESULT_RECORD   | -   | UMA   | -   | yes
            PERFORMED     | UNKNOWN            | -   | UMA   | -   | yes
            NOT_PERFORMED | omitted            | -   | MA    | MAX | no
            NOT_PERFORMED | AVAILABLE          | -   | -     | -   | no
            NOT_PERFORMED | REPORT_UNAVAILABLE | -   | -     | -   | no
            NOT_PERFORMED | NO_RESULT_RECORD   | -   | MA    | MAX | no
            NOT_PERFORMED | UNKNOWN            | -   | -     | -   | no
            UNKNOWN       | omitted            | PNU | PNUMA | MAX | no
            UNKNOWN       | AVAILABLE          | -   | -     | -   | no
            UNKNOWN       | REPORT_UNAVAILABLE | -   | -     | -   | no
            UNKNOWN       | NO_RESULT_RECORD   | -   | UMA   | MAX | no
            UNKNOWN       | UNKNOWN            | -   | -     | -   | no
            """;

    private static final Map<Character, InformationState> STATES = Map.of(
            'P', InformationState.POSITIVE, 'N', InformationState.NEGATIVE, 'U', InformationState.UNKNOWN,
            'M', InformationState.MISSING_NOT_RECORDED, 'A', InformationState.NOT_ASSESSED,
            'X', InformationState.NOT_APPLICABLE);

    public record Combination(ClinicalInput input, boolean approved) {
    }

    /** Every combination for the concept, with the verdict of the approved table. */
    public static List<Combination> combinations(String concept) {
        Map<String, String[]> table = new HashMap<>();
        APPROVED.lines().map(line -> line.split("\\s*\\|\\s*"))
                .forEach(cells -> table.put(cells[0].strip() + "/" + cells[1], cells));
        assertEquals(20, table.size());
        var provenance = new InputProvenance(InputProvenance.Origin.OTHER, null, null, null, null);
        List<Combination> combinations = new ArrayList<>();
        for (Applicability applicability : withOmitted(Applicability.values())) {
            for (Performance performance : withOmitted(Performance.values())) {
                for (ResultAvailability availability : withOmitted(ResultAvailability.values())) {
                    String[] row = table.get(name(performance) + "/" + name(availability));
                    boolean notApplicable = applicability == Applicability.KNOWN_NOT_APPLICABLE;
                    for (boolean hasValue : new boolean[] {false, true}) {
                        String allowed = notApplicable ? hasValue ? "-" : row[4] : hasValue ? row[2] : row[3];
                        for (InformationState state : InformationState.values()) {
                            for (boolean timed : new boolean[] {false, true}) {
                                boolean approved = states(allowed).contains(state)
                                        && (!timed || row[5].strip().equals("yes") && !notApplicable);
                                combinations.add(new Combination(new ClinicalInput("i", concept, state,
                                        hasValue ? ClinicalInput.decimalValue(BigDecimal.ONE) : null,
                                        SubjectAttribution.partnerOne(), provenance, null, null, null,
                                        new InvestigationLifecycle(applicability, performance, availability,
                                                timed ? Instant.EPOCH : null)), approved));
                            }
                        }
                    }
                }
            }
        }
        return combinations;
    }

    @Test
    void everyCombinationMatchesTheApprovedTable() {
        var validator = new InvestigationLifecycleValidator();
        List<Combination> combinations = combinations("investigation.pelvic_ultrasound");
        assertEquals(1920, combinations.size());
        assertEquals(288, combinations.stream().filter(Combination::approved).count());
        Set<Rule> used = EnumSet.noneOf(Rule.class);
        for (Combination combination : combinations) {
            var violations = validator.validate(combination.input());
            violations.forEach(violation -> used.add(violation.rule()));
            assertEquals(combination.approved(), violations.isEmpty(), () -> combination.input() + " " + violations);
            assertEquals(violations.size(), violations.stream().map(violation -> violation.rule()).distinct().count());
        }
        assertEquals(EnumSet.allOf(Rule.class), used);
    }

    /** One case per rule, so that a combination invalid for another reason cannot hide a missing rule. */
    @Test
    void eachRuleReportsItsOwnContradiction() {
        assertRules(record(InformationState.NOT_ASSESSED, false, null, Performance.NOT_PERFORMED,
                ResultAvailability.UNKNOWN, false), Rule.L1);
        assertRules(record(InformationState.NOT_APPLICABLE, true, Applicability.KNOWN_NOT_APPLICABLE,
                Performance.NOT_PERFORMED, null, false), Rule.L2, Rule.L7);
        assertRules(record(InformationState.UNKNOWN, false, null, null,
                ResultAvailability.REPORT_UNAVAILABLE, false), Rule.L3);
        assertRules(record(InformationState.POSITIVE, false, null, Performance.PERFORMED,
                ResultAvailability.AVAILABLE, false), Rule.L4);
        assertRules(record(InformationState.UNKNOWN, true, null, Performance.PERFORMED,
                ResultAvailability.NO_RESULT_RECORD, false), Rule.L5);
        assertRules(record(InformationState.NOT_ASSESSED, false, Applicability.KNOWN_NOT_APPLICABLE,
                Performance.PERFORMED, null, false), Rule.L6);
        assertRules(record(InformationState.UNKNOWN, false, Applicability.KNOWN_NOT_APPLICABLE,
                null, null, false), Rule.L7);
        assertRules(record(InformationState.NOT_APPLICABLE, false, null, null, null, false), Rule.L8);
        assertRules(record(InformationState.UNKNOWN, false, null, Performance.UNKNOWN,
                ResultAvailability.UNKNOWN, false), Rule.L9);
        assertRules(record(InformationState.UNKNOWN, true, null, Performance.PERFORMED,
                ResultAvailability.REPORT_UNAVAILABLE, false), Rule.L10);
        assertRules(record(InformationState.NEGATIVE, false, null, Performance.PERFORMED,
                ResultAvailability.NO_RESULT_RECORD, false), Rule.L11);
        assertRules(record(InformationState.UNKNOWN, false, null, Performance.NOT_PERFORMED,
                null, false), Rule.L12);
        assertRules(record(InformationState.NOT_ASSESSED, true, null, Performance.PERFORMED,
                null, false), Rule.L13);
        assertRules(record(InformationState.NOT_ASSESSED, false, null, Performance.NOT_PERFORMED,
                null, true), Rule.L14);
    }

    @Test
    void notApplicableNeedsApplicabilityOnlyForInvestigations() {
        var input = new ClinicalInput("i", "any", InformationState.NOT_APPLICABLE, null,
                SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.OTHER, null, null, null, null));
        var validator = new InvestigationLifecycleValidator();

        assertEquals(List.of(Rule.L8), rules(validator.validate(input, true)));
        assertEquals(List.of(), validator.validate(input, false));
    }

    private static ClinicalInput record(InformationState state, boolean hasValue, Applicability applicability,
            Performance performance, ResultAvailability availability, boolean timed) {
        return new ClinicalInput("i", "any", state, hasValue ? ClinicalInput.decimalValue(BigDecimal.ONE) : null,
                SubjectAttribution.partnerOne(),
                new InputProvenance(InputProvenance.Origin.OTHER, null, null, null, null), null, null, null,
                new InvestigationLifecycle(applicability, performance, availability, timed ? Instant.EPOCH : null));
    }

    private static void assertRules(ClinicalInput input, Rule... expected) {
        assertEquals(List.of(expected), rules(new InvestigationLifecycleValidator().validate(input)));
    }

    private static List<Rule> rules(List<InvestigationLifecycleValidator.Violation> violations) {
        return violations.stream().map(InvestigationLifecycleValidator.Violation::rule).toList();
    }

    private static Set<InformationState> states(String cell) {
        Set<InformationState> states = EnumSet.noneOf(InformationState.class);
        cell.chars().filter(letter -> letter != '-' && letter != ' ')
                .forEach(letter -> states.add(STATES.get((char) letter)));
        return states;
    }

    private static String name(Enum<?> value) {
        return value == null ? "omitted" : value.name();
    }

    private static <T> List<T> withOmitted(T[] values) {
        List<T> all = new ArrayList<>();
        all.add(null);
        all.addAll(Arrays.asList(values));
        return all;
    }
}
