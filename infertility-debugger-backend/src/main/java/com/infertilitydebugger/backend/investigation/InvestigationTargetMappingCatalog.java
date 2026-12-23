package com.infertilitydebugger.backend.investigation;

import java.util.List;

public record InvestigationTargetMappingCatalog(String artifactId, String version, String graphId,
        String graphVersion, List<Entry> entries) {
    public InvestigationTargetMappingCatalog { entries = List.copyOf(entries); }

    public record Entry(String edgeId, String investigationId, String targetId, List<String> sourceReferences,
            Authorization catalogueInclusion, Authorization discoveryAuthorization,
            Authorization subjectApplicabilityAuthorization, Authorization resultInterpretationAuthorization,
            PartnerEvaluationRule partnerEvaluationRule) {
        public Entry { sourceReferences = List.copyOf(sourceReferences); }

        public Entry(String edgeId, String investigationId, String targetId, List<String> sourceReferences,
                Authorization catalogueInclusion, Authorization discoveryAuthorization,
                Authorization subjectApplicabilityAuthorization, Authorization resultInterpretationAuthorization) {
            this(edgeId, investigationId, targetId, sourceReferences, catalogueInclusion, discoveryAuthorization,
                    subjectApplicabilityAuthorization, resultInterpretationAuthorization, null);
        }

        public boolean discoveryApproved() {
            return catalogueInclusion == Authorization.APPROVED && discoveryAuthorization == Authorization.APPROVED
                    && subjectApplicabilityAuthorization == Authorization.APPROVED;
        }
    }

    /**
     * Approved exception to discovery from an open question only: the target is opened for a partner whose own
     * record names the investigation without it having been done, while the couple input is recorded.
     */
    public record PartnerEvaluationRule(String requiredCoupleInput) {
    }
    public enum Authorization { APPROVED, BLOCKED, UNRESOLVED }
}
