package com.workflowhub.backend.organisation.invitation.dto;

import com.workflowhub.backend.organisation.entity.OrganizationRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateInvitationRequest(

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email address")
        String email,

        @NotNull(message = "Role is required")
        OrganizationRole role
) {
}