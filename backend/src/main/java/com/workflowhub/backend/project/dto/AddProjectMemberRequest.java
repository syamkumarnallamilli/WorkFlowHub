package com.workflowhub.backend.project.dto;

import jakarta.validation.constraints.NotNull;

public record AddProjectMemberRequest(

        @NotNull(message = "User ID is required")
        Long userId

) {
}