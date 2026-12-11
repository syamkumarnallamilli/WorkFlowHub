package com.workflowhub.backend.project.dto;

import com.workflowhub.backend.project.entity.ProjectStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProjectResponse(

        Long id,

        Long organizationId,

        String name,

        String description,

        ProjectStatus status,

        Long createdBy,

        LocalDate startDate,

        LocalDate dueDate,

        LocalDateTime createdAt,

        LocalDateTime updatedAt
) {
}