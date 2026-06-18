package com.example.todo.web.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Dane wejściowe przy tworzeniu zadania (POST /api/tasks).
 */
public record CreateTaskRequest(
        @NotBlank(message = "title nie może być pusty") String title,
        String description
) {
}
