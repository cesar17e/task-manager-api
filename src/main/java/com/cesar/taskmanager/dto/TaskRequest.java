package com.cesar.taskmanager.dto;

import com.cesar.taskmanager.model.Priority;
import com.cesar.taskmanager.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

/**
 * Request DTO used when creating or updating a task.
 */
public class TaskRequest {

    @NotBlank
    private String title;

    private String description;

    private LocalDate dueDate;

    private Priority priority;

    private TaskStatus status;

    public TaskRequest() {
    }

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