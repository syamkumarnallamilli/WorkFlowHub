package com.workflowhub.backend.organisation.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.dto.OrganizationMemberResponse;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrganizationMemberServiceImpl
        implements OrganizationMemberService {

    private final OrganizationMemberRepository organizationMemberRepository;

    private final OrganizationAuthorizationService
            organizationAuthorizationService;

    public OrganizationMemberServiceImpl(
            OrganizationMemberRepository organizationMemberRepository,
            OrganizationAuthorizationService organizationAuthorizationService
    ) {
        this.organizationMemberRepository =
                organizationMemberRepository;

        this.organizationAuthorizationService =
                organizationAuthorizationService;
    }

    // =========================================================
    // GET ALL ACTIVE MEMBERS
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<OrganizationMemberResponse> getOrganizationMembers(
            Long userId,
            Long organizationId
    ) {

        organizationAuthorizationService
                .requireActiveMembershipForOrganization(
                        userId,
                        organizationId
                );

        List<OrganizationMember> members =
                organizationMemberRepository
                        .findByOrganizationIdAndStatus(
                                organizationId,
                                OrganizationMemberStatus.ACTIVE
                        );

        return members.stream()
                .map(this::buildMemberResponse)
                .toList();
    }

    // =========================================================
    // GET ONE MEMBER
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public OrganizationMemberResponse getOrganizationMember(
            Long userId,
            Long organizationId,
            Long memberUserId
    ) {

        // Requesting user must belong to the organization.
        organizationAuthorizationService
                .requireActiveMembershipForOrganization(
                        userId,
                        organizationId
                );

        OrganizationMember member =
                organizationMemberRepository
                        .findByOrganizationIdAndUserIdAndStatus(
                                organizationId,
                                memberUserId,
                                OrganizationMemberStatus.ACTIVE
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization member not found"
                                )
                        );

        return buildMemberResponse(member);
    }

    // =========================================================
    // UPDATE MEMBER ROLE
    // =========================================================

    @Override
    @Transactional
    public OrganizationMemberResponse updateMemberRole(
            Long userId,
            Long organizationId,
            Long memberUserId,
            String newRole
    ) {

        // -----------------------------------------------------
        // 1. Requesting user must be ORG_ADMIN
        // -----------------------------------------------------

        organizationAuthorizationService
                .requireOrganizationAdminForOrganization(
                        userId,
                        organizationId
                );

        // -----------------------------------------------------
        // 2. Validate requested role
        // -----------------------------------------------------

        OrganizationRole requestedRole;

        try {
            requestedRole =
                    OrganizationRole.valueOf(
                            newRole.trim().toUpperCase()
                    );
        } catch (IllegalArgumentException exception) {
            throw new BusinessException(
                    "INVALID_ORGANIZATION_ROLE",
                    "Invalid organization role"
            );
        }

        // -----------------------------------------------------
        // 3. Find target member
        // -----------------------------------------------------

        OrganizationMember member =
                organizationMemberRepository
                        .findByOrganizationIdAndUserIdAndStatus(
                                organizationId,
                                memberUserId,
                                OrganizationMemberStatus.ACTIVE
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization member not found"
                                )
                        );

        OrganizationRole currentRole =
                member.getRole();

        // -----------------------------------------------------
        // 4. Nothing to change
        // -----------------------------------------------------

        if (currentRole == requestedRole) {
            return buildMemberResponse(member);
        }

        // -----------------------------------------------------
        // 5. Last-admin protection
        // -----------------------------------------------------

        if (currentRole == OrganizationRole.ORG_ADMIN
                && requestedRole != OrganizationRole.ORG_ADMIN) {

            long activeAdminCount =
                    organizationMemberRepository
                            .countByOrganizationIdAndRoleAndStatus(
                                    organizationId,
                                    OrganizationRole.ORG_ADMIN,
                                    OrganizationMemberStatus.ACTIVE
                            );

            if (activeAdminCount <= 1) {
                throw new BusinessException(
                        "LAST_ORGANIZATION_ADMIN",
                        "The organization must have at least one active organization admin"
                );
            }
        }

        // -----------------------------------------------------
        // 6. Update role
        // -----------------------------------------------------

        member.setRole(requestedRole);

        OrganizationMember savedMember =
                organizationMemberRepository.save(member);

        return buildMemberResponse(savedMember);
    }

    // =========================================================
    // REMOVE MEMBER
    // =========================================================

    @Override
    @Transactional
    public void removeMember(
            Long userId,
            Long organizationId,
            Long memberUserId
    ) {

        // -----------------------------------------------------
        // 1. Requesting user must be ORG_ADMIN
        // -----------------------------------------------------

        organizationAuthorizationService
                .requireOrganizationAdminForOrganization(
                        userId,
                        organizationId
                );

        // -----------------------------------------------------
        // 2. Find target member
        // -----------------------------------------------------

        OrganizationMember member =
                organizationMemberRepository
                        .findByOrganizationIdAndUserIdAndStatus(
                                organizationId,
                                memberUserId,
                                OrganizationMemberStatus.ACTIVE
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization member not found"
                                )
                        );

        // -----------------------------------------------------
        // 3. Prevent removing the last ORG_ADMIN
        // -----------------------------------------------------

        if (member.getRole() == OrganizationRole.ORG_ADMIN) {

            long activeAdminCount =
                    organizationMemberRepository
                            .countByOrganizationIdAndRoleAndStatus(
                                    organizationId,
                                    OrganizationRole.ORG_ADMIN,
                                    OrganizationMemberStatus.ACTIVE
                            );

            if (activeAdminCount <= 1) {
                throw new BusinessException(
                        "LAST_ORGANIZATION_ADMIN",
                        "The last organization admin cannot be removed"
                );
            }
        }

        // -----------------------------------------------------
        // 4. Soft-remove membership
        // -----------------------------------------------------

        member.setStatus(
                OrganizationMemberStatus.REMOVED
        );

        organizationMemberRepository.save(member);
    }

    // =========================================================
    // ENTITY → DTO
    // =========================================================

    private OrganizationMemberResponse buildMemberResponse(
            OrganizationMember member
    ) {

        return new OrganizationMemberResponse(
                member.getUser().getId(),
                member.getUser().getFirstName(),
                member.getUser().getLastName(),
                member.getUser().getEmail(),
                member.getRole().name(),
                member.getStatus().name(),
                member.getJoinedAt()
        );
    }
}