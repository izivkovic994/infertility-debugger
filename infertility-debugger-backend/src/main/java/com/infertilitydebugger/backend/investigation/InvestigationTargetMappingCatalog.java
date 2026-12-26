package com.infertilitydebugger.backend.investigation;

import java.util.List;

public record InvestigationTargetMappingCatalog(String artifactId, String version, String graphId,
        String graphVersion, List<Entry> entries, List<ResultAssociation> resultAssociations) {
    public InvestigationTargetMappingCatalog {
        entries = List.copyOf(entries);
        resultAssociations = List.copyOf(resultAssociations);
    }

    public InvestigationTargetMappingCatalog(String artifactId, String version, String graphId,
            String graphVersion, List<Entry> entries) {
        this(artifactId, version, graphId, graphVersion, entries, List.of());
    }

    /**
     * @param missingFeatureOfGroup the counted group whose missing feature is assessed, or {@code null}
     * @param withheldWhen when the investigation is not suggested for this target, or {@code null}
     * @param indicatedBy what else makes the investigation relevant while it has no result, or {@code null}
     */
    public record Entry(String edgeId, String investigationId, String targetId, List<String> sourceReferences,
            Authorization catalogueInclusion, Authorization discoveryAuthorization,
            Authorization subjectApplicabilityAuthorization, Authorization resultInterpretationAuthorization,
            PartnerEvaluationRule partnerEvaluationRule, RelevanceRule relevanceRule,
            String missingFeatureOfGroup, WithheldRule withheldWhen, Indication indicatedBy) {
        public Entry { sourceReferences = List.copyOf(sourceReferences); }

        public Entry(String edgeId, String investigationId, String targetId, List<String> sourceReferences,
                Authorization catalogueInclusion, Authorization discoveryAuthorization,
                Authorization subjectApplicabilityAuthorization, Authorization resultInterpretationAuthorization) {
            this(edgeId, investigationId, targetId, sourceReferences, catalogueInclusion, discoveryAuthorization,
                    subjectApplicabilityAuthorization, resultInterpretationAuthorization, null,
                    RelevanceRule.OPEN_CAUSE, null, null, null);
        }

        public boolean discoveryApproved() {
            return catalogueInclusion == Authorization.APPROVED && discoveryAuthorization == Authorization.APPROVED
                    && subjectApplicabilityAuthorization == Authorization.APPROVED;
        }
    }

    /** When an investigation is relevant for its target (Next-Step Prioritization Section 3). */
    public enum RelevanceRule { OPEN_CAUSE, LISTED_CAUSE, CONDITION, NONE }

    /** The results that, recorded as low, withhold the investigation, with the reason and its source. */
    public record WithheldRule(List<String> anyInputRecordedLow, String reason, String sourceReference,
            String locator) {
        public WithheldRule { anyInputRecordedLow = List.copyOf(anyInputRecordedLow); }
    }

    /**
     * A supporting relationship of the target that indicates the investigation, with the passage that says so. It
     * is not a result and adds nothing to the evaluation of the target.
     */
    public record Indication(String edgeId, String sourceReference, String locator) {
    }

    /** Whether a related result answers the question of its relationship completely or in part. */
    public enum Answers { COMPLETE, PART }

    /**
     * Approved exception to discovery from an open question only: while the couple input is recorded, the target is
     * opened for the partner the link applies to, unless the investigation is performed or not applicable. No
     * record of the investigation is needed.
     */
    public record PartnerEvaluationRule(String requiredCoupleInput) {
    }

    /**
     * Approved link between a result recorded under its own input and an investigation. It allows the result to be
     * shown as related; it never shows that the investigation was performed.
     */
    public record ResultAssociation(String inputKey, String investigationId, String edgeId,
            List<String> sourceReferences, Answers answers, String limitation) {
        public ResultAssociation { sourceReferences = List.copyOf(sourceReferences); }
    }

    public enum Authorization { APPROVED, BLOCKED, UNRESOLVED }
}
