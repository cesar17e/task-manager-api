package com.cesar.taskmanager.service;

import com.cesar.taskmanager.dto.TaskRequest;
import com.cesar.taskmanager.dto.TaskResponse;
import com.cesar.taskmanager.model.Task;
import com.cesar.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import com.cesar.taskmanager.exception.TaskNotFoundException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for core task CRUD operations and DTO/entity mapping.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    /**
     * Creates a new task while preserving entity defaults for missing priority/status.
     */
    public TaskResponse createTask(TaskRequest request) {
        Task task = new Task();

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        // Only set these if provided, so Task's default MEDIUM/TODO values remain.
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        Task savedTask = taskRepository.save(task);
        return mapToResponse(savedTask);
    }

    /**
     * Returns all tasks as response DTOs.
     */
    public List<TaskResponse> getAllTasks() {
        return taskRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Finds a single task by id.
     */
    public TaskResponse getTaskById(Long id) {
        Task task = findTaskOrThrow(id);
        return mapToResponse(task);
    }

    /**
     * Updates an existing task. Null priority/status values do not overwrite existing values.
     */
    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findTaskOrThrow(id);

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setDueDate(request.getDueDate());

        // Preserve existing values if the request does not provide these fields.
        if (request.getPriority() != null) {
            task.setPriority(request.getPriority());
        }

        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }

        Task updatedTask = taskRepository.save(task);
        return mapToResponse(updatedTask);
    }

    /**
     * Deletes a task by id after verifying it exists.
     */
    public void deleteTask(Long id) {
        Task task = findTaskOrThrow(id);
        taskRepository.delete(task);
    }

    /**
     * Shared helper for not-found behavior until a custom exception is added later.
     */
    private Task findTaskOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }

    /**
     * Converts a Task entity into a response DTO.
     */
    private TaskResponse mapToResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getDueDate(),
                task.getPriority(),
                task.getStatus()
        );
    }
}