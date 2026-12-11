


package com.workflowhub.backend.organisation.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "organization_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_members_organization_user",
                        columnNames = {
                                "organization_id",
                                "user_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_members_user",
                        columnList = "user_id"
                )
        }
)
public class OrganizationMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "organization_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_members_organization"
            )
    )
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_members_user"
            )
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OrganizationRole role;
@Enumerated(EnumType.STRING)
@Column(nullable = false, length = 30)
private OrganizationMemberStatus status;
    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    protected OrganizationMember() {
    }
public void setStatus(OrganizationMemberStatus status) {
    this.status = status;
}
    public OrganizationMember(
            Organization organization,
                    User user,
                                    OrganizationMemberStatus status,

            OrganizationRole role,
            LocalDateTime joinedAt
    ) {
        this.organization = organization;
        this.user = user;
        this.status = status;
        this.role = role;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
            return organization;
    }
    

    public User getUser() {
        return user;
    }

    public OrganizationRole getRole() {
        return role;
    }

    public OrganizationMemberStatus getStatus() {
        return status;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setRole(OrganizationRole role) {
        this.role = role;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}