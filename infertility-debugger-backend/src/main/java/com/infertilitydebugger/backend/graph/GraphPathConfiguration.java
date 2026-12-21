package com.infertilitydebugger.backend.graph;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;

/** Resolves the graph path without reading or changing process-wide environment state. */
public final class GraphPathConfiguration {

    public static final String PROPERTY_NAME = "app.graph.path";
    public static final String ENVIRONMENT_VARIABLE = "INFERTILITY_DEBUGGER_GRAPH_PATH";
    public static final String DEFAULT_PATH = "../fertility-knowledge-graph/fertility-knowledge-graph.json";

    private GraphPathConfiguration() {
    }

    public static Path resolve(String propertyValue, Map<String, String> environment) {
        Objects.requireNonNull(environment, "environment");
        String environmentValue = environment.get(ENVIRONMENT_VARIABLE);
        String configuredValue = hasText(environmentValue) ? environmentValue
                : hasText(propertyValue) ? propertyValue : DEFAULT_PATH;
        return Path.of(configuredValue);
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
