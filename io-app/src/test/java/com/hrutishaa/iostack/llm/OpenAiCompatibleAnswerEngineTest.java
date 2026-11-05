package com.hrutishaa.iostack.llm;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.context.MemoryKind;
import com.hrutishaa.iostack.core.UpstreamException;
import com.hrutishaa.iostack.qa.Answer;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class OpenAiCompatibleAnswerEngineTest {

    @Test
    void emptyContextDoesNotCallTheNetwork() {
        OpenAiCompatibleAnswerEngine engine = new OpenAiCompatibleAnswerEngine(
                java.net.http.HttpClient.newHttpClient(),
                URI.create("http://127.0.0.1:9/v1/"),
                "test-model",
                "test-key");
        Answer answer = engine.answer("when?", List.of(), 0);
        assertThat(answer.engine()).isEqualTo("llm");
        assertThat(answer.text()).contains("Nothing in recent context");
    }

    @Test
    void postsContextAndParsesTheCompletion() throws Exception {
        AtomicInteger hits = new AtomicInteger();
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            hits.incrementAndGet();
            String authorization = exchange.getRequestHeaders().getFirst("Authorization");
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            assertThat(authorization).isEqualTo("Bearer test-key");
            assertThat(body).contains("design review").contains("Thursday").doesNotContain("test-key");
            byte[] response = """
                    {"choices":[{"message":{"content":"Thursday at 3pm in studio B."}}]}
                    """.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        try {
            int port = server.getAddress().getPort();
            OpenAiCompatibleAnswerEngine engine = new OpenAiCompatibleAnswerEngine(
                    java.net.http.HttpClient.newHttpClient(),
                    URI.create("http://127.0.0.1:" + port + "/v1/"),
                    "test-model",
                    "test-key");
            MemoryItem item = new MemoryItem(
                    UUID.randomUUID(),
                    "demo",
                    MemoryKind.TRANSCRIPT,
                    "Design review moved to Thursday at 3pm in studio B.",
                    Map.of(),
                    Instant.parse("2026-11-05T18:00:00Z"));
            Answer answer = engine.answer("When is the design review?", List.of(item), 1);
            assertThat(answer.text()).isEqualTo("Thursday at 3pm in studio B.");
            assertThat(answer.engine()).isEqualTo("llm");
            assertThat(answer.citations()).hasSize(1);
            assertThat(hits).hasValue(1);
        } finally {
            server.stop(0);
        }
    }

    @Test
    void httpFailureDoesNotEchoTheKey() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/chat/completions", exchange -> {
            byte[] response = "nope test-key".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(401, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        });
        server.start();
        try {
            int port = server.getAddress().getPort();
            OpenAiCompatibleAnswerEngine engine = new OpenAiCompatibleAnswerEngine(
                    java.net.http.HttpClient.newHttpClient(),
                    URI.create("http://127.0.0.1:" + port + "/v1"),
                    "test-model",
                    "test-key");
            MemoryItem item = new MemoryItem(
                    UUID.randomUUID(), "demo", MemoryKind.NOTE, "bring the deck", Map.of(), Instant.EPOCH);
            assertThatThrownBy(() -> engine.answer("deck?", List.of(item), 1))
                    .isInstanceOf(UpstreamException.class)
                    .hasMessage("language model returned HTTP 401")
                    .hasMessageNotContaining("test-key");
        } finally {
            server.stop(0);
        }
    }

    @Test
    void missingKeyIsRejectedBeforeStartup() {
        assertThatThrownBy(() -> OpenAiCompatibleAnswerEngine.requireKey("  "))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("IO_LLM_API_KEY");
    }
}
