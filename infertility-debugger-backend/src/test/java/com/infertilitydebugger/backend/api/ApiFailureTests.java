package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.infertilitydebugger.backend.application.AssessmentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

/** Unexpected failures, with the error settings that the development tools activate. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.web.error.include-message=always", "spring.web.error.include-stacktrace=always",
        "spring.web.error.include-binding-errors=always", "spring.mvc.log-resolved-exception=true"})
@ExtendWith(OutputCaptureExtension.class)
class ApiFailureTests {

    @LocalServerPort
    private int port;
    @MockitoBean
    private AssessmentService service;

    @Test
    void unexpectedFailuresRevealNothing(CapturedOutput output) {
        for (Throwable failure : new Throwable[] {
                new IllegalStateException("SECRET", new IllegalArgumentException("input 'SECRET' in C:\\SECRET")),
                new StackOverflowError("SECRET")}) {
            when(service.assess(any())).thenThrow(failure);
            var response = new ApiClient(port).post(caseWithId("SECRET-case",
                    dysmenorrhea("SECRET-id", "POSITIVE", ONE)));

            assertEquals(500, response.statusCode());
            assertEquals("{\"code\":\"INTERNAL_ERROR\",\"message\":\"The request could not be processed.\","
                    + "\"errors\":[]}", response.body());
            org.mockito.Mockito.reset(service);
        }
        assertFalse(output.getAll().contains("SECRET"), output.getAll());
        assertTrue(output.getAll().contains("exception=java.lang.IllegalArgumentException"));
        assertTrue(output.getAll().contains("exception=java.lang.StackOverflowError"));
    }

    @Test
    void rejectedRequestsAreNeverEvaluated() {
        ApiClient api = new ApiClient(port);
        String record = dysmenorrhea("a", "POSITIVE", ONE);
        for (String body : java.util.List.of("{", "{}", caseOf(record, record), caseOf(record).replace(ONE, TWO))) {
            api.rejected(body);
        }
        verify(service, never()).assess(any());
    }

    @Test
    void malformedAndUnknownRequestsRevealNothingWithDevelopmentSettings() {
        ApiClient api = new ApiClient(port);
        assertEquals("{\"code\":\"MALFORMED_REQUEST\",\"message\":\"The request body is missing or is not "
                + "acceptable JSON.\",\"errors\":[]}", api.post("{\"caseId\":SECRET}").body());
        assertEquals("{\"code\":\"NOT_FOUND\",\"message\":\"The requested path does not exist.\",\"errors\":[]}",
                api.send("GET", "/api/SECRET", null, java.util.Map.of()).body());
    }
}
