package com.workflowhub.backend.team.dto;

import jakarta.validation.constraints.Size;

public record UpdateTeamRequest(

        @Size(
                max = 150,
                message = "Team name must not exceed 150 characters"
        )
        String name,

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