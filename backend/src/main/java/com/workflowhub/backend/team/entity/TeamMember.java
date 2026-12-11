package com.workflowhub.backend.team.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.team.entity.Team;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "team_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_team_members_team_user",
                        columnNames = {
                                "team_id",
                                "user_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_team_members_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_team_members_team_status",
                        columnList = "team_id, status"
                )
        }
)
public class TeamMember extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "team_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_team_members_team"
            )
    )
    private Team team;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_team_members_user"
            )
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TeamMemberStatus status;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    protected TeamMember() {
    }

    public TeamMember(
            Team team,
            User user,
            TeamMemberStatus status,
            LocalDateTime joinedAt
    ) {
        this.team = team;
        this.user = user;
        this.status = status;
        this.joinedAt = joinedAt;
    }

    public Long getId() {
        return id;
    }

    public Team getTeam() {
        return team;
    }

    public User getUser() {
        return user;
    }

    public TeamMemberStatus getStatus() {
        return status;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    public void setStatus(TeamMemberStatus status) {
        this.status = status;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}