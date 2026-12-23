package com.infertilitydebugger.backend.traversal;

/** Fail-closed startup exception for traversal-policy configuration. */
public final class TraversalPolicyException extends IllegalStateException {
    public TraversalPolicyException(String message) {
        super(message);
    }

    public TraversalPolicyException(String message, Throwable cause) {
        super(message, cause);
    }
}
