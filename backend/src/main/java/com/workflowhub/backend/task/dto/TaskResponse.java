package com.workflowhub.backend.task.dto;

import com.workflowhub.backend.task.entity.TaskPriority;
import com.workflowhub.backend.task.entity.TaskStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record TaskResponse(

        Long id,

        Long projectId,

        Long organizationId,

        Long createdBy,

        Long assignedToUserId,

        String title,

        String description,

        TaskStatus status,

        TaskPriority priority,

        LocalDate dueDate,

        Long version,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {
}