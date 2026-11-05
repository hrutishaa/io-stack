package com.hrutishaa.iostack.cli;

import com.hrutishaa.iostack.cli.IoCli.Api;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

final class HttpApi implements Api {

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
    private final URI base;
    private final ObjectMapper mapper = new ObjectMapper();

    HttpApi(URI base) {
        String text = base.toString();
        this.base = URI.create(text.endsWith("/") ? text.substring(0, text.length() - 1) : text);
    }

    @Override
    public JsonNode get(String path) {
        return send(HttpRequest.newBuilder(resolve(path)).GET().build());
    }

    @Override
    public JsonNode post(String path, Map<String, Object> body) {
        HttpRequest request = HttpRequest.newBuilder(resolve(path))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
        return send(request);
    }

    @Override
    public void delete(String path) {
        send(HttpRequest.newBuilder(resolve(path)).DELETE().build());
    }

    private JsonNode send(HttpRequest request) {
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 204 || response.body() == null || response.body().isBlank()) {
                if (response.statusCode() >= 200 && response.statusCode() < 300) {
                    return mapper.createObjectNode();
                }
            }
            JsonNode node = response.body() == null || response.body().isBlank()
                    ? mapper.createObjectNode()
                    : mapper.readTree(response.body());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                String message = node.path("message").asString("HTTP " + response.statusCode());
                throw new ApiException(message);
            }
            return node;
        } catch (IOException ex) {
            throw new ApiException("Could not reach io-stack at " + base
                    + ". Start it with: mvn -pl app -am spring-boot:run");
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ApiException("Request interrupted");
        }
    }

    private URI resolve(String path) {
        return URI.create(base + path);
    }
}
