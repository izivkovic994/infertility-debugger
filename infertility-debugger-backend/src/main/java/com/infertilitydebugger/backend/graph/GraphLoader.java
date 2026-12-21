package com.infertilitydebugger.backend.graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;

/** Reads and deserializes one explicitly configured graph JSON file. */
public final class GraphLoader {

    private final ObjectMapper mapper;

    public GraphLoader(ObjectMapper mapper) {
        this.mapper = Objects.requireNonNull(mapper, "mapper");
    }

    public KnowledgeGraph load(Path configuredPath) {
        Objects.requireNonNull(configuredPath, "configuredPath");
        return deserialize(readFile(configuredPath), configuredPath);
    }

    /** Returns an application-acceptable graph only after schema and integrity validation succeed. */
    public KnowledgeGraph loadValidated(Path configuredPath, GraphValidator validator) {
        Objects.requireNonNull(validator, "validator");
        String graphJson = readFile(configuredPath);
        validator.validate(graphJson, configuredPath);
        return deserialize(graphJson, configuredPath);
    }

    private String readFile(Path configuredPath) {
        if (!Files.exists(configuredPath)) {
            throw failure(configuredPath, GraphLoadException.Category.MISSING_FILE,
                    "file does not exist", null);
        }
        if (!Files.isRegularFile(configuredPath) || !Files.isReadable(configuredPath)) {
            throw failure(configuredPath, GraphLoadException.Category.UNREADABLE_FILE,
                    "location is not a readable regular file", null);
        }
        try {
            return Files.readString(configuredPath);
        } catch (IOException exception) {
            throw failure(configuredPath, GraphLoadException.Category.UNREADABLE_FILE,
                    "file could not be read", exception);
        }
    }

    private KnowledgeGraph deserialize(String graphJson, Path configuredPath) {
        try {
            JsonNode document = mapper.readTree(graphJson);
            if (document == null) {
                throw failure(configuredPath, GraphLoadException.Category.INVALID_JSON,
                        "document is empty", null);
            }
            return mapper.treeToValue(document, KnowledgeGraph.class);
        } catch (JacksonException exception) {
            throw failure(configuredPath, GraphLoadException.Category.INVALID_JSON,
                    "JSON parsing or graph deserialization failed", exception);
        } catch (RuntimeException exception) {
            throw failure(configuredPath, GraphLoadException.Category.INVALID_JSON,
                    "JSON parsing or graph deserialization failed", exception);
        }
    }

    private GraphLoadException failure(Path path, GraphLoadException.Category category,
            String detail, Throwable cause) {
        return new GraphLoadException(path, category, detail, cause);
    }
}
