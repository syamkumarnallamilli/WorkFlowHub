package com.workflowhub.backend.task.dto;

import jakarta.validation.constraints.NotNull;

public record AssignTaskRequest(

        @NotNull(message = "User ID is required")
        Long userId

) {
}