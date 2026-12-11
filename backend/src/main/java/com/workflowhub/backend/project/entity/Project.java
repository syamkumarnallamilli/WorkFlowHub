package com.workflowhub.backend.project.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.user.entity.User;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "projects",
        indexes = {
                @Index(
                        name = "idx_projects_organization_status",
                        columnList = "organization_id, status"
                )
        }
)
public class Project extends BaseEntity {

    /*
     * Primary key of the project.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Organization that owns this project.
     *
     * Many projects can belong to one organization.
     *
     * This relationship is important for tenant isolation.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "organization_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_projects_organization"
            )
    )
    private Organization organization;

    /*
     * User who created the project.
     *
     * This is server-controlled.
     * The client should NOT send createdBy.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_projects_created_by"
            )
    )
    private User createdBy;

    /*
     * Name of the project.
     */
    @Column(
            nullable = false,
            length = 150
    )
    private String name;

    /*
     * Optional project description.
     */
    @Column(
            columnDefinition = "TEXT"
    )
    private String description;

    /*
     * Current project status.
     *
     * Java:
     * ProjectStatus.PLANNING
     *
     * MySQL:
     * PLANNING
     *
     * EnumType.STRING is important because storing
     * ordinal values such as 0, 1, 2 is fragile.
     */
    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private ProjectStatus status;

    /*
     * Project start date.
     */
    @Column(name = "start_date")
    private LocalDate startDate;

    /*
     * Project due date.
     */
    @Column(name = "due_date")
    private LocalDate dueDate;

    /*
     * Required by JPA/Hibernate.
     */
    protected Project() {
    }

    /*
     * Constructor used when creating a project.
     */
    public Project(
            Organization organization,
            User createdBy,
            String name,
            String description,
            ProjectStatus status,
            LocalDate startDate,
            LocalDate dueDate
    ) {
        this.organization = organization;
        this.createdBy = createdBy;
        this.name = name;
        this.description = description;
        this.status = status;
        this.startDate = startDate;
        this.dueDate = dueDate;
    }

    // -------------------------
    // Getters
    // -------------------------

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

    public String getDescription() {
        return description;
    }

    public ProjectStatus getStatus() {
        return status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    // -------------------------
    // Setters
    // -------------------------

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(ProjectStatus status) {
        this.status = status;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}