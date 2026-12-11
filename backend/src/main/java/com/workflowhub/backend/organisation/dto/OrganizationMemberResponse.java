package com.workflowhub.backend.organisation.dto;

import java.time.LocalDateTime;

public record OrganizationMemberResponse(
        Long userId,
        String firstName,
        String lastName,
        String email,
        String role,
        String status,
        LocalDateTime joinedAt
) {
}