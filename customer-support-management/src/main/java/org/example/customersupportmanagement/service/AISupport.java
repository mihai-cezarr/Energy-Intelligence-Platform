package org.example.customersupportmanagement.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;

@Service
public class AISupport {

    private static final Logger logger = LoggerFactory.getLogger(AISupport.class);

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public AISupport(@Value("${gemini.api-key}") String apiKey,
                     @Value("${gemini.model}") String model){
        this.apiKey = apiKey;
        this.model = model;

        var requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(3_000);
        requestFactory.setReadTimeout(8_000);

        this.restClient = RestClient.builder().baseUrl("https://generativelanguage.googleapis.com")
                .requestFactory(requestFactory).build();
    }

    // we will send a request with a restClient to the API of the gemini AI model with a body
    // and wait for the response and send it to the websocket management to push it to the frontend

    public Optional<String> answer(String question) {
        if (apiKey.isBlank()) {
            return Optional.empty();
        }

        var body = Map.of(
                "systemInstruction", Map.of("parts", List.of(Map.of("text", """
                        Please before anything state in a few words that you are an AI assistant.
                        You are the support assistant for an energy management system.
                        Give concise and short answers about energy consumption, devices, and alerts.
                        You have no access to accounts, device readings, or admin actions.
                        If a question requires account-specific help, refer the user to an administrator.
                        """))),
                "contents", List.of(Map.of("parts", List.of(Map.of("text", question)))),
                "generationConfig", Map.of("maxOutputTokens", 512)
        );

        try {
            // here we send the request with the body and await for the response
            JsonNode response = restClient.post()
                    .uri("/v1beta/models/{model}:generateContent", model)
                    .header("x-goog-api-key", apiKey)
                    .body(body)
                    .retrieve()
                    .body(JsonNode.class);

            if (response == null) {
                return Optional.empty();
            }

            var answer = new StringJoiner("\n");
            for (JsonNode part : response.path("candidates").path(0)
                    .path("content").path("parts")) {
                String text = part.path("text").asText("").strip();
                if (!part.path("thought").asBoolean() && !text.isBlank()) {
                    answer.add(text);
                }
            }
            // extract and return the response from the AI model
            return Optional.of(answer.toString()).filter(text -> !text.isBlank());
        } catch (RestClientResponseException exception) {
            logger.warn("Gemini request failed with HTTP {}", exception.getStatusCode().value());
        } catch (RestClientException exception) {
            logger.warn("Gemini request could not be completed");
        }

        return Optional.empty();
    }
}
