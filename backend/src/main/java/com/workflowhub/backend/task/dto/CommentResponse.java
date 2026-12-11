package com.workflowhub.backend.task.dto;

import java.time.LocalDateTime;

public record CommentResponse(
        Long id,
        Long taskId,
        Long userId,
        String authorName,
        String content,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
