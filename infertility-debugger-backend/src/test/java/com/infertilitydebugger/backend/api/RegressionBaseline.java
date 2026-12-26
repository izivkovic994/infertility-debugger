package com.infertilitydebugger.backend.api;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Compares a response with the stored result of TASK-041. A response in the original format must
 * equal the stored one completely. A response in the amended format (REST API contract Section 15)
 * may differ only as listed in {@code approved-differences.json}, and every listed difference must
 * occur. There is no switch: the response itself shows which format it has.
 */
final class RegressionBaseline {

    static final Path FOLDER = Path.of("src", "test", "resources", "regression-baseline");
    static final JsonNode APPROVED = read(FOLDER.resolve("approved-differences.json"));

    private static final Set<String> NEW_PROPERTIES = new TreeSet<>(APPROVED.get("newProperties").valueStream()
            .map(property -> property.get("path").asString()).toList());

    private final String name;
    private final boolean amended;
    private final Set<String> newlyReferencedEdges = new HashSet<>();
    private final List<String> differences = new ArrayList<>();

    private RegressionBaseline(String name, boolean amended) {
        this.name = name;
        this.amended = amended;
    }

    static JsonNode read(Path file) {
        try {
            return ApiJson.MAPPER.readTree(Files.readString(file));
        } catch (IOException exception) {
            throw new UncheckedIOException(exception);
        }
    }

    static JsonNode stored(String name) {
        return read(FOLDER.resolve("cases").resolve(name + ".json"));
    }

    /** One line per difference that is not approved, with its place in the response. */
    static List<String> differences(String name, JsonNode stored, JsonNode actual) {
        boolean amended = hasNewProperty(actual, "");
        var comparison = new RegressionBaseline(name, amended);
        JsonNode expected = stored;
        if (amended) {
            expected = stored.deepCopy();
            JsonNode after = APPROVED.at("/cases").get(name).get("unresolvedTargetsAfter");
            if (after != null) ((ObjectNode) expected.get("coverage")).set("unresolvedTargets", after);
            comparison.collectNewReferences(actual);
        }
        comparison.compare(expected, actual, "");
        return List.copyOf(comparison.differences);
    }

    private static boolean hasNewProperty(JsonNode node, String pattern) {
        if (NEW_PROPERTIES.contains(pattern)) return true;
        if (node.isArray()) return node.valueStream().anyMatch(item -> hasNewProperty(item, pattern + "/*"));
        return node.isObject() && node.properties().stream()
                .anyMatch(property -> hasNewProperty(property.getValue(), pattern + "/" + property.getKey()));
    }

    private void compare(JsonNode expected, JsonNode actual, String path) {
        if (amended && path.equals("/investigations")) {
            compareInvestigations(actual);
        } else if (amended && path.equals("/graphEdges") && actual.isArray()) {
            compareGraphEdges(expected, actual, path);
        } else if (expected.isObject() && actual.isObject()) {
            compareObjects(expected, actual, path);
        } else if (expected.isArray() && actual.isArray()) {
            compareItems(expected.valueStream().toList(), actual.valueStream().toList(), path);
        } else if (expected.getNodeType() != actual.getNodeType()
                || !expected.toString().equals(actual.toString())) {
            differences.add(path + ": expected " + shortText(expected) + " but was " + shortText(actual));
        }
    }

    private void compareObjects(JsonNode expected, JsonNode actual, String path) {
        String pattern = path.replaceAll("/\\d+(?=/|$)", "/*");
        for (Map.Entry<String, JsonNode> property : expected.properties()) {
            String place = path + "/" + property.getKey();
            JsonNode value = actual.get(property.getKey());
            if (value == null) differences.add(place + ": property is missing");
            else compare(property.getValue(), value, place);
        }
        for (String property : actual.propertyNames()) {
            if (!expected.has(property) && !(amended && NEW_PROPERTIES.contains(pattern + "/" + property))) {
                differences.add(path + "/" + property + ": property is not approved");
            }
        }
        if (!amended) return;
        for (String property : NEW_PROPERTIES) {
            int end = property.lastIndexOf('/');
            if (property.substring(0, end).equals(pattern) && !actual.has(property.substring(end + 1))) {
                differences.add(path + property.substring(end) + ": approved new property is missing");
            }
        }
    }

