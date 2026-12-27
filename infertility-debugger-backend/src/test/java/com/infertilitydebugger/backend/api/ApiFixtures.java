package com.infertilitydebugger.backend.api;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.infertilitydebugger.backend.casemodel.ClinicalInput;
import com.infertilitydebugger.backend.casemodel.InformationState;
import com.infertilitydebugger.backend.casemodel.InvestigationLifecycle;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Builds requests as JSON text, because the text itself is what the API must handle. */
final class ApiFixtures {

    static final String ONE = "PARTNER_ONE";
    static final String TWO = "PARTNER_TWO";
    static final String COUPLE = "COUPLE";
    static final String UNRESOLVED = "UNRESOLVED";

    /** A usable age. The text of the range avoids a remark that no range was supplied. */
    static final String AGE = input("added-age", "person.age", "POSITIVE", ONE, "\"value\":30",
            "\"unit\":\"years\"", "\"referenceRange\":{\"text\":\"none\"}");

    private ApiFixtures() {
    }

    /** @param extra further properties such as {@code "unit":"x"} */
    static String input(String id, String concept, String state, String subject, String... extra) {
        return "{\"id\":\"%s\",\"concept\":\"%s\",\"state\":\"%s\",\"attribution\":{\"subject\":\"%s\"},"
                .formatted(id, concept, state, subject)
                + "\"provenance\":{\"origin\":\"CLINICIAN_OBSERVED\"}"
                + Arrays.stream(extra).map(property -> "," + property).collect(Collectors.joining()) + "}";
    }

    static String age(int years, String subject) {
        return input("age-" + subject, "person.age", "POSITIVE", subject, "\"value\":" + years);
    }

    static String dysmenorrhea(String id, String state, String subject) {
        return input(id, "symptom.dysmenorrhea", state, subject);
    }

    static String lab(String id, String value, String... extra) {
        String[] all = Arrays.copyOf(extra, extra.length + 1);
        all[extra.length] = "\"value\":" + value;
        return input(id, "lab.tsh_result", "POSITIVE", ONE, all);
    }

    static String menstrual(String id, String classification, String subject) {
        return input(id, "history.menstrual_pattern", "POSITIVE", subject,
                "\"value\":{\"classification\":\"" + classification + "\"}");
    }

    /**
     * The record with a value that the API accepts for an input with choices, so that only its other parts decide
     * whether it is accepted.
     */
    static ObjectNode withChoice(ClinicalInput input) {
        ObjectNode record = ApiJson.MAPPER.valueToTree(ClinicalCaseMapper.toDto(input));
        if (record.hasNonNull("value")) record.putObject("value").put("classification", "UNCLEAR");
        return record;
    }

    /** A reported result of a catalog input needs its value, unless the investigation was performed (API-080). */
    static boolean lacksItsResult(ClinicalInput input) {
        return input.state() == InformationState.POSITIVE && input.value() == null
                && !input.concept().equals("not.in.catalog")
                && (input.investigationLifecycle() == null
                        || input.investigationLifecycle().performance() != InvestigationLifecycle.Performance.PERFORMED);
    }

    static String notPerformed(String id, String concept, String subject) {
        return input(id, concept, "NOT_ASSESSED", subject, lifecycle("APPLICABLE", "NOT_PERFORMED",
                "NO_RESULT_RECORD"));
    }

    static String lifecycle(String applicability, String performance, String availability) {
        return "\"investigationLifecycle\":{\"applicability\":\"%s\",\"performance\":\"%s\",\"resultAvailability\":\"%s\"}"
                .formatted(applicability, performance, availability);
    }

    /**
     * Places each input in the container that matches its subject. Without an age of partner one, {@link #AGE} is
     * added as the last record of partner one, because the API needs it (API-077).
     */
    static String caseOf(String... inputs) {
        return caseWithId("case-1", inputs);
    }

    static String caseWithId(String caseId, String... inputs) {
        boolean hasAge = Arrays.stream(inputs).map(ApiJson.MAPPER::readTree).anyMatch(input -> input.path("concept")
                .asString().equals("person.age") && !List.of(TWO, COUPLE, UNRESOLVED)
                        .contains(input.path("attribution").path("subject").asString()));
        return hasAge ? caseExactly(caseId, inputs)
                : caseExactly(caseId, Stream.concat(Arrays.stream(inputs), Stream.of(AGE)).toArray(String[]::new));
    }

    /** Replaces the first occurrence only, so that the age added at the end stays as it is. */
    static String replaceFirst(String text, String old, String replacement) {
        return text.replaceFirst(Pattern.quote(old), Matcher.quoteReplacement(replacement));
    }

    /** The records exactly as given, without an added age. */
    static String caseExactly(String caseId, String... inputs) {
        ObjectNode root = ApiJson.MAPPER.createObjectNode().put("caseId", caseId);
        ArrayNode one = root.putObject("partnerOne").putArray("inputs");
        ArrayNode two = root.putObject("partnerTwo").putArray("inputs");
        ArrayNode couple = root.putObject("couple").putArray("inputs");
        ArrayNode unresolved = root.putArray("unresolvedInputs");
        for (String input : inputs) {
            JsonNode node = ApiJson.MAPPER.readTree(input);
            switch (node.path("attribution").path("subject").asString()) {
                case TWO -> two.add(node);
                case COUPLE -> couple.add(node);
                case UNRESOLVED -> unresolved.add(node);
                default -> one.add(node);
            }
        }
        return ApiJson.MAPPER.writeValueAsString(root);
    }

    static byte[] bytes(String text) {
        return text.getBytes(StandardCharsets.UTF_8);
    }
}
