package com.infertilitydebugger.backend.api;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.stream.Collectors;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Builds requests as JSON text, because the text itself is what the API must handle. */
final class ApiFixtures {

    static final String ONE = "PARTNER_ONE";
    static final String TWO = "PARTNER_TWO";
    static final String COUPLE = "COUPLE";
    static final String UNRESOLVED = "UNRESOLVED";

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

    static String notPerformed(String id, String concept, String subject) {
        return input(id, concept, "NOT_ASSESSED", subject, lifecycle("APPLICABLE", "NOT_PERFORMED",
                "NO_RESULT_RECORD"));
    }

    static String lifecycle(String applicability, String performance, String availability) {
        return "\"investigationLifecycle\":{\"applicability\":\"%s\",\"performance\":\"%s\",\"resultAvailability\":\"%s\"}"
                .formatted(applicability, performance, availability);
    }

    /** Places each input in the container that matches its subject. */
    static String caseOf(String... inputs) {
        return caseWithId("case-1", inputs);
    }

    static String caseWithId(String caseId, String... inputs) {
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