    /** Array order is part of the result. */
    private void compareItems(List<JsonNode> expected, List<JsonNode> actual, String path) {
        if (expected.size() != actual.size()) {
            differences.add(path + ": expected " + expected.size() + " items but was " + actual.size());
        }
        for (int i = 0; i < Math.min(expected.size(), actual.size()); i++) {
            compare(expected.get(i), actual.get(i), path + "/" + i);
        }
    }

    /** Every stored edge stays, in its order and with its evidence. Others need an approved reference. */
    private void compareGraphEdges(JsonNode expected, JsonNode actual, String path) {
        Set<String> stored = new HashSet<>(ResponseAssertions.texts(expected, "id"));
        Set<String> added = new HashSet<>();
        List<JsonNode> kept = new ArrayList<>();
        for (JsonNode edge : actual) {
            String id = edge.path("id").asString("");
            if (stored.contains(id)) {
                kept.add(edge);
            } else if (!newlyReferencedEdges.contains(id) || !added.add(id)) {
                differences.add(path + ": edge " + id + " is not approved");
            }
            if (!edge.has("shortDescription")) {
                differences.add(path + ": edge " + id + " has no shortDescription");
            }
        }
        compareItems(expected.valueStream().toList(), kept, path);
    }

    private void collectNewReferences(JsonNode actual) {
        collectEdges(actual.path("investigations"));
        for (JsonNode candidate : actual.path("candidates")) {
            collectEdges(candidate.path("sourceSummaries"));
            collectEdges(candidate.path("unevaluatedConnectedCauses"));
            collectEdges(candidate.path("consideration"));
            collectEdges(candidate.path("notFitting"));
        }
    }

    private void collectEdges(JsonNode node) {
        if (node.isArray()) node.forEach(this::collectEdges);
        if (!node.isObject()) return;
        for (Map.Entry<String, JsonNode> property : node.properties()) {
            if (property.getKey().equals("edgeId")) newlyReferencedEdges.add(property.getValue().asString(""));
            if (property.getKey().equals("edgeIds")) {
                property.getValue().forEach(edge -> newlyReferencedEdges.add(edge.asString("")));
            }
            collectEdges(property.getValue());
        }
    }

    /** The complete list of approved statuses. Their order has no meaning. */
    private void compareInvestigations(JsonNode actual) {
        List<String> expected = APPROVED.at("/cases").get(name).get("investigationsAfter").valueStream()
                .map(status -> line(status.get("investigation"), status.get("subject"), status.get("target"),
                        status)).sorted().toList();
        List<String> found = actual.valueStream().flatMap(entry -> entry.path("targets").valueStream()
                .map(target -> line(entry.path("node").path("id"), entry.path("subject"),
                        target.path("targetNodeId"), target))).sorted().toList();
        if (!expected.equals(found)) {
            differences.add("/investigations: expected " + expected + " but was " + found);
        }
        if (actual.valueStream().anyMatch(entry -> entry.path("targets").isEmpty())) {
            differences.add("/investigations: an entry has no open question");
        }
    }

    private static String line(JsonNode investigation, JsonNode subject, JsonNode target, JsonNode status) {
        return String.join(" ", investigation.asString(""), subject.asString(""), target.asString(""),
                status.path("edgeId").asString(""), status.path("status").asString(""),
                status.path("reasons").toString());
    }

    private static String shortText(JsonNode node) {
        String text = node.toString();
        return text.length() > 120 ? text.substring(0, 120) + "..." : text;
    }
}
