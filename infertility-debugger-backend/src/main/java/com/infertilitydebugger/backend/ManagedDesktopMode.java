package com.infertilitydebugger.backend;

import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.time.Duration;
import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;

/**
 * Ties the backend to the desktop application that started it (TASK-039). Active only with the exact
 * argument {@value #ARGUMENT}.
 *
 * <p>The desktop application holds the other end of standard input. The operating system closes that pipe
 * when the desktop application ends for any reason, so no process ID has to be watched.
 */
final class ManagedDesktopMode {
    static final String ARGUMENT = "--app.desktop.managed=true";
    static final String PORT_LINE = "INFERTILITY_DEBUGGER_PORT=";
    private static final Duration SHUTDOWN_LIMIT = Duration.ofSeconds(10);

    private ManagedDesktopMode() {
    }

    static boolean isRequested(String[] args) {
        return Arrays.asList(args).contains(ARGUMENT);
    }

    static void enable(SpringApplication application) {
        application.addListeners(portReporter(System.out));
        watch(System.in, ManagedDesktopMode::shutDown);
    }

    /** Tells the desktop application which free port the server received. */
    static ApplicationListener<WebServerInitializedEvent> portReporter(PrintStream out) {
        return event -> {
            out.println(PORT_LINE + event.getWebServer().getPort());
            out.flush();
        };
    }

    static Thread watch(InputStream parent, Runnable onParentGone) {
        return Thread.ofPlatform().daemon().name("desktop-parent").start(() -> {
            try {
                while (parent.read() != -1) {
                    // The content is irrelevant; only the end of the stream counts.
                }
            } catch (IOException closed) {
                // A broken pipe also means that the desktop application is gone.
            }
            onParentGone.run();
        });
    }

    /** Runs the normal shutdown hooks, and ends the process if they do not finish in time. */
    private static void shutDown() {
        Thread.ofPlatform().daemon().name("desktop-shutdown-limit").start(() -> {
            try {
                Thread.sleep(SHUTDOWN_LIMIT);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
            }
            Runtime.getRuntime().halt(1);
        });
        System.exit(0);
    }
}
