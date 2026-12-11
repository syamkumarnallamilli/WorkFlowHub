package com.workflowhub.backend.task.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.project.entity.Project;
import com.workflowhub.backend.user.entity.User;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(
        name = "tasks",
        indexes = {
                @Index(
                        name = "idx_tasks_project_status",
                        columnList = "project_id, status"
                ),
                @Index(
                        name = "idx_tasks_organization_assigned_user",
                        columnList = "assigned_to_user_id, organization_id"
                ),
                @Index(
                        name = "idx_tasks_organization_due_date",
                        columnList = "organization_id, due_date"
                )
        }
)
public class Task extends BaseEntity {

    /*
     * Primary key of the task.
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * Project to which this task belongs.
     *
     * Many tasks can belong to one project.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "project_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_tasks_project"
            )
    )
    private Project project;

    /*
     * Organization that owns this task.
     *
     * This is intentionally stored directly on Task
     * for tenant isolation and efficient organization-level queries.
     *
     * Business invariant:
     *
     * task.organization must always equal
     * task.project.organization.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "organization_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_tasks_organization"
            )
    )
    private Organization organization;

    /*
     * User who created the task.
     *
     * This is an audit/ownership field.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "created_by",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_tasks_created_by"
            )
    )
    private User createdBy;

    /*
     * User assigned to this task.
     *
     * Optional because a task can be created
     * before anyone is assigned.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "assigned_to_user_id",
            foreignKey = @ForeignKey(
                    name = "fk_tasks_assigned_user"
            )
    )
    private User assignedToUser;

    /*
     * Short name/title of the task.
     *
     * Example:
     * "Implement JWT Login"
     */
    @Column(
            nullable = false,
            length = 200
    )
    private String title;

    /*
     * Detailed explanation of the task.
     *
     * Optional.
     */
    @Column(
            columnDefinition = "TEXT"
    )
    private String description;

    /*
     * Current state of the task.
     */
    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private TaskStatus status;

    /*
     * Importance level of the task.
     */
    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private TaskPriority priority;

    /*
     * Date by which the task should be completed.
     *
     * No time component is required.
     */
    @Column(name = "due_date")
    private LocalDate dueDate;

    /*
     * Optimistic locking field.
     *
     * Hibernate automatically manages this value.
     */
    @Version
    @Column(
            nullable = false
    )
    private Long version;

    /*
     * Required by JPA/Hibernate.
     *
     * Do not make this public.
     */
    protected Task() {
    }

    /*
     * Application constructor.
     *
     * organization and createdBy are supplied by the service.
     * version is NOT supplied because Hibernate manages it.
     */
    public Task(
            Project project,
            Organization organization,
            User createdBy,
            String title,
            String description,
            TaskStatus status,
            TaskPriority priority,
            LocalDate dueDate
    ) {
        this.project = project;
        this.organization = organization;
        this.createdBy = createdBy;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.dueDate = dueDate;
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

    public Organization getOrganization() {
        return organization;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public User getAssignedToUser() {
        return assignedToUser;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public TaskPriority getPriority() {
        return priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public Long getVersion() {
        return version;
    }

    // -------------------------
    // Setters
    // -------------------------

    /*
     * Project is not changed through normal task updates.
     *
     * Therefore there is intentionally no setProject().
     */

    public void setAssignedToUser(User assignedToUser) {
        this.assignedToUser = assignedToUser;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public void setPriority(TaskPriority priority) {
        this.priority = priority;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
}