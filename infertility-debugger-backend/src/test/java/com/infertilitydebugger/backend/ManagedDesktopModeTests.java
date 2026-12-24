package com.infertilitydebugger.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.Test;

/** TASK-039: only a backend started by the desktop application ends with it. */
class ManagedDesktopModeTests {

    @Test
    void onlyTheExactArgumentEnablesTheMode() {
        assertTrue(ManagedDesktopMode.isRequested(new String[] {"--server.port=0", "--app.desktop.managed=true"}));
        assertFalse(ManagedDesktopMode.isRequested(new String[] {}));
        assertFalse(ManagedDesktopMode.isRequested(new String[] {"--app.desktop.managed=false"}));
        assertFalse(ManagedDesktopMode.isRequested(new String[] {"--app.desktop.managed"}));
    }

    @Test
    void theParentIsGoneOnlyWhenItsStreamEnds() throws Exception {
        PipedOutputStream parent = new PipedOutputStream();
        CountDownLatch gone = new CountDownLatch(1);
        ManagedDesktopMode.watch(new PipedInputStream(parent), gone::countDown);
        parent.write('x');
        parent.flush();
        assertFalse(gone.await(300, TimeUnit.MILLISECONDS));
        parent.close();
        assertTrue(gone.await(5, TimeUnit.SECONDS));
    }

    @Test
    void aBrokenStreamAlsoMeansTheParentIsGone() throws Exception {
        CountDownLatch gone = new CountDownLatch(1);
        ManagedDesktopMode.watch(new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("broken pipe");
            }
        }, gone::countDown);
        assertTrue(gone.await(5, TimeUnit.SECONDS));
    }

    @Test
    void aManagedBackendReportsItsPortAndEndsWithItsParent() throws Exception {
        Process backend = start("--app.desktop.managed=true");
        try {
            waitFor(backend, ManagedDesktopMode.PORT_LINE);
            backend.getOutputStream().close();
            assertTrue(backend.waitFor(15, TimeUnit.SECONDS));
            assertEquals(0, backend.exitValue());
        } finally {
            backend.destroyForcibly();
        }
    }

    @Test
    void anOrdinaryBackendKeepsRunningWithoutStandardInput() throws Exception {
        Process backend = start();
        try {
            backend.getOutputStream().close();
            waitFor(backend, "Started InfertilityDebuggerBackendApplication");
            assertFalse(backend.waitFor(1, TimeUnit.SECONDS));
        } finally {
            backend.destroyForcibly();
        }
    }

    private static Process start(String... arguments) throws IOException {
        List<String> command = new ArrayList<>(List.of(
                Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-cp",
                System.getProperty("java.class.path"), InfertilityDebuggerBackendApplication.class.getName(),
                "--server.port=0"));
        command.addAll(List.of(arguments));
        return new ProcessBuilder(command).redirectErrorStream(true).start();
    }

    private static void waitFor(Process backend, String text) throws IOException {
        BufferedReader output = new BufferedReader(new InputStreamReader(backend.getInputStream()));
        for (String line = output.readLine(); line != null; line = output.readLine()) {
            if (line.contains(text)) {
                return;
            }
        }
        throw new AssertionError("The backend ended before it printed: " + text);
    }
}
