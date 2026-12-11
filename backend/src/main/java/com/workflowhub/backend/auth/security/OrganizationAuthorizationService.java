package com.workflowhub.backend.auth.security;

import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

@Service
public class OrganizationAuthorizationService {

    private final SecurityContextService securityContextService;

    private final OrganizationMemberRepository organizationMemberRepository;

    public OrganizationAuthorizationService(
            SecurityContextService securityContextService,
            OrganizationMemberRepository organizationMemberRepository
    ) {
        this.securityContextService = securityContextService;
        this.organizationMemberRepository = organizationMemberRepository;
    }

    // =========================================================
    // CURRENT ORGANIZATION
    // =========================================================

    /**
     * Requires the current user to have an ACTIVE membership
     * in the organization currently stored in the JWT context.
     */
    public OrganizationMember requireActiveMembership() {

        Long userId =
                securityContextService.getCurrentUserId();

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        if (organizationId == null) {

            throw new AccessDeniedException(
                    "Organization context is required"
            );
        }

        return requireActiveMembershipForOrganization(
                userId,
                organizationId
        );
    }

    // =========================================================
    // SPECIFIC ORGANIZATION
    // =========================================================

    /**
     * Requires a specific user to have an ACTIVE membership
     * in a specific organization.
     */
    public OrganizationMember requireActiveMembershipForOrganization(
            Long userId,
            Long organizationId
    ) {

        if (userId == null) {

            throw new AccessDeniedException(
                    "User context is required"
            );
        }

        if (organizationId == null) {

            throw new AccessDeniedException(
                    "Organization ID is required"
            );
        }

        OrganizationMember membership =
                organizationMemberRepository
                        .findByUserIdAndOrganizationId(
                                userId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new AccessDeniedException(
                                        "You do not have access to this organization"
                                )
                        );

        if (membership.getStatus()
                != OrganizationMemberStatus.ACTIVE) {

            throw new AccessDeniedException(
                    "Your organization membership is not active"
            );
        }

        return membership;
    }

    // =========================================================
    // ORGANIZATION ADMIN
    // =========================================================

    /**
     * Requires the current user to be an ORG_ADMIN
     * in the current organization.
     */
    public void requireOrganizationAdmin() {

        OrganizationMember membership =
                requireActiveMembership();

        requireOrganizationAdmin(membership);
    }

    /**
     * Requires the supplied membership to have
     * ORG_ADMIN role.
     */
    public void requireOrganizationAdmin(
            OrganizationMember membership
    ) {

        if (membership == null) {

            throw new AccessDeniedException(
                    "Organization membership is required"
            );
        }

        if (membership.getRole()
                != OrganizationRole.ORG_ADMIN) {

            throw new AccessDeniedException(
                    "Organization admin permission is required"
            );
        }
    }

    /**
     * Requires ORG_ADMIN permission for a specific organization.
     */
    public OrganizationMember requireOrganizationAdminForOrganization(
            Long userId,
            Long organizationId
    ) {

        OrganizationMember membership =
                requireActiveMembershipForOrganization(
                        userId,
                        organizationId
                );

        requireOrganizationAdmin(membership);

        return membership;
    }

    // =========================================================
    // MANAGER
    // =========================================================

    /**
     * Requires the current user to be a MANAGER
     * in the current organization.
     */
    public void requireManager() {

        OrganizationMember membership =
                requireActiveMembership();

        if (membership.getRole()
                != OrganizationRole.MANAGER) {

            throw new AccessDeniedException(
                    "Manager permission is required"
            );
        }
    }

    // =========================================================
    // MANAGER OR ADMIN
    // =========================================================

    /**
     * Requires the current user to be either:
     *
     * ORG_ADMIN
     * or
     * MANAGER
     */
    public void requireManagerOrAdmin() {

        OrganizationMember membership =
                requireActiveMembership();

        OrganizationRole role =
                membership.getRole();

        if (role != OrganizationRole.ORG_ADMIN
                && role != OrganizationRole.MANAGER) {

            throw new AccessDeniedException(
                    "Manager or organization admin permission is required"
            );
        }
    }

    // =========================================================
    // BOOLEAN CHECKS
    // =========================================================

    /**
     * Returns true if the current user has an ACTIVE
     * membership in the current organization.
     */
    public boolean isActiveMember() {

        Long userId =
                securityContextService.getCurrentUserId();

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        if (userId == null || organizationId == null) {
            return false;
        }

        return organizationMemberRepository
                .findByUserIdAndOrganizationId(
                        userId,
                        organizationId
                )
                .map(member ->
                        member.getStatus()
                                == OrganizationMemberStatus.ACTIVE
                )
                .orElse(false);
    }

    /**
     * Returns true if the current user is an ORG_ADMIN
     * in the current organization.
     */
    public boolean isOrganizationAdmin() {

        return getCurrentActiveRole()
                == OrganizationRole.ORG_ADMIN;
    }

    /**
     * Returns true if the current user is a MANAGER
     * in the current organization.
     */
    public boolean isManager() {

        return getCurrentActiveRole()
                == OrganizationRole.MANAGER;
    }

    /**
     * Returns the current user's active organization role.
     */
    public OrganizationRole getCurrentActiveRole() {

        return requireActiveMembership()
                .getRole();
    }
}