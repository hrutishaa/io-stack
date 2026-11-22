package com.hrutishaa.iostack.llm;

import com.hrutishaa.iostack.context.MemoryItem;
import com.hrutishaa.iostack.core.UpstreamException;
import com.hrutishaa.iostack.qa.Answer;
import com.hrutishaa.iostack.qa.AnswerEngine;
import com.hrutishaa.iostack.qa.Citation;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/**
 * Optional answer engine for an OpenAI-compatible chat completions endpoint.
 * It is wired only when {@code IO_LLM_ENABLED=true} and {@code IO_LLM_API_KEY} is set.
 * The key is sent as a bearer token and is never written into answers or error text.
 */
public final class OpenAiCompatibleAnswerEngine implements AnswerEngine {

    public static final String NAME = "llm";

    private static final String SYSTEM = """
            You answer questions about what the wearer of a pair of AI glasses just heard, noted, or read.
            Use only the context snippets. If they do not contain the answer, say you do not know.
            Do not invent facts, names, or times.""";

    private final HttpClient http;
    private final URI completions;
    private final String model;
    private final String apiKey;
    private final ObjectMapper mapper;

    public OpenAiCompatibleAnswerEngine(HttpClient http, URI baseUrl, String model, String apiKey) {
        this.http = http;
        String base = baseUrl.toString();
        if (!base.endsWith("/")) {
            base = base + "/";
        }
        this.completions = URI.create(base).resolve("chat/completions");
        this.model = model == null || model.isBlank() ? "gpt-4o-mini" : model;
        this.apiKey = apiKey;
        this.mapper = new ObjectMapper();
    }

    public static void requireKey(String apiKey) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException("IO_LLM_API_KEY is required when IO_LLM_ENABLED=true");
        }
    }

    @Override
    public Answer answer(String question, List<MemoryItem> context, int examined) {
        if (context == null || context.isEmpty()) {
            return Answer.unknown(question, examined, NAME);
        }
        String content = complete(question, context);
        List<Citation> citations = new ArrayList<>();
        for (MemoryItem item : context) {
            citations.add(new Citation(item.id(), item.kind(), excerpt(item.text(), 240), item.createdAt()));
        }
        return new Answer(question, content, NAME, examined, citations);
    }

    private String complete(String question, List<MemoryItem> context) {
        ObjectNode root = mapper.createObjectNode();
        root.put("model", model);
        root.put("temperature", 0);
        ArrayNode messages = root.putArray("messages");
        messages.addObject().put("role", "system").put("content", SYSTEM);
        messages.addObject().put("role", "user").put("content", userPrompt(question, context));
        HttpRequest request = HttpRequest.newBuilder(completions)
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(root.toString()))
                .build();
        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException ex) {
            throw new UpstreamException("language model request failed");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new UpstreamException("language model request failed");
        }
        if (response.statusCode() < 200 || response.statusCode() >= 300) {
            throw new UpstreamException("language model returned HTTP " + response.statusCode());
        }
        JsonNode content = mapper.readTree(response.body()).path("choices").path(0).path("message").path("content");
        String text = content.asString("").trim();
        if (text.isEmpty()) {
            throw new UpstreamException("language model returned an empty answer");
        }
        return text;
    }

    private static String userPrompt(String question, List<MemoryItem> context) {
        StringBuilder prompt = new StringBuilder();
        prompt.append("Question: ").append(question).append("\n\nContext:\n");
        int index = 1;
        for (MemoryItem item : context) {
            prompt.append(index++)
                    .append(". [")
                    .append(item.kind())
                    .append("] ")
                    .append(excerpt(item.text(), 500))
                    .append('\n');
        }
        return prompt.toString();
    }

    private static String excerpt(String text, int max) {
        if (text.length() <= max) {
            return text;
        }
        return text.substring(0, max - 1).trim() + "…";
    }
}
