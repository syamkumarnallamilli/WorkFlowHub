package com.workflowhub.backend.auth.security;

import com.workflowhub.backend.organisation.entity.OrganizationRole;

public class JwtAuthenticationDetails {

    private final Long userId;

    private final Long organizationId;

    private final OrganizationRole organizationRole;

    public JwtAuthenticationDetails(
            Long userId,
            Long organizationId,
            OrganizationRole organizationRole
    ) {
        this.userId = userId;
        this.organizationId = organizationId;
        this.organizationRole = organizationRole;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public OrganizationRole getOrganizationRole() {
        return organizationRole;
    }
}