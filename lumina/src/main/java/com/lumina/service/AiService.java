package com.lumina.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class AiService {

    private final WebClient webClient;
    private final String    model;

    public AiService(
        @Value("${ollama.url}")   String ollamaUrl,
        @Value("${ollama.model}") String model
    ) {
        this.webClient = WebClient.builder()
            .baseUrl(ollamaUrl)
            .codecs(c -> c.defaultCodecs().maxInMemorySize(16 * 1024 * 1024))
            .build();
        this.model = model;
    }

    /**
     * Single-turn prompt — system + user message.
     * Returns error string instead of throwing so callers stay clean.
     */
    public String prompt(String systemPrompt, String userMessage) {
        return chat(List.of(
            Map.of("role", "system", "content", systemPrompt),
            Map.of("role", "user",   "content", userMessage)
        ));
    }

    /**
     * Multi-turn chat — accepts full message history.
     * Used for "chat with PDF" feature.
     */
    public String chat(List<Map<String, String>> messages) {
        try {
            Map<String, Object> requestBody = Map.of(
                "model",    model,
                "messages", messages,
                "stream",   false
            );

            @SuppressWarnings("unchecked")
            Map<String, Object> response = webClient.post()
                .uri("/api/chat")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map.class)
                .timeout(Duration.ofSeconds(300))
                .block();

            if (response != null && response.containsKey("message")) {
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) response.get("message");
                return (String) message.get("content");
            }
            return "AI response was empty. Please try again.";

        } catch (WebClientRequestException e) {
            return "ERROR_OLLAMA_UNREACHABLE";
        } catch (Exception e) {
            return "AI error: " + e.getMessage();
        }
    }

    public boolean isAvailable() {
        try {
            webClient.get().uri("/api/tags")
                .retrieve().bodyToMono(String.class)
                .timeout(Duration.ofSeconds(4)).block();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public String getModel() { return model; }
}
