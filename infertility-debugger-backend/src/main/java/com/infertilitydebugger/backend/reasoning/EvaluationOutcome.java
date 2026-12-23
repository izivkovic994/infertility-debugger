package com.infertilitydebugger.backend.reasoning;

/** Patient-facing graph evaluation outcomes; distinct from input and policy states. */
public enum EvaluationOutcome {
    SATISFIED,
    NOT_SATISFIED,
    INDETERMINATE,
    NOT_EVALUABLE,
    UNSUPPORTED
}
