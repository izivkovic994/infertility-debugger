package com.infertilitydebugger.backend.api;

import java.util.List;

/** A request that cannot be evaluated. It carries no parser message, cause or submitted value. */
final class InvalidRequestException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final transient ApiError error;

    private InvalidRequestException(ApiError error) {
        super(error.code().name(), null, false, false);
        this.error = error;
    }

    static InvalidRequestException malformed() {
        return new InvalidRequestException(ApiError.of(ApiError.Code.MALFORMED_REQUEST));
    }

    static InvalidRequestException invalid(List<ApiError.Entry> entries) {
        return new InvalidRequestException(new ApiError(ApiError.Code.VALIDATION_FAILED,
                ApiError.Code.VALIDATION_FAILED.message, List.copyOf(entries)));
    }

    ApiError error() {
        return error;
    }
}
