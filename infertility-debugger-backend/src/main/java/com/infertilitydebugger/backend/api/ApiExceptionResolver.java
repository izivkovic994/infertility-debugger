package com.infertilitydebugger.backend.api;

import java.io.IOException;
import java.util.Arrays;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.util.ServletRequestPathUtils;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

/**
 * Writes the structured errors of contract section 9 for paths under {@code /api}. It runs before the
 * framework's resolvers, which would log exception messages that can quote the request. Other paths
 * are left to the framework.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
class ApiExceptionResolver implements HandlerExceptionResolver {

    private static final Logger LOG = LoggerFactory.getLogger(ApiExceptionResolver.class);
    // The same matching as for controllers, so that no spelling of an API path escapes this resolver.
    private static final PathPattern API_PATHS = PathPatternParser.defaultInstance.parse("/api/**");

    @Override
    public ModelAndView resolveException(HttpServletRequest request, HttpServletResponse response,
            Object handler, Exception exception) {
        if (!API_PATHS.matches(ServletRequestPathUtils.getParsedRequestPath(request).pathWithinApplication())) {
            return null;
        }
        ApiError error = exception instanceof InvalidRequestException invalid ? invalid.error()
                : ApiError.of(frameworkCode(exception));
        log(error.code(), exception);
        response.resetBuffer();
        response.setStatus(error.code().status);
        if (exception instanceof ErrorResponse errorResponse && error.code() == ApiError.Code.METHOD_NOT_ALLOWED) {
            errorResponse.getHeaders().getAllow().forEach(method -> response.addHeader("Allow", method.name()));
        }
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        try {
            response.getOutputStream().write(ApiJson.MAPPER.writeValueAsBytes(error));
        } catch (IOException connectionClosed) {
            LOG.debug("The client closed the connection before the error was written");
        }
        return new ModelAndView();
    }

    private static ApiError.Code frameworkCode(Exception exception) {
        int status = exception instanceof ErrorResponse response ? response.getStatusCode().value() : 500;
        return switch (status) {
            case 404 -> ApiError.Code.NOT_FOUND;
            case 405 -> ApiError.Code.METHOD_NOT_ALLOWED;
            case 406 -> ApiError.Code.NOT_ACCEPTABLE;
            case 415 -> ApiError.Code.UNSUPPORTED_MEDIA_TYPE;
            default -> ApiError.Code.INTERNAL_ERROR;
        };
    }

    /** Never logs the path, the exception message or the exception itself: each can hold case data. */
    private static void log(ApiError.Code code, Exception exception) {
        if (code == ApiError.Code.INTERNAL_ERROR) {
            Throwable cause = exception;
            while (cause.getCause() != null && cause.getCause() != cause) {
                cause = cause.getCause();
            }
            LOG.error("Assessment API request failed: status={} code={} exception={} at={}", code.status, code,
                    cause.getClass().getName(), Arrays.stream(cause.getStackTrace()).limit(12).toList());
        } else {
            LOG.info("Assessment API request rejected: status={} code={}", code.status, code);
        }
    }
}
