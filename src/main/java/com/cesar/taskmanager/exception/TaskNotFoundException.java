package com.cesar.taskmanager.exception;

/**
 * Exception thrown when a requested task cannot be found.
 */
public class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(Long id) {
        super("Task not found with id: " + id);
    }
}