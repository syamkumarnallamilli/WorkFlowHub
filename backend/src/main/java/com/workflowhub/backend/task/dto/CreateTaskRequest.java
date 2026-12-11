package com.workflowhub.backend.task.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateTaskRequest(

        @NotBlank(message = "Task title is required")
        @Size(
                max = 200,
                message = "Task title must not exceed 200 characters"
        )
        String title,

        @Size(
                max = 10000,
                message = "Task description must not exceed 10000 characters"
        )
        String description,

        LocalDate dueDate

) {
}