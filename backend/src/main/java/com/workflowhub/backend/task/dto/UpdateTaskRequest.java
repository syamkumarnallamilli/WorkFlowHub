package com.workflowhub.backend.task.dto;

import com.workflowhub.backend.task.entity.TaskPriority;
import com.workflowhub.backend.task.entity.TaskStatus;

import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTaskRequest(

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

        TaskStatus status,

        TaskPriority priority,

        LocalDate dueDate,

        /*
         * Optional optimistic-locking token.
         *
         * Send the "version" received in the last TaskResponse.
         * If it no longer matches, the update is rejected with
         * HTTP 409 TASK_VERSION_CONFLICT instead of silently
         * overwriting another user's change.
         * Omitting it keeps the previous last-write-wins behaviour.
         */
        Long version

) {
}