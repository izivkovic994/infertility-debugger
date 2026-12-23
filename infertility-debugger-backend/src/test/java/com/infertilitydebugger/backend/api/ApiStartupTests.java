package com.infertilitydebugger.backend.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.Socket;
import java.util.List;
import java.util.Map;

import com.infertilitydebugger.backend.InfertilityDebuggerBackendApplication;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

class ApiStartupTests {

    @Test
    void defaultServerIsReachableOnlyThroughLoopback() throws IOException {
        try (ConfigurableApplicationContext context = start()) {
            int port = port(context);
            assertEquals("127.0.0.1", context.getEnvironment().getProperty("server.address"));
            assertEquals(200, new ApiClient(port).send("GET", "/actuator/health", null, Map.of()).statusCode());
            for (InetAddress address : externalAddresses()) {
                assertThrows(IOException.class, () -> connect(address, port), address::toString);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"localhost", "127.0.0.2", "::1"})
    void otherLoopbackAddressesAreAccepted(String address) {
        start("--server.address=" + address).close();
    }

    @ParameterizedTest
    @ValueSource(strings = {"--server.address=0.0.0.0", "--server.address=::", "--server.address=",
            "--server.address=192.0.2.1", "--management.server.port=0"})
    void configurationThatCouldExposeTheServerPreventsStartup(String argument) {
        assertStartupFails(argument, argument.startsWith("--server") ? "server.address must be a loopback address"
                : "management.server.port is not supported");
    }

    @ParameterizedTest
    @ValueSource(strings = {"*", "http://*", "http://*.example.com", "http://localhost:*", "http://localhost:[*]",
            "http://localhost:4200/", "http://localhost:4200,http://example.com", "localhost:4200", "null", "",
            "file:///index.html", "http://user@localhost:4200", "http://localhost:4200?x"})
    void inexactOriginsPreventStartup(String origin) {
        assertThrows(IllegalStateException.class, () -> ApiConfiguration.exactOrigin(origin));
    }

    @Test
    void wildcardOriginStopsTheApplication() {
        assertStartupFails("--app.api.allowed-origin=*", "app.api.allowed-origin must be one exact origin");
    }

    @Test
    void configuredOriginReplacesTheDefault() {
        try (ConfigurableApplicationContext context = start("--app.api.allowed-origin=http://localhost:5000")) {
            ApiClient api = new ApiClient(port(context));
            for (String origin : List.of("http://localhost:5000", "http://localhost:4200")) {
                assertEquals(origin.endsWith("5000") ? 200 : 403, api.send("OPTIONS", ApiClient.PATH, null,
                        Map.of("Origin", origin, "Access-Control-Request-Method", "POST")).statusCode());
            }
        }
    }

    private static void assertStartupFails(String argument, String message) {
        Throwable failure = assertThrows(RuntimeException.class, () -> start(argument).close());
        StringBuilder messages = new StringBuilder();
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            messages.append(cause.getMessage()).append('\n');
        }
        assertTrue(messages.toString().contains(message), messages.toString());
    }

    private static ConfigurableApplicationContext start(String... arguments) {
        String[] all = java.util.Arrays.copyOf(arguments, arguments.length + 1);
        all[arguments.length] = "--server.port=0";
        return new SpringApplicationBuilder(InfertilityDebuggerBackendApplication.class).run(all);
    }

    private static int port(ConfigurableApplicationContext context) {
        return context.getEnvironment().getRequiredProperty("local.server.port", Integer.class);
    }

    private static List<InetAddress> externalAddresses() throws IOException {
        return NetworkInterface.networkInterfaces().filter(ApiStartupTests::isUp)
                .flatMap(NetworkInterface::inetAddresses).filter(address -> !address.isLoopbackAddress()).toList();
    }

    private static boolean isUp(NetworkInterface network) {
        try {
            return network.isUp();
        } catch (IOException exception) {
            return false;
        }
    }

    private static void connect(InetAddress address, int port) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(address, port), 1000);
        }
    }
}
