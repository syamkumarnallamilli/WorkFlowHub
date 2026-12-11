package com.workflowhub.backend.project.dto;

import jakarta.validation.constraints.NotNull;

public record AddProjectTeamRequest(

        @NotNull(message = "Team ID is required")
        Long teamId

) {
}