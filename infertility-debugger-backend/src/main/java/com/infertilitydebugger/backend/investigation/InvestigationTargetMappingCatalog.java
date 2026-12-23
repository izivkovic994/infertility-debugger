package com.infertilitydebugger.backend.investigation;

import java.util.List;

public record InvestigationTargetMappingCatalog(String artifactId, String version, String graphId,
        String graphVersion, List<Entry> entries) {
    public InvestigationTargetMappingCatalog { entries = List.copyOf(entries); }

    public record Entry(String edgeId, String investigationId, String targetId, List<String> sourceReferences,
            Authorization catalogueInclusion, Authorization discoveryAuthorization,
            Authorization subjectApplicabilityAuthorization, Authorization resultInterpretationAuthorization) {
        public Entry { sourceReferences = List.copyOf(sourceReferences); }
    }
    public enum Authorization { APPROVED, BLOCKED, UNRESOLVED }
}
