package com.workflowhub.backend.organisation.invitation.dto;

import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.invitation.entity.OrganizationInvitationStatus;

import java.time.LocalDateTime;

public record InvitationResponse(
        Long id,
        Long organizationId,
        String organizationName,
        String email,
        OrganizationRole role,
        OrganizationInvitationStatus status,
        LocalDateTime expiresAt,
        LocalDateTime acceptedAt
) {
}