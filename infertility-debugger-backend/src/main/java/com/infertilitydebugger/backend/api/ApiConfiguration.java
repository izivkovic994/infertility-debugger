package com.infertilitydebugger.backend.api;

import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.server.AbstractConfigurableWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

/** Local-only access and CORS (contract section 10). Unsafe configuration prevents startup. */
@Configuration(proxyBeanMethods = false)
class ApiConfiguration {

    /** Runs last, so that it sees the address the server will actually use, however it was set. */
    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    WebServerFactoryCustomizer<AbstractConfigurableWebServerFactory> loopbackOnly(Environment environment) {
        return factory -> {
            InetAddress address = factory.getAddress();
            if (address == null || !address.isLoopbackAddress()) {
                throw new IllegalStateException(
                        "server.address must be a loopback address such as 127.0.0.1; the API is local only");
            }
            if (environment.getProperty("management.server.port") != null) {
                throw new IllegalStateException("management.server.port is not supported, because it opens a "
                        + "second server that this local-only check does not cover");
            }
        };
    }

    /** A filter, so that error responses can also be read by the frontend. */
    @Bean
    CorsFilter corsFilter(@Value("${app.api.allowed-origin}") String allowedOrigin) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(exactOrigin(allowedOrigin)));
        cors.setAllowedMethods(List.of(HttpMethod.POST.name()));
        cors.setAllowedHeaders(List.of(HttpHeaders.CONTENT_TYPE));
        cors.setAllowCredentials(false);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cors);
        return new CorsFilter(source);
    }

    static String exactOrigin(String configured) {
        try {
            URI uri = new URI(configured);
            String exact = uri.getScheme() + "://" + uri.getHost() + (uri.getPort() < 0 ? "" : ":" + uri.getPort());
            if (("http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) && uri.getHost() != null
                    && configured.equals(exact)) {
                return configured;
            }
        } catch (URISyntaxException invalid) {
            // Reported below.
        }
        throw new IllegalStateException("app.api.allowed-origin must be one exact origin such as "
                + "http://localhost:4200, without a wildcard, path or trailing slash");
    }
}
