package com.infertilitydebugger.backend.api;

import static com.infertilitydebugger.backend.api.ApiFixtures.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import com.infertilitydebugger.backend.application.AssessmentService;
import com.infertilitydebugger.backend.graph.KnowledgeGraph;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

/** Records the JVM's own socket and file events while the controller evaluates a request. */
@SpringBootTest
class ApiIsolationTests {

    @Autowired
    private AssessmentService service;
    @Autowired
    private KnowledgeGraph graph;
    @Autowired
    private StructuredValueValidator structuredValues;
    @TempDir
    Path directory;

    @Test
    void evaluationUsesNoSocketAndWritesNoFile() throws Exception {
        AssessmentController controller = new AssessmentController(service, graph, structuredValues);
        byte[] body = bytes(caseOf(dysmenorrhea("a", "POSITIVE", ONE), menstrual("m", "OLIGOMENORRHEA", ONE),
                notPerformed("u", "investigation.pelvic_ultrasound", ONE), lab("t", "5.20")));

        assertEquals(List.of(), record("evaluation", () ->
                assertEquals(200, controller.evaluate(body).getStatusCode().value())));
        assertTrue(record("control", this::useSocketAndFile).containsAll(
                List.of("jdk.SocketWrite", "jdk.FileWrite")), "the recording must detect both");
    }

    private List<String> record(String name, ThrowingRunnable action) throws Exception {
        Path file = directory.resolve(name + ".jfr");
        try (Recording recording = new Recording()) {
            for (String event : List.of("jdk.SocketRead", "jdk.SocketWrite", "jdk.FileWrite")) {
                recording.enable(event).withThreshold(Duration.ZERO).withoutStackTrace();
            }
            recording.start();
            action.run();
            recording.stop();
            recording.dump(file);
        }
        String thread = Thread.currentThread().getName();
        return RecordingFile.readAllEvents(file).stream()
                .filter(event -> event.getThread() != null && thread.equals(event.getThread().getJavaName()))
                .filter(event -> !event.getEventType().getName().equals("jdk.FileWrite")
                        || event.getString("path") != null)
                .map(RecordedEvent::getEventType).map(type -> type.getName()).distinct().toList();
    }

    private void useSocketAndFile() throws IOException {
        Files.writeString(directory.resolve("control.txt"), "x");
        try (ServerSocket server = new ServerSocket(0, 1, java.net.InetAddress.getLoopbackAddress());
                Socket socket = new Socket(server.getInetAddress(), server.getLocalPort())) {
            socket.getOutputStream().write(1);
        }
    }

    private interface ThrowingRunnable {
        void run() throws Exception;
    }
}
