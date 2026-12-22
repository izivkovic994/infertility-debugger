package com.infertilitydebugger.backend.mapping;

/** Startup failure raised when the mapping catalog cannot be loaded or validated. */
public final class MappingCatalogException extends RuntimeException {

    public enum Category {
        RESOURCE,
        INVALID_JSON,
        SCHEMA,
        STRUCTURE,
        GRAPH_REFERENCE
    }

    private final Category category;

    public MappingCatalogException(Category category, String message, Throwable cause) {
        super(message, cause);
        this.category = category;
    }

    public MappingCatalogException(Category category, String message) {
        super(message);
        this.category = category;
    }

    public Category category() {
        return category;
    }
}
