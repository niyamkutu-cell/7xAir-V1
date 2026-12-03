package com.sevenxair.client.ai;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Connects the 7xair In-Game Client to the secure 7xair backend Gemini proxy
 * on a dedicated virtual-thread pool so Minecraft's render thread never stalls.
 */
public final class GeminiClientBridge {
    private static final Gson GSON = new Gson();
    private static final ExecutorService IO_EXECUTOR = Executors.newVirtualThreadPerTaskExecutor();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(6))
            .executor(IO_EXECUTOR)
            .build();

    private final String proxyBaseUrl;

    public GeminiClientBridge(String proxyBaseUrl) {
        this.proxyBaseUrl = proxyBaseUrl;
    }

    public CompletableFuture<JsonObject> parseNaturalLanguageCommand(String playerInput, String mcVersion) {
        JsonObject payload = new JsonObject();
        payload.addProperty("input", playerInput);
        payload.addProperty("mcVersion", mcVersion);
        return postJson("/api/gemini/command", payload);
    }

    public CompletableFuture<JsonObject> moderateChatMessage(String author, String message, String strictness) {
        JsonObject payload = new JsonObject();
        payload.addProperty("author", author);
        payload.addProperty("message", message);
        payload.addProperty("strictness", strictness);
        return postJson("/api/gemini/moderate", payload);
    }

    private CompletableFuture<JsonObject> postJson(String endpoint, JsonObject body) {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create(proxyBaseUrl + endpoint))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(12))
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body)))
                .build();

        return HTTP.sendAsync(req, HttpResponse.BodyHandlers.ofString())
                .thenApply(res -> GSON.fromJson(res.body(), JsonObject.class));
    }
}
