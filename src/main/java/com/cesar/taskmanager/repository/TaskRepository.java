package com.cesar.taskmanager.repository;

import com.cesar.taskmanager.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Repository for accessing and managing Task records in the database.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
}