package com.workflowhub.backend.project.dto;

import com.workflowhub.backend.project.entity.ProjectStatus;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProjectRequest(

        @Size(
                max = 150,
                message = "Project name must not exceed 150 characters"
        )
        String name,

        @Size(
                max = 5000,
                message = "Description must not exceed 5000 characters"
        )
        String description,

        ProjectStatus status,

        LocalDate startDate,

        LocalDate dueDate
) {
}