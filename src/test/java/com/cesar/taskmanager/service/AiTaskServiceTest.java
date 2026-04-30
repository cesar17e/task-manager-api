package com.cesar.taskmanager.service;

import com.cesar.taskmanager.dto.AiTaskSuggestionRequest;
import com.cesar.taskmanager.dto.AiTaskSuggestionResponse;
import com.cesar.taskmanager.model.Priority;
import com.cesar.taskmanager.model.TaskStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AiTaskService fallback behavior and response parsing.
 */
class AiTaskServiceTest {

    private RestTemplate restTemplate;
    private AiTaskService aiTaskService;

    @BeforeEach
    void setUp() {
        restTemplate = mock(RestTemplate.class);
        aiTaskService = new AiTaskService(restTemplate, new ObjectMapper());

        ReflectionTestUtils.setField(aiTaskService, "model", "gpt-4.1-mini");
    }

    @Test
    void suggestTask_shouldReturnFallbackWhenApiKeyIsMissing() {
        ReflectionTestUtils.setField(aiTaskService, "apiKey", "");

        AiTaskSuggestionRequest request = new AiTaskSuggestionRequest();
        request.setInput("Buy groceries");

        AiTaskSuggestionResponse response = aiTaskService.suggestTask(request);

        assertEquals("Buy groceries", response.getTitle());
        assertNull(response.getDescription());
        assertNull(response.getDueDate());
        assertEquals(Priority.MEDIUM, response.getPriority());
        assertEquals(TaskStatus.TODO, response.getStatus());

        // No external API call should happen when the key is missing.
        verifyNoInteractions(restTemplate);
    }

    @Test
    void suggestTask_shouldParseValidOpenAiResponse() {
        ReflectionTestUtils.setField(aiTaskService, "apiKey", "test-api-key");

        AiTaskSuggestionRequest request = new AiTaskSuggestionRequest();
        request.setInput("Finish report tomorrow, high priority");

        String openAiResponse = """
                {
                  "output": [
                    {
                      "content": [
                        {
                          "type": "output_text",
                          "text": "{\\"title\\":\\"Finish report\\",\\"description\\":null,\\"dueDate\\":\\"2026-05-01\\",\\"priority\\":\\"HIGH\\",\\"status\\":\\"TODO\\"}"
                        }
                      ]
                    }
                  ]
                }
                """;

        when(restTemplate.exchange(
                anyString(),
                any(),
                any(),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok(openAiResponse));

        AiTaskSuggestionResponse response = aiTaskService.suggestTask(request);

        assertEquals("Finish report", response.getTitle());
        assertNull(response.getDescription());
        assertEquals(LocalDate.of(2026, 5, 1), response.getDueDate());
        assertEquals(Priority.HIGH, response.getPriority());
        assertEquals(TaskStatus.TODO, response.getStatus());

        verify(restTemplate).exchange(anyString(), any(), any(), eq(String.class));
    }

    @Test
    void suggestTask_shouldFallbackWhenOpenAiResponseIsMalformed() {
        ReflectionTestUtils.setField(aiTaskService, "apiKey", "test-api-key");

        AiTaskSuggestionRequest request = new AiTaskSuggestionRequest();
        request.setInput("Clean room");

        String malformedResponse = """
                {
                  "output": [
                    {
                      "content": [
                        {
                          "type": "output_text",
                          "text": "not valid json"
                        }
                      ]
                    }
                  ]
                }
                """;

        when(restTemplate.exchange(
                anyString(),
                any(),
                any(),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok(malformedResponse));

        AiTaskSuggestionResponse response = aiTaskService.suggestTask(request);

        assertEquals("Clean room", response.getTitle());
        assertNull(response.getDueDate());
        assertEquals(Priority.MEDIUM, response.getPriority());
        assertEquals(TaskStatus.TODO, response.getStatus());
    }

    @Test
    void suggestTask_shouldDefaultInvalidFieldsFromAiResponse() {
        ReflectionTestUtils.setField(aiTaskService, "apiKey", "test-api-key");

        AiTaskSuggestionRequest request = new AiTaskSuggestionRequest();
        request.setInput("Do laundry");

        String responseWithInvalidFields = """
                {
                  "output": [
                    {
                      "content": [
                        {
                          "type": "output_text",
                          "text": "{\\"title\\":\\"Do laundry\\",\\"description\\":null,\\"dueDate\\":\\"tomorrow\\",\\"priority\\":\\"URGENT\\",\\"status\\":\\"STARTED\\"}"
                        }
                      ]
                    }
                  ]
                }
                """;

        when(restTemplate.exchange(
                anyString(),
                any(),
                any(),
                eq(String.class)
        )).thenReturn(ResponseEntity.ok(responseWithInvalidFields));

        AiTaskSuggestionResponse response = aiTaskService.suggestTask(request);

        assertEquals("Do laundry", response.getTitle());
        assertNull(response.getDueDate());
        assertEquals(Priority.MEDIUM, response.getPriority());
        assertEquals(TaskStatus.TODO, response.getStatus());
    }
}