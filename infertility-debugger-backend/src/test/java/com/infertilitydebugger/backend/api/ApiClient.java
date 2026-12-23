package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.JsonNode;

/** Sends requests as plain text to a running server. */
final class ApiClient {

    static final String PATH = "/api/assessments/evaluate";

    private static final HttpClient CLIENT = HttpClient.newHttpClient();
    private final int port;

    ApiClient(int port) {
        this.port = port;
    }

    HttpResponse<String> post(String body) {
        return send("POST", PATH, body, Map.of("Content-Type", "application/json"));
    }

    JsonNode assess(String body) {
        HttpResponse<String> response = post(body);
        assertEquals(200, response.statusCode(), response.body());
        return ApiJson.MAPPER.readTree(response.body());
    }

    JsonNode rejected(String body) {
        HttpResponse<String> response = post(body);
        assertEquals(400, response.statusCode(), response.body());
        return ApiJson.MAPPER.readTree(response.body());
    }

    /** Returns "code path" of each reported error. */
    List<String> errors(String body) {
        return rejected(body).get("errors").valueStream()
                .map(error -> error.get("code").asString() + " " + error.get("path").asString()).toList();
    }

    HttpResponse<String> send(String method, String path, String body, Map<String, String> headers) {
        var request = HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body));
        headers.forEach(request::header);
        try {
            return CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException exception) {
            throw new java.io.UncheckedIOException(exception);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(exception);
        }
    }
}
