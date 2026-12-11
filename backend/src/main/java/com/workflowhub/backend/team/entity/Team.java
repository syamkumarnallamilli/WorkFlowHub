package com.workflowhub.backend.team.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

@Entity
@Table(
        name = "teams",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_teams_organization_name",
                        columnNames = {
                                "organization_id",
                                "name"
                        }
                ),
                @UniqueConstraint(
                        name = "uk_teams_organization_key",
                        columnNames = {
                                "organization_id",
                                "team_key"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_teams_organization_status",
                        columnList = "organization_id, status"
                )
        }
)
public class Team extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "organization_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_teams_organization"
            )
    )
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_teams_created_by"
            )
    )
    private User createdBy;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(
            name = "team_key",
            nullable = false,
            length = 50
    )
    private String key;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TeamStatus status;

    protected Team() {
    }

    public Team(
            Organization organization,
            User createdBy,
            String name,
            String key,
            String description,
            TeamStatus status
    ) {
        this.organization = organization;
        this.createdBy = createdBy;
        this.name = name;
        this.key = key;
        this.description = description;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public String getName() {
        return name;
    }

    public String getKey() {
        return key;
    }

    public String getDescription() {
        return description;
    }

    public TeamStatus getStatus() {
        return status;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(TeamStatus status) {
        this.status = status;
    }
}