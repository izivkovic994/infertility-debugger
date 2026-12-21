package com.infertilitydebugger.backend.graph;

import java.nio.file.Path;
import java.util.Objects;

/** Categorized failure while reading and deserializing a configured graph file. */
public final class GraphLoadException extends RuntimeException {

    public enum Category {
        MISSING_FILE,
        UNREADABLE_FILE,
        INVALID_JSON
    }

    private final Path configuredPath;
    private final Category category;

    public GraphLoadException(Path configuredPath, Category category, String detail, Throwable cause) {
        super("Knowledge graph " + category + " (" + category.name().toLowerCase().replace('_', ' ') + ")"
                + " at configured location '" + configuredPath + "': " + detail, cause);
        this.configuredPath = Objects.requireNonNull(configuredPath, "configuredPath");
        this.category = Objects.requireNonNull(category, "category");
    }

    public Path configuredPath() {
        return configuredPath;
    }

    public Category category() {
        return category;
    }
}
