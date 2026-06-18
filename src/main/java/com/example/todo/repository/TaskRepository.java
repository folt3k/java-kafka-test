package com.example.todo.repository;

import com.example.todo.domain.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

/**
 * Repozytorium Spring Data JPA. Daje gotowe metody CRUD (save, findById,
 * findAll, deleteById...) bez pisania implementacji.
 */
@Repository
public interface TaskRepository extends JpaRepository<Task, UUID> {
}
