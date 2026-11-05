package com.hrutishaa.iostack.cli;

import static org.assertj.core.api.Assertions.assertThat;

import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class IoCliTest {

    @Test
    void helpReturnsZero() {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int code = IoCli.run(new String[] {"help"}, new PrintStream(out), new PrintStream(new ByteArrayOutputStream()));
        assertThat(code).isZero();
        assertThat(out.toString(StandardCharsets.UTF_8)).contains("listen").contains("demo");
    }

    @Test
    void unknownCommandReturnsOne() {
        ByteArrayOutputStream err = new ByteArrayOutputStream();
        int code = IoCli.run(new String[] {"nope"}, new PrintStream(new ByteArrayOutputStream()), new PrintStream(err));
        assertThat(code).isEqualTo(1);
        assertThat(err.toString(StandardCharsets.UTF_8)).contains("Unknown command");
    }

    @Test
    void demoWalksTheGlassesLoop() throws Exception {
        AtomicReference<String> question = new AtomicReference<>();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String path = exchange.getRequestURI().getPath();
            String request = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            byte[] response;
            int status = 200;
            if (path.startsWith("/api/v1/sessions/")) {
                status = 204;
                response = new byte[0];
            } else if ("/api/v1/qa".equals(path)) {
                question.set(request);
                response = """
                        {"text":"Design review moved to Thursday at 3pm in studio B.","engine":"extractive","examined":4,"citations":[]}
                        """.getBytes(StandardCharsets.UTF_8);
            } else if (path.contains("mic")) {
                response = """
                        {"id":"1","text":"Design review moved to Thursday at 3pm in studio B."}
                        """.getBytes(StandardCharsets.UTF_8);
                status = 201;
            } else {
                response = """
                        {"id":"2","title":"Before Thursday","text":"stored","engine":"stub-ocr"}
                        """.getBytes(StandardCharsets.UTF_8);
                status = 201;
            }
            if (response.length > 0) {
                exchange.getResponseHeaders().add("Content-Type", "application/json");
            }
            exchange.sendResponseHeaders(status, status == 204 ? -1 : response.length);
            if (status != 204) {
                exchange.getResponseBody().write(response);
            }
            exchange.close();
        });
        server.start();
        try {
            int port = server.getAddress().getPort();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ByteArrayOutputStream err = new ByteArrayOutputStream();
            int code = IoCli.run(
                    new String[] {"--base-url", "http://127.0.0.1:" + port, "--session", "demo", "demo"},
                    new PrintStream(out),
                    new PrintStream(err));
            assertThat(code).isZero();
            assertThat(out.toString(StandardCharsets.UTF_8)).contains("Thursday at 3pm").contains("studio B");
            assertThat(question.get()).contains("When is the design review");
            assertThat(err.toString(StandardCharsets.UTF_8)).isBlank();
        } finally {
            server.stop(0);
        }
    }
}
