package com.workflowhub.backend.team.dto;

import com.workflowhub.backend.team.entity.TeamStatus;

import java.time.LocalDateTime;

public record TeamResponse(

        Long id,

        Long organizationId,

        Long createdBy,

        String name,

        String key,

        String description,

        TeamStatus status,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}