package com.infertilitydebugger.backend.application;

import java.util.Optional;

import com.infertilitydebugger.backend.graph.KnowledgeGraph.GraphEdge;

/** The clinical part of a relationship description, by the fixed rule of Explainability Section 3.6. */
public final class ShortDescription {
    private static final String MARKER = "Reasoning contribution:";

    private ShortDescription() {
    }

    /** Empty for other relationship types and for a description that the rule does not allow, never a partial text. */
    public static Optional<String> of(GraphEdge edge) {
        if (!CauseCoverage.isSupportType(edge) || edge.description() == null || edge.description().isBlank()) {
            return Optional.empty();
        }
        String description = edge.description();
        int marker = description.indexOf(MARKER);
        if (marker < 0) return Optional.of(description);
        String clinicalPart = description.substring(0, marker).strip();
        boolean allowed = marker == description.lastIndexOf(MARKER) && clinicalPart.length() > 1
                && clinicalPart.endsWith(".");
        return allowed ? Optional.of(clinicalPart) : Optional.empty();
    }
}
