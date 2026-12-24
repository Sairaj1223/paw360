package com.paw360.assistant;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

/** Sends questions to Google's Gemini. If the first model gives no answer, it tries the backup model once. */
@Component
public class GeminiClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiClient.class);

    /** Gemini must answer in this form, so the app can read "urgent" reliably. */
    private static final Map<String, Object> ANSWER_FORM = Map.of(
            "type", "OBJECT",
            "properties", Map.of(
                    "urgent", Map.of("type", "BOOLEAN"),
                    "answer", Map.of("type", "STRING")),
            "required", List.of("urgent", "answer"));

    private final RestClient http;
    private final ObjectMapper json;
    private final String apiKey;
    private final List<String> models;

    public GeminiClient(ObjectMapper json,
            @Value("${paw360.gemini.url}") String url,
            @Value("${paw360.gemini.api-key}") String apiKey,
            @Value("${paw360.gemini.model}") String model,
            @Value("${paw360.gemini.backup-model}") String backupModel) {
        JdkClientHttpRequestFactory requests = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4)).build());
        // Two tries together must stay below proxyTimeout in the frontend's next.config.ts.
        requests.setReadTimeout(Duration.ofSeconds(24));
        this.http = RestClient.builder().baseUrl(url).requestFactory(requests).build();
        this.json = json;
        this.apiKey = apiKey;
        this.models = List.of(model, backupModel);
    }

    @Override
    public Answer answer(String instructions, List<Turn> conversation, byte[] photo) {
        if (apiKey.isBlank()) throw new NoAnswerException("GEMINI_API_KEY is not set");

        List<Map<String, Object>> contents = new ArrayList<>();
        for (Turn turn : conversation) {
            boolean isLast = contents.size() == conversation.size() - 1;
            contents.add(toContent(turn, isLast ? photo : null));
        }

        Map<String, Object> body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", instructions))),
                "contents", contents,
                "generationConfig", Map.of(
                        "maxOutputTokens", 4096,
                        "thinkingConfig", Map.of("thinkingLevel", "low"), // Quicker answers, good enough for chat.
                        "responseMimeType", "application/json",
                        "responseSchema", ANSWER_FORM));
        NoAnswerException problem = null;
        for (String model : models) {
            try {
                return ask(model, body);
            } catch (NoAnswerException e) {
                log.warn("{}: {}", model, e.getMessage());
                problem = e;
            }
        }
        throw problem;
    }

    private Answer ask(String model, Map<String, Object> body) {
        long start = System.nanoTime();
        try {
            String response = http.post()
                    .uri("/v1beta/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
            return read(response);
        } catch (RestClientResponseException e) {
            throw new NoAnswerException("Gemini answered with status " + e.getStatusCode().value());
        } catch (RestClientException e) {
            throw new NoAnswerException("Could not reach Gemini");
        } finally {
            log.info("{} took {} ms", model, Duration.ofNanos(System.nanoTime() - start).toMillis());
        }
    }

    private static Map<String, Object> toContent(Turn turn, byte[] photo) {
        List<Map<String, Object>> parts = new ArrayList<>();
        if (photo != null) {
            parts.add(Map.of("inlineData", Map.of(
                    "mimeType", "image/jpeg",
                    "data", Base64.getEncoder().encodeToString(photo))));
        }
        parts.add(Map.of("text", turn.text()));
        return Map.of("role", turn.fromUser() ? "user" : "model", "parts", parts);
    }

    private Answer read(String response) {
        try {
            JsonNode candidate = json.readTree(response == null ? "" : response).path("candidates").path(0);
            StringBuilder text = new StringBuilder();
            for (JsonNode part : candidate.path("content").path("parts")) {
                if (!part.path("thought").asBoolean(false)) text.append(part.path("text").asString(""));
            }
            JsonNode answer = json.readTree(text.toString());
            String words = answer.path("answer").asString("").trim();
            // Without a clear true or false for "urgent", the answer is not safe to show.
            if (words.isEmpty() || !answer.path("urgent").isBoolean()) {
                throw new NoAnswerException("Gemini sent no usable answer: "
                        + candidate.path("finishReason").asString("no reason given"));
            }
            return new Answer(words, answer.path("urgent").asBoolean());
        } catch (JacksonException e) {
            throw new NoAnswerException("Gemini sent an answer that could not be read");
        }
    }
}
