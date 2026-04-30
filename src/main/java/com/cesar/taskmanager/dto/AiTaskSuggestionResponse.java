package com.cesar.taskmanager.dto;

import com.cesar.taskmanager.model.Priority;
import com.cesar.taskmanager.model.TaskStatus;

import java.time.LocalDate;

/**
 * Response DTO containing a structured task suggestion created from natural language input.
 */
public class AiTaskSuggestionResponse {

    private String title;

    private String description;

    private LocalDate dueDate;

    private Priority priority;

    private TaskStatus status;

    public AiTaskSuggestionResponse() {
    }

    public AiTaskSuggestionResponse(String title, String description, LocalDate dueDate,
                                    Priority priority, TaskStatus status) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
    }

    //Getter and Setter methods below

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}