package com.workflowhub.backend.organisation.repository;

import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.entity.OrganizationRole;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationMemberRepository
        extends JpaRepository<OrganizationMember, Long> {

    /**
     * Finds a user's membership in a specific organization.
     *
     * Used for organization-context validation.
     */
    Optional<OrganizationMember> findByUserIdAndOrganizationId(
            Long userId,
            Long organizationId
    );

    /**
     * Finds a user's membership in a specific organization.
     *
     * Same relationship as above, but organization-first ordering.
     *
     * This is used by AuthService.selectOrganization().
     */
    Optional<OrganizationMember> findByOrganizationIdAndUserId(
            Long organizationId,
            Long userId
    );

    /**
     * Returns all organization memberships belonging to a user.
     *
     * Used during:
     * - login
     * - organization selection
     * - refresh
     */
    List<OrganizationMember> findAllByUserId(
            Long userId
    );

    /**
     * Returns memberships of a user having the given status.
     *
     * Useful for loading only ACTIVE memberships.
     */
    List<OrganizationMember> findByUserIdAndStatus(
            Long userId,
            OrganizationMemberStatus status
    );

    /**
     * Returns all members belonging to an organization
     * with the requested membership status.
     */
    List<OrganizationMember> findByOrganizationIdAndStatus(
            Long organizationId,
            OrganizationMemberStatus status
    );

    /**
     * Checks whether a user already has a membership
     * in an organization.
     */
    boolean existsByOrganizationIdAndUserId(
            Long organizationId,
            Long userId
    );

    Optional<OrganizationMember>
findByOrganizationIdAndUserIdAndStatus(
        Long organizationId,
        Long userId,
        OrganizationMemberStatus status
);

long countByOrganizationIdAndRoleAndStatus(
        Long organizationId,
        OrganizationRole role,
        OrganizationMemberStatus status
);
}