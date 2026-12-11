package com.workflowhub.backend.team.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTeamRequest(

        @NotBlank(message = "Team name is required")
        @Size(
                max = 150,
                message = "Team name must not exceed 150 characters"
        )
        String name,

        @NotBlank(message = "Team key is required")
        @Size(
                max = 50,
                message = "Team key must not exceed 50 characters"
        )
        String key,

        @Size(
                max = 5000,
                message = "Team description must not exceed 5000 characters"
        )
        String description
) {
}