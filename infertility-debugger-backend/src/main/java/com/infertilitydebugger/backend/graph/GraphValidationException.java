package com.infertilitydebugger.backend.graph;

import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/** Categorized schema, graph-structure, or registry-reference validation failure. */
public final class GraphValidationException extends RuntimeException {

    public enum Category {
        INVALID_JSON,
        SCHEMA,
        STRUCTURAL,
        REGISTRY
    }

    private final Category category;
    private final Path graphPath;
    private final List<String> errors;

    public GraphValidationException(Category category, Path graphPath, List<String> errors) {
        super(category + " validation failed for graph '" + graphPath + "': " + String.join("; ", errors));
        this.category = Objects.requireNonNull(category, "category");
        this.graphPath = Objects.requireNonNull(graphPath, "graphPath");
        this.errors = List.copyOf(errors);
    }

    public Category category() {
        return category;
    }

    public Path graphPath() {
        return graphPath;
    }

    public List<String> errors() {
        return errors;
    }
}
