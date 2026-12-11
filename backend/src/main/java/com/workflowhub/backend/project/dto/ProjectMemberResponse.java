package com.workflowhub.backend.project.dto;

import java.time.LocalDateTime;

public record ProjectMemberResponse(
        Long projectMemberId,
        Long projectId,
        Long userId,
        String username,
        String firstName,
        String lastName,
        String email,
        LocalDateTime joinedAt
) {
}