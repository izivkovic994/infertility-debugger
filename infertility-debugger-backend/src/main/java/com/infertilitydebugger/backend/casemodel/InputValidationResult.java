package com.infertilitydebugger.backend.casemodel;

import java.util.List;
import java.util.Objects;

/** Immutable set of technical issues found during input validation. */
public record InputValidationResult(List<InputValidationIssue> issues) {

    public InputValidationResult {
        issues = List.copyOf(Objects.requireNonNull(issues, "issues"));
    }

    public boolean hasIssues() {
        return !issues.isEmpty();
    }
}
