package com.cesar.taskmanager.service;

import com.cesar.taskmanager.dto.TaskRequest;
import com.cesar.taskmanager.dto.TaskResponse;
import com.cesar.taskmanager.exception.TaskNotFoundException;
import com.cesar.taskmanager.model.Priority;
import com.cesar.taskmanager.model.Task;
import com.cesar.taskmanager.model.TaskStatus;
import com.cesar.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService core CRUD behavior.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void createTask_shouldCreateTaskWithDefaultsWhenPriorityAndStatusAreNull() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Finish project");
        request.setDescription("Complete testing phase");
        request.setDueDate(LocalDate.of(2026, 5, 1));

        Task savedTask = new Task();
        savedTask.setId(1L);
        savedTask.setTitle(request.getTitle());
        savedTask.setDescription(request.getDescription());
        savedTask.setDueDate(request.getDueDate());
        // Task entity defaults should remain MEDIUM and TODO.

        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        TaskResponse response = taskService.createTask(request);

        assertEquals(1L, response.getId());
        assertEquals("Finish project", response.getTitle());
        assertEquals(Priority.MEDIUM, response.getPriority());
        assertEquals(TaskStatus.TODO, response.getStatus());

        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void getAllTasks_shouldReturnAllTasks() {
        Task task1 = new Task();
        task1.setId(1L);
        task1.setTitle("Task one");

        Task task2 = new Task();
        task2.setId(2L);
        task2.setTitle("Task two");
        task2.setPriority(Priority.HIGH);
        task2.setStatus(TaskStatus.IN_PROGRESS);

        when(taskRepository.findAll()).thenReturn(List.of(task1, task2));

        List<TaskResponse> responses = taskService.getAllTasks();

        assertEquals(2, responses.size());
        assertEquals("Task one", responses.get(0).getTitle());
        assertEquals("Task two", responses.get(1).getTitle());

        verify(taskRepository).findAll();
    }

    @Test
    void getTaskById_shouldReturnTaskWhenItExists() {
        Task task = new Task();
        task.setId(1L);
        task.setTitle("Existing task");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        TaskResponse response = taskService.getTaskById(1L);

        assertEquals(1L, response.getId());
        assertEquals("Existing task", response.getTitle());

        verify(taskRepository).findById(1L);
    }

    @Test
    void getTaskById_shouldThrowWhenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> taskService.getTaskById(99L));

        verify(taskRepository).findById(99L);
    }

    @Test
    void updateTask_shouldUpdateTaskAndPreserveExistingPriorityAndStatusWhenNull() {
        Task existingTask = new Task();
        existingTask.setId(1L);
        existingTask.setTitle("Old title");
        existingTask.setPriority(Priority.HIGH);
        existingTask.setStatus(TaskStatus.IN_PROGRESS);

        TaskRequest request = new TaskRequest();
        request.setTitle("Updated title");
        request.setDescription("Updated description");
        request.setDueDate(LocalDate.of(2026, 5, 2));
        request.setPriority(null);
        request.setStatus(null);

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));
        when(taskRepository.save(existingTask)).thenReturn(existingTask);

        TaskResponse response = taskService.updateTask(1L, request);

        assertEquals("Updated title", response.getTitle());
        assertEquals("Updated description", response.getDescription());
        assertEquals(LocalDate.of(2026, 5, 2), response.getDueDate());

        // Null request fields should not overwrite existing values.
        assertEquals(Priority.HIGH, response.getPriority());
        assertEquals(TaskStatus.IN_PROGRESS, response.getStatus());

        verify(taskRepository).findById(1L);
        verify(taskRepository).save(existingTask);
    }

    @Test
    void deleteTask_shouldDeleteExistingTask() {
        Task existingTask = new Task();
        existingTask.setId(1L);
        existingTask.setTitle("Delete me");

        when(taskRepository.findById(1L)).thenReturn(Optional.of(existingTask));

        taskService.deleteTask(1L);

        verify(taskRepository).findById(1L);
        verify(taskRepository).delete(existingTask);
    }
}