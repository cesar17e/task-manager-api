package com.cesar.taskmanager.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Request DTO for submitting natural language text to the AI task suggestion endpoint.
 */
public class AiTaskSuggestionRequest {

    @NotBlank
    private String input;

    public AiTaskSuggestionRequest() {
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }
}