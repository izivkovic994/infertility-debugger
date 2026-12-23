package com.infertilitydebugger.backend.graph;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/**
 * Read-only view of the source registry's recorded metadata. Availability is what the
 * registry records; no file, URL or DOI is opened or checked.
 */
public final class SourceRegistry {

    public enum Availability {
        /** The entry records {@code AVAILABLE_LOCALLY}, the only approved status. */
        AVAILABLE,
        /** The registry entry does not establish whether the source is available. */
        INCOMPLETE
    }

    public record SourceRecord(String sourceId, String title, String sourceVersion, Integer publicationYear,
            String url, String doi, Availability availability, String recordedStatus,
            List<String> localLocations, List<String> missingFields) {
        public SourceRecord {
            Objects.requireNonNull(sourceId);
            Objects.requireNonNull(availability);
            localLocations = List.copyOf(localLocations);
            missingFields = List.copyOf(missingFields);
        }
    }

    private final Map<String, SourceRecord> records;

    private SourceRegistry(Map<String, SourceRecord> records) {
        this.records = Map.copyOf(records);
    }

    public static SourceRegistry load(ObjectMapper mapper, Path registryPath) {
        JsonNode sources;
        try {
            sources = mapper.readTree(Files.readString(registryPath)).path("sources");
        } catch (IOException | RuntimeException exception) {
            throw new IllegalStateException("Could not read source registry '" + registryPath + "'", exception);
        }
        if (!sources.isArray()) {
            throw new IllegalStateException("Source registry '" + registryPath + "' must contain a sources array");
        }
        Map<String, SourceRecord> records = new LinkedHashMap<>();
        for (JsonNode source : sources) {
            SourceRecord record = read(source);
            if (records.put(record.sourceId(), record) != null) {
                throw new IllegalStateException("Duplicate source registry identifier '" + record.sourceId() + "'");
            }
        }
        return new SourceRegistry(records);
    }

    public Optional<SourceRecord> find(String sourceId) {
        return Optional.ofNullable(records.get(Objects.requireNonNull(sourceId)));
    }

    private static SourceRecord read(JsonNode source) {
        String sourceId = text(source, "source_id");
        if (sourceId == null) throw new IllegalStateException("Source registry entry has no source_id");
        JsonNode availability = source.path("source_material_availability");
        String status = text(availability, "status");
        List<String> locations = new ArrayList<>();
        for (JsonNode location : availability.path("local_locations")) {
            if (location.isString() && !location.asString().isBlank()) locations.add(location.asString());
        }
        String title = text(source, "title");
        String version = text(source, "source_version");
        Integer year = source.path("publication_year").isInt() ? source.path("publication_year").asInt() : null;
        String url = text(source, "url");
        String doi = text(source, "doi");

        List<String> missing = new ArrayList<>();
        if (title == null) missing.add("title");
        if (version == null) missing.add("source_version");
        if (year == null) missing.add("publication_year");
        if (url == null && doi == null) missing.add("url or doi");
        if (status == null) missing.add("source_material_availability.status");
        return new SourceRecord(sourceId, title, version, year, url, doi,
                "AVAILABLE_LOCALLY".equals(status) ? Availability.AVAILABLE : Availability.INCOMPLETE,
                status, locations, missing);
    }

    private static String text(JsonNode node, String field) {
        JsonNode value = node.path(field);
        return value.isString() && !value.asString().isBlank() ? value.asString() : null;
    }
}
