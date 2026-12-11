package com.workflowhub.backend.auth.security;

import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class SecurityContextService {

    private final OrganizationMemberRepository organizationMemberRepository;

    public SecurityContextService(
            OrganizationMemberRepository organizationMemberRepository
    ) {
        this.organizationMemberRepository =
                organizationMemberRepository;
    }

    /**
     * Returns the currently authenticated user's ID.
     */
    public Long getCurrentUserId() {

        Authentication authentication =
                getAuthentication();

        Object principal =
                authentication.getPrincipal();

        if (!(principal instanceof Long userId)) {
            throw new IllegalStateException(
                    "Authenticated user ID is unavailable"
            );
        }

        return userId;
    }

    /**
     * Returns the organization ID carried by the
     * organization-context access token.
     *
     * Returns null for an identity-only token.
     */
    public Long getCurrentOrganizationId() {

        Authentication authentication =
                getAuthentication();

        Object details =
                authentication.getDetails();

        if (!(details instanceof JwtAuthenticationDetails jwtDetails)) {
            return null;
        }

        return jwtDetails.getOrganizationId();
    }

    /**
     * Returns the organization role from the current JWT context.
     *
     * Returns null when there is no organization context.
     */
    public OrganizationRole getCurrentOrganizationRole() {

        Authentication authentication =
                getAuthentication();

        Object details =
                authentication.getDetails();

        if (!(details instanceof JwtAuthenticationDetails jwtDetails)) {
            return null;
        }

        return jwtDetails.getOrganizationRole();
    }

    /**
     * Returns true when the current request has
     * an organization context.
     */
    public boolean hasOrganizationContext() {

        return getCurrentOrganizationId() != null;
    }

    /**
     * Loads and validates the current user's active
     * organization membership.
     *
     * This is the tenant-isolation check.
     */
    public OrganizationMember getCurrentOrganizationMembership() {

        Long userId =
                getCurrentUserId();

        Long organizationId =
                getCurrentOrganizationId();

        if (organizationId == null) {

            throw new IllegalStateException(
                    "Organization context is required"
            );
        }

        OrganizationMember membership =
                organizationMemberRepository
                        .findByUserIdAndOrganizationId(
                                userId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "User is not a member of this organization"
                                )
                        );

        if (membership.getStatus()
                != OrganizationMemberStatus.ACTIVE) {

            throw new IllegalStateException(
                    "Organization membership is not active"
            );
        }

        return membership;
    }

    /**
     * Requires an active organization membership.
     */
    public OrganizationMember requireOrganizationMembership() {

        return getCurrentOrganizationMembership();
    }

    /**
     * Checks whether the current user is an organization admin.
     */
    public boolean isOrganizationAdmin() {

        return getCurrentOrganizationMembership()
                .getRole() == OrganizationRole.ORG_ADMIN;
    }

    /**
     * Checks whether the current user is a manager.
     */
    public boolean isManager() {

        return getCurrentOrganizationMembership()
                .getRole() == OrganizationRole.MANAGER;
    }

    /**
     * Checks whether the current user is a member.
     */
    public boolean isMember() {

        return getCurrentOrganizationMembership()
                .getRole() == OrganizationRole.MEMBER;
    }

    /**
     * Gets Spring Security's current Authentication object.
     */
    private Authentication getAuthentication() {

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new IllegalStateException(
                    "Authentication is required"
            );
        }

        return authentication;
    }
}