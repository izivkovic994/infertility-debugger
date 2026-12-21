package com.infertilitydebugger.backend.casemodel;

/** Explicit information state; absence is not interpreted as a negative finding. */
public enum InformationState {
    POSITIVE,
    NEGATIVE,
    UNKNOWN,
    MISSING_NOT_RECORDED,
    NOT_ASSESSED,
    NOT_APPLICABLE
}
