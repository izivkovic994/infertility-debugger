package com.infertilitydebugger.backend.casemodel;

import java.time.Instant;

/** Optional facts about applicability and performance of an investigation input. */
public record InvestigationLifecycle(Applicability applicability, Performance performance,
        ResultAvailability resultAvailability, Instant performedAt) {
    public enum Applicability { APPLICABLE, KNOWN_NOT_APPLICABLE, UNKNOWN }
    public enum Performance { PERFORMED, NOT_PERFORMED, UNKNOWN }
    public enum ResultAvailability { AVAILABLE, REPORT_UNAVAILABLE, NO_RESULT_RECORD, UNKNOWN }
}
