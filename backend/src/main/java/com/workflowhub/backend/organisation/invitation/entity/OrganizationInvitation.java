package com.workflowhub.backend.organisation.invitation.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "organization_invitations",
        indexes = {
                @Index(
                        name = "idx_org_invitation_email",
                        columnList = "email"
                ),
                @Index(
                        name = "idx_org_invitation_token_hash",
                        columnList = "token_hash",
                        unique = true
                ),
                @Index(
                        name = "idx_org_invitation_organization_status",
                        columnList = "organization_id,status"
                )
        }
)
public class OrganizationInvitation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "organization_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_invitation_organization"
            )
    )
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "invited_by_user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_invitation_invited_by_user"
            )
    )
    private User invitedBy;

    /*
     * The email is the identity target of the invitation.
     * It remains available even when the recipient does not
     * yet have a WorkFlowHub account.
     */
    @Column(nullable = false, length = 255)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrganizationRole role;

    /*
     * Never store the raw invitation token.
     * Store only its SHA-256 hash.
     */
    @Column(
            name = "token_hash",
            nullable = false,
            length = 64,
            unique = true
    )
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrganizationInvitationStatus status;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "accepted_at")
    private LocalDateTime acceptedAt;

    @Column(name = "rejected_at")
    private LocalDateTime rejectedAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    protected OrganizationInvitation() {
    }

    public OrganizationInvitation(
            Organization organization,
            User invitedBy,
            String email,
            OrganizationRole role,
            String tokenHash,
            LocalDateTime expiresAt
    ) {
        this.organization = organization;
        this.invitedBy = invitedBy;
        this.email = email;
        this.role = role;
        this.tokenHash = tokenHash;
        this.status = OrganizationInvitationStatus.PENDING;
        this.expiresAt = expiresAt;
    }

    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public User getInvitedBy() {
        return invitedBy;
    }

    public String getEmail() {
        return email;
    }

    public OrganizationRole getRole() {
        return role;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public OrganizationInvitationStatus getStatus() {
        return status;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getAcceptedAt() {
        return acceptedAt;
    }

    public LocalDateTime getRejectedAt() {
        return rejectedAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setStatus(OrganizationInvitationStatus status) {
        this.status = status;
    }

    public void setAcceptedAt(LocalDateTime acceptedAt) {
        this.acceptedAt = acceptedAt;
    }

    public void setRejectedAt(LocalDateTime rejectedAt) {
        this.rejectedAt = rejectedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }
}