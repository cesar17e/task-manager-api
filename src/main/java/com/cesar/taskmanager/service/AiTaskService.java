package com.cesar.taskmanager.service;

import com.cesar.taskmanager.dto.AiTaskSuggestionRequest;
import com.cesar.taskmanager.dto.AiTaskSuggestionResponse;
import com.cesar.taskmanager.model.Priority;
import com.cesar.taskmanager.model.TaskStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.Map;

/**
 * Service for converting natural language input into a structured task suggestion.
 * This service is stateless and does not write anything to the database.
 */
@Service
public class AiTaskService {

    private static final String OPENAI_RESPONSES_URL = "https://api.openai.com/v1/responses";

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${openai.api.key:}")
    private String apiKey;

    @Value("${openai.model:gpt-4.1-mini}")
    private String model;

    public AiTaskService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Calls the AI model and returns a structured task suggestion.
     * Falls back to safe defaults if the API key is missing, the API call fails,
     * or the model returns malformed JSON.
     */
    public AiTaskSuggestionResponse suggestTask(AiTaskSuggestionRequest request) {
        if (apiKey == null || apiKey.isBlank()) {
            return fallbackSuggestion(request.getInput());
        }

        try {
            String prompt = buildPrompt(request.getInput());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> requestBody = Map.of(
                    "model", model,
                    "store", false,
                    "input", prompt,
                    "text", Map.of(
                            "format", Map.of(
                                    "type", "json_object"
                            )
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    OPENAI_RESPONSES_URL,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            String outputText = extractOutputText(response.getBody());
            return parseSuggestion(outputText, request.getInput());

        } catch (Exception ex) {
            return fallbackSuggestion(request.getInput());
        }
    }

    /**
     * The prompt tells the model to return only JSON matching AiTaskSuggestionResponse.
     */
    private String buildPrompt(String input) {
        return """
        Convert the following natural language task into a structured JSON object.

        Current date: %s

        Return ONLY valid JSON.
        Do not include markdown.
        Do not include explanations.

        The JSON must match this shape:
        {
          "title": "string",
          "description": "string or null",
          "dueDate": "YYYY-MM-DD or null",
          "priority": "LOW | MEDIUM | HIGH",
          "status": "TODO | IN_PROGRESS | DONE"
        }

        Rules:
        - title should be short and clear
        - description can be null if no extra details are provided
        - dueDate must be null if no date is clearly provided
        - priority must default to MEDIUM if unclear
        - status must default to TODO

        User input:
        "%s"
        """.formatted(LocalDate.now(), input);
    }

    /**
     * Extracts the assistant's text output from the Responses API response body.
     */
    private String extractOutputText(String responseBody) {
        try {
            if (responseBody == null || responseBody.isBlank()) {
                throw new IllegalArgumentException("Empty AI response body");
            }

            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode output = root.path("output");

            if (!output.isArray()) {
                throw new IllegalArgumentException("AI response missing output array");
            }

            for (JsonNode outputItem : output) {
                JsonNode content = outputItem.path("content");

                if (content.isArray()) {
                    for (JsonNode contentItem : content) {
                        if ("output_text".equals(contentItem.path("type").asText())) {
                            String text = contentItem.path("text").asText();

                            if (text != null && !text.isBlank()) {
                                return text;
                            }
                        }
                    }
                }
            }

            throw new IllegalArgumentException("AI response did not contain output_text");
        } catch (Exception ex) {
            throw new RuntimeException("Failed to parse AI response", ex);
        }
    }

    /**
     * Parses the model's JSON into AiTaskSuggestionResponse and fills missing/invalid fields.
     */
    private AiTaskSuggestionResponse parseSuggestion(String outputText, String originalInput) {
        try {
            JsonNode root = objectMapper.readTree(outputText);

            String title = getTextOrDefault(root, "title", originalInput);
            String description = getNullableText(root, "description");
            LocalDate dueDate = parseDateOrNull(getNullableText(root, "dueDate"));
            Priority priority = parsePriorityOrDefault(getNullableText(root, "priority"));
            TaskStatus status = parseStatusOrDefault(getNullableText(root, "status"));

            return new AiTaskSuggestionResponse(
                    title,
                    description,
                    dueDate,
                    priority,
                    status
            );
        } catch (Exception ex) {
            return fallbackSuggestion(originalInput);
        }
    }

    private String getTextOrDefault(JsonNode root, String fieldName, String defaultValue) {
        String value = getNullableText(root, fieldName);

        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return value;
    }

    private String getNullableText(JsonNode root, String fieldName) {
        JsonNode node = root.get(fieldName);

        if (node == null || node.isNull()) {
            return null;
        }

        String value = node.asText();

        if (value == null || value.isBlank()) {
            return null;
        }

        return value;
    }

    private LocalDate parseDateOrNull(String value) {
        if (value == null) {
            return null;
        }

        try {
            return LocalDate.parse(value);
        } catch (RuntimeException ex) {
            return null;
        }
    }

    private Priority parsePriorityOrDefault(String value) {
        if (value == null) {
            return Priority.MEDIUM;
        }

        try {
            return Priority.valueOf(value.toUpperCase());
        } catch (RuntimeException ex) {
            return Priority.MEDIUM;
        }
    }

    private TaskStatus parseStatusOrDefault(String value) {
        if (value == null) {
            return TaskStatus.TODO;
        }

        try {
            return TaskStatus.valueOf(value.toUpperCase());
        } catch (RuntimeException ex) {
            return TaskStatus.TODO;
        }
    }

    private AiTaskSuggestionResponse fallbackSuggestion(String input) {
        return new AiTaskSuggestionResponse(
                input,
                null,
                null,
                Priority.MEDIUM,
                TaskStatus.TODO
        );
    }
}