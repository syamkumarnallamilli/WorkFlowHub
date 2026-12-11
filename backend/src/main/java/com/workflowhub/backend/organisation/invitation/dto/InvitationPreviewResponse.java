package com.workflowhub.backend.organisation.invitation.dto;

import com.workflowhub.backend.organisation.entity.OrganizationRole;

import java.time.LocalDateTime;

public record InvitationPreviewResponse(
        String organizationName,
        String email,
        OrganizationRole role,
        boolean expired
) {
}