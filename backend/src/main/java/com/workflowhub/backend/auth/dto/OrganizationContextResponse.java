package com.workflowhub.backend.auth.dto;

public record OrganizationContextResponse(

        Long organizationId,

        String organizationName,

        String organizationSlug,

        String role
) {
}