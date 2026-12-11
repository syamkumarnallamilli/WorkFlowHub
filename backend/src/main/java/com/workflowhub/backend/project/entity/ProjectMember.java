package com.workflowhub.backend.project.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "project_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_project_members_project_user",
                        columnNames = {
                                "project_id",
                                "user_id"
                        }
                )
        },
        indexes = {
                @Index(
                        name = "idx_project_members_user",
                        columnList = "user_id"
                )
        }
)
public class ProjectMember extends BaseEntity {

    /*
     * Primary key of the project_members table.
     *
     * This identifies one project membership record.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Project to which the user is assigned.
     *
     * Many project-membership records can belong
     * to one project.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "project_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_project_members_project"
            )
    )
    private Project project;

    /*
     * User assigned to this project.
     *
     * The same user can participate in multiple projects.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_project_members_user"
            )
    )
    private User user;

    /*
     * Business timestamp representing when
     * the user joined the project.
     */
    @Column(
            name = "joined_at",
            nullable = false
    )
    private LocalDateTime joinedAt;

    /*
     * Required by JPA/Hibernate.
     */
    protected ProjectMember() {
    }

    /*
     * Constructor used by our application.
     */
    public ProjectMember(
            Project project,
            User user,
            LocalDateTime joinedAt
    ) {
        this.project = project;
        this.user = user;
        this.joinedAt = joinedAt;
    }

    // -------------------------
    // Getters
    // -------------------------

    public Long getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getJoinedAt() {
        return joinedAt;
    }

    // -------------------------
    // Setters
    // -------------------------

    public void setProject(Project project) {
        this.project = project;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setJoinedAt(LocalDateTime joinedAt) {
        this.joinedAt = joinedAt;
    }
}