package com.infertilitydebugger.backend.casemodel;

import java.time.Instant;

/** Context for the current in-memory evaluation only. */
public record EvaluationContext(Instant evaluatedAt, String description) {
}
