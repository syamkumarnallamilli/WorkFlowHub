package com.workflowhub.backend.organisation.invitation.repository;

import com.workflowhub.backend.organisation.invitation.entity.OrganizationInvitation;
import com.workflowhub.backend.organisation.invitation.entity.OrganizationInvitationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganizationInvitationRepository
        extends JpaRepository<OrganizationInvitation, Long> {

    Optional<OrganizationInvitation>
    findByTokenHash(String tokenHash);

    List<OrganizationInvitation>
    findByOrganizationIdAndStatus(
            Long organizationId,
            OrganizationInvitationStatus status
    );

    List<OrganizationInvitation>
    findByEmailAndStatus(
            String email,
            OrganizationInvitationStatus status
    );

    boolean existsByOrganizationIdAndEmailAndStatus(
            Long organizationId,
            String email,
            OrganizationInvitationStatus status
    );
}