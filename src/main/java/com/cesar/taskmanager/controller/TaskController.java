package com.cesar.taskmanager.controller;

import com.cesar.taskmanager.dto.AiTaskSuggestionRequest;
import com.cesar.taskmanager.dto.AiTaskSuggestionResponse;
import com.cesar.taskmanager.dto.TaskRequest;
import com.cesar.taskmanager.dto.TaskResponse;
import com.cesar.taskmanager.service.AiTaskService;
import com.cesar.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller that exposes CRUD endpoints for managing tasks.
 */
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;
    private final AiTaskService aiTaskService;

    public TaskController(TaskService taskService, AiTaskService aiTaskService) {
        this.taskService = taskService;
        this.aiTaskService = aiTaskService;
    }

    /**
     * Creates a new task and returns the saved task with HTTP 201.
     */
    @PostMapping
    public ResponseEntity<TaskResponse> createTask(@Valid @RequestBody TaskRequest request) {
        TaskResponse createdTask = taskService.createTask(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTask);
    }

    /**
     * Returns all tasks.
     */
    @GetMapping
    public ResponseEntity<List<TaskResponse>> getAllTasks() {
        List<TaskResponse> tasks = taskService.getAllTasks();
        return ResponseEntity.ok(tasks);
    }

    /**
     * Returns one task by id.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TaskResponse> getTaskById(@PathVariable Long id) {
        TaskResponse task = taskService.getTaskById(id);
        return ResponseEntity.ok(task);
    }

    /**
     * Updates an existing task by id.
     */
    @PutMapping("/{id}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskRequest request
    ) {
        TaskResponse updatedTask = taskService.updateTask(id, request);
        return ResponseEntity.ok(updatedTask);
    }

    /**
     * Deletes an existing task by id and returns HTTP 204.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Converts natural language input into a structured task suggestion.
     * This endpoint is stateless and does not save anything to the database.
     */
    @PostMapping("/suggest")
    public ResponseEntity<AiTaskSuggestionResponse> suggestTask(
            @Valid @RequestBody AiTaskSuggestionRequest request
    ) {
        AiTaskSuggestionResponse suggestion = aiTaskService.suggestTask(request);
        return ResponseEntity.ok(suggestion);
    }
}