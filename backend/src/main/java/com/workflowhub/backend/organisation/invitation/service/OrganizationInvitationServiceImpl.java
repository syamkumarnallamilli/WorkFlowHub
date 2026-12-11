package com.workflowhub.backend.organisation.invitation.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.common.email.EmailService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.invitation.dto.CreateInvitationRequest;
import com.workflowhub.backend.organisation.invitation.dto.InvitationPreviewResponse;
import com.workflowhub.backend.organisation.invitation.dto.InvitationResponse;
import com.workflowhub.backend.organisation.invitation.entity.OrganizationInvitation;
import com.workflowhub.backend.organisation.invitation.entity.OrganizationInvitationStatus;
import com.workflowhub.backend.organisation.invitation.repository.OrganizationInvitationRepository;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import com.workflowhub.backend.organisation.repository.OrganizationRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class OrganizationInvitationServiceImpl
        implements OrganizationInvitationService {

    private static final int INVITATION_EXPIRY_DAYS = 7;

    private final OrganizationInvitationRepository invitationRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final OrganizationAuthorizationService authorizationService;
    private final InvitationTokenService tokenService;
    private final EmailService emailService;

    public OrganizationInvitationServiceImpl(
            OrganizationInvitationRepository invitationRepository,
            OrganizationRepository organizationRepository,
            OrganizationMemberRepository memberRepository,
            UserRepository userRepository,
            OrganizationAuthorizationService authorizationService,
            InvitationTokenService tokenService,
            EmailService emailService
    ) {
        this.invitationRepository = invitationRepository;
        this.organizationRepository = organizationRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.authorizationService = authorizationService;
        this.tokenService = tokenService;
        this.emailService = emailService;
    }

    @Override
    @Transactional
    public InvitationResponse createInvitation(
            Long inviterUserId,
            Long organizationId,
            CreateInvitationRequest request
    ) {

        OrganizationMember inviter =
                authorizationService
                        .requireActiveMembershipForOrganization(
                                inviterUserId,
                                organizationId
                        );

        validateInvitationPermission(
                inviter.getRole(),
                request.role()
        );

        String email =
                normalizeEmail(request.email());

        Organization organization =
                organizationRepository
                        .findById(organizationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization not found"
                                )
                        );

        if (organization.getStatus() == null
        || !"ACTIVE".equalsIgnoreCase(
                organization.getStatus()
        )) {

    throw new BusinessException(
            "ORGANIZATION_NOT_ACTIVE",
            "Organization is not active"
    );
}

        /*
         * If the user already belongs to this organization,
         * don't create an invitation.
         */
        User existingUser =
                userRepository
                        .findByEmail(email)
                        .orElse(null);

        if (existingUser != null) {

            OrganizationMember existingMembership =
                    memberRepository
                            .findByOrganizationIdAndUserId(
                                    organizationId,
                                    existingUser.getId()
                            )
                            .orElse(null);

            if (existingMembership != null
                    && existingMembership.getStatus()
                    == OrganizationMemberStatus.ACTIVE) {

                throw new BusinessException(
                        "USER_ALREADY_ORGANIZATION_MEMBER",
                        "User is already an active member of this organization"
                );
            }
        }

        /*
         * Prevent duplicate pending invitations.
         */
        boolean duplicateInvitation =
                invitationRepository
                        .existsByOrganizationIdAndEmailAndStatus(
                                organizationId,
                                email,
                                OrganizationInvitationStatus.PENDING
                        );

        if (duplicateInvitation) {

            throw new BusinessException(
                    "INVITATION_ALREADY_EXISTS",
                    "A pending invitation already exists for this email"
            );
        }

        String rawToken =
                tokenService.generateToken();

        String tokenHash =
                tokenService.hashToken(rawToken);

        LocalDateTime expiresAt =
                LocalDateTime.now()
                        .plusDays(INVITATION_EXPIRY_DAYS);

        OrganizationInvitation invitation =
                new OrganizationInvitation(
                        organization,
                        inviter.getUser(),
                        email,
                        request.role(),
                        tokenHash,
                        expiresAt
                );

        invitation =
                invitationRepository.save(invitation);

        String invitationLink =
                "http://localhost:3000/invitations/"
                        + rawToken;

        emailService.sendOrganizationInvitation(
                email,
                organization.getName(),
                request.role().name(),
                invitationLink
        );

        return mapToResponse(invitation);
    }

    @Override
    @Transactional
    public List<InvitationResponse> getOrganizationInvitations(
            Long userId,
            Long organizationId
    ) {

        authorizationService
                .requireActiveMembershipForOrganization(
                        userId,
                        organizationId
                );

        return invitationRepository
                .findByOrganizationIdAndStatus(
                        organizationId,
                        OrganizationInvitationStatus.PENDING
                )
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public InvitationPreviewResponse previewInvitation(
            String token
    ) {

        OrganizationInvitation invitation =
                findPendingInvitation(token);

        boolean expired =
                invitation.getExpiresAt()
                        .isBefore(LocalDateTime.now());

        if (expired) {
            invitation.setStatus(
                    OrganizationInvitationStatus.EXPIRED
            );

            invitationRepository.save(invitation);
        }

        return new InvitationPreviewResponse(
                invitation.getOrganization().getName(),
                invitation.getEmail(),
                invitation.getRole(),
                expired
        );
    }

    @Override
    @Transactional
    public void acceptInvitation(
            Long userId,
            String token
    ) {

        OrganizationInvitation invitation =
                findPendingInvitation(token);

        validateInvitationForAction(invitation);

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        /*
         * Critical security check.
         *
         * The authenticated user's email must match
         * the email to which the invitation was sent.
         */
        if (!normalizeEmail(user.getEmail())
                .equals(invitation.getEmail())) {

            throw new AccessDeniedException(
                    "This invitation was sent to a different email address"
            );
        }

        if (!user.isEmailVerified()) {

            throw new BusinessException(
                    "EMAIL_NOT_VERIFIED",
                    "Verify your email before accepting the invitation"
            );
        }

        Long organizationId =
                invitation.getOrganization().getId();

        OrganizationMember existingMembership =
                memberRepository
                        .findByOrganizationIdAndUserId(
                                organizationId,
                                user.getId()
                        )
                        .orElse(null);

        if (existingMembership != null) {

            if (existingMembership.getStatus()
                    == OrganizationMemberStatus.ACTIVE) {

                throw new BusinessException(
                        "USER_ALREADY_ORGANIZATION_MEMBER",
                        "User is already an active member of this organization"
                );
            }

            /*
             * Rejoin an organization after being removed.
             */
            existingMembership.setStatus(
                    OrganizationMemberStatus.ACTIVE
            );

            existingMembership.setRole(
                    invitation.getRole()
            );

            existingMembership.setJoinedAt(
                    LocalDateTime.now()
            );

            memberRepository.save(existingMembership);

        } else {

            OrganizationMember membership =
                    new OrganizationMember(
                            invitation.getOrganization(),
                            user,
                            OrganizationMemberStatus.ACTIVE,
                            invitation.getRole(),
                            LocalDateTime.now()
                    );

            memberRepository.save(membership);
        }

        invitation.setStatus(
                OrganizationInvitationStatus.ACCEPTED
        );

        invitation.setAcceptedAt(
                LocalDateTime.now()
        );

        invitationRepository.save(invitation);
    }

    @Override
    @Transactional
    public void rejectInvitation(
            Long userId,
            String token
    ) {

        OrganizationInvitation invitation =
                findPendingInvitation(token);

        validateInvitationForAction(invitation);

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        if (!normalizeEmail(user.getEmail())
                .equals(invitation.getEmail())) {

            throw new AccessDeniedException(
                    "This invitation was sent to a different email address"
            );
        }

        invitation.setStatus(
                OrganizationInvitationStatus.REJECTED
        );

        invitation.setRejectedAt(
                LocalDateTime.now()
        );

        invitationRepository.save(invitation);
    }

    @Override
    @Transactional
    public void revokeInvitation(
            Long userId,
            Long organizationId,
            Long invitationId
    ) {

        OrganizationMember membership =
                authorizationService
                        .requireActiveMembershipForOrganization(
                                userId,
                                organizationId
                        );

        if (membership.getRole()
                != OrganizationRole.ORG_ADMIN) {

            throw new AccessDeniedException(
                    "Organization admin permission is required"
            );
        }

        OrganizationInvitation invitation =
                invitationRepository
                        .findById(invitationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Invitation not found"
                                )
                        );

        if (!invitation.getOrganization()
                .getId()
                .equals(organizationId)) {

            throw new AccessDeniedException(
                    "Invitation does not belong to this organization"
            );
        }

        if (invitation.getStatus()
                != OrganizationInvitationStatus.PENDING) {

            throw new BusinessException(
                    "INVITATION_NOT_PENDING",
                    "Only pending invitations can be revoked"
            );
        }

        invitation.setStatus(
                OrganizationInvitationStatus.REVOKED
        );

        invitation.setRevokedAt(
                LocalDateTime.now()
        );

        invitationRepository.save(invitation);
    }

    private OrganizationInvitation findPendingInvitation(
            String token
    ) {

        if (token == null || token.isBlank()) {

            throw new BusinessException(
                    "INVALID_INVITATION_TOKEN",
                    "Invitation token is invalid"
            );
        }

        String tokenHash =
                tokenService.hashToken(token);

        return invitationRepository
                .findByTokenHash(tokenHash)
                .orElseThrow(() ->
                        new BusinessException(
                                "INVALID_INVITATION_TOKEN",
                                "Invitation token is invalid"
                        )
                );
    }

    private void validateInvitationForAction(
            OrganizationInvitation invitation
    ) {

        if (invitation.getStatus()
                != OrganizationInvitationStatus.PENDING) {

            throw new BusinessException(
                    "INVITATION_NOT_PENDING",
                    "Invitation is no longer pending"
            );
        }

        if (invitation.getExpiresAt()
                .isBefore(LocalDateTime.now())) {

            invitation.setStatus(
                    OrganizationInvitationStatus.EXPIRED
            );

            invitationRepository.save(invitation);

            throw new BusinessException(
                    "INVITATION_EXPIRED",
                    "Invitation has expired"
            );
        }
    }

    private void validateInvitationPermission(
            OrganizationRole inviterRole,
            OrganizationRole invitedRole
    ) {

        if (invitedRole == OrganizationRole.ORG_ADMIN) {

            throw new BusinessException(
                    "INVALID_INVITATION_ROLE",
                    "Organization admin cannot be assigned through an invitation"
            );
        }

        if (inviterRole == OrganizationRole.ORG_ADMIN) {
            return;
        }

        if (inviterRole == OrganizationRole.MANAGER
                && invitedRole == OrganizationRole.MEMBER) {
            return;
        }

        throw new AccessDeniedException(
                "You do not have permission to invite this role"
        );
    }

    private String normalizeEmail(String email) {

        return email
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    private InvitationResponse mapToResponse(
            OrganizationInvitation invitation
    ) {

        return new InvitationResponse(
                invitation.getId(),
                invitation.getOrganization().getId(),
                invitation.getOrganization().getName(),
                invitation.getEmail(),
                invitation.getRole(),
                invitation.getStatus(),
                invitation.getExpiresAt(),
                invitation.getAcceptedAt()
        );
    }
}