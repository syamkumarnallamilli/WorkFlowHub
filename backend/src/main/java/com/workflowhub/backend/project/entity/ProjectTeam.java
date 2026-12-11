package com.workflowhub.backend.project.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.project.entity.Project;
import com.workflowhub.backend.team.entity.Team;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "project_teams",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_teams_project_team",
                        columnNames = {
                                "project_id",
                                "team_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_project_teams_team",
                        columnList = "team_id"
                ),
                @Index(
                        name = "idx_project_teams_project",
                        columnList = "project_id"
                )
        }
)
public class ProjectTeam extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "project_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_project_teams_project"
            )
    )
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "team_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_project_teams_team"
            )
    )
    private Team team;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    protected ProjectTeam() {
    }

    public ProjectTeam(
            Project project,
            Team team,
            LocalDateTime joinedAt
    ) {
        this.project = project;
        this.team = team;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public Team getTeam() {
        return team;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}