package com.workflowhub.backend.task.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import com.workflowhub.backend.organisation.repository.OrganizationRepository;
import com.workflowhub.backend.project.entity.Project;
import com.workflowhub.backend.project.repository.ProjectMemberRepository;
import com.workflowhub.backend.project.repository.ProjectRepository;
import com.workflowhub.backend.task.dto.AssignTaskRequest;
import com.workflowhub.backend.task.dto.CreateTaskRequest;
import com.workflowhub.backend.task.dto.TaskResponse;
import com.workflowhub.backend.task.dto.UpdateTaskRequest;
import com.workflowhub.backend.task.entity.Task;
import com.workflowhub.backend.task.entity.TaskPriority;
import com.workflowhub.backend.task.entity.TaskStatus;
import com.workflowhub.backend.task.repository.TaskRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final OrganizationRepository organizationRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final com.workflowhub.backend.notification.service.NotificationService notificationService;
    private final UserRepository userRepository;

    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService organizationAuthorizationService;

    // =========================================================
    // CREATE TASK
    // =========================================================

    @Override
    @Transactional
    public TaskResponse createTask(
            Long projectId,
            CreateTaskRequest request) {

        /*
         * Only ORG_ADMIN and MANAGER can create tasks.
         */
        organizationAuthorizationService.requireManagerOrAdmin();

        /*
         * Get organization from JWT context.
         */
        Long organizationId = requireCurrentOrganizationId();

        /*
         * Get authenticated user.
         */
        Long currentUserId =
                securityContextService.getCurrentUserId();

        /*
         * Validate due date.
         */
        validateDueDate(request.dueDate());

        /*
         * Get active organization.
         *
         * Organization ID comes from the JWT,
         * never from the request body.
         */
        Organization organization =
                getActiveOrganization(organizationId);

        /*
         * Find project inside the current organization.
         *
         * This prevents cross-tenant access.
         */
        Project project =
                projectRepository
                        .findByIdAndOrganizationId(
                                projectId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"
                                )
                        );

        /*
         * Find authenticated user.
         */
        User currentUser =
                userRepository
                        .findById(currentUserId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Current user not found"
                                )
                        );

        /*
         * Create task.
         *
         * Status and priority are controlled by
         * the backend initially.
         */
        Task task = new Task(
                project,
                organization,
                currentUser,
                normalizeTitle(request.title()),
                normalizeDescription(request.description()),
                TaskStatus.TODO,
                TaskPriority.MEDIUM,
                request.dueDate()
        );

        /*
         * Save task.
         */
        Task savedTask =
                taskRepository.save(task);

        return toResponse(savedTask);
    }

    // =========================================================
    // GET ALL TASKS
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<TaskResponse> getTasks(
            Long projectId) {

        /*
         * Get current organization from JWT.
         */
        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * User must have an active organization membership.
         */
        OrganizationMember membership =
                organizationAuthorizationService
                        .requireActiveMembership();

        /*
         * Verify that the project belongs
         * to the current organization.
         */
        Project project =
                projectRepository
                        .findByIdAndOrganizationId(
                                projectId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"
                                )
                        );

        /*
         * MEMBER users can only access projects
         * where they are project members.
         *
         * ORG_ADMIN and MANAGER can access
         * all projects in the organization.
         */
        requireProjectAccess(
                project.getId(),
                membership
        );

        /*
         * Get tasks only from this project
         * and current organization.
         */
        return taskRepository
                .findAllByProjectIdAndOrganizationId(
                        project.getId(),
                        organizationId
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // =========================================================
    // GET ONE TASK
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public TaskResponse getTask(
            Long projectId,
            Long taskId) {

        /*
         * User must have an active organization membership.
         */
        OrganizationMember membership =
                organizationAuthorizationService
                        .requireActiveMembership();

        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * Verify that the project belongs
         * to the current organization.
         */
        Project project =
                projectRepository
                        .findByIdAndOrganizationId(
                                projectId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"
                                )
                        );

        /*
         * Apply project-level access rules.
         */
        requireProjectAccess(
                project.getId(),
                membership
        );

        /*
         * Find task using task ID + organization ID.
         */
        Task task =
                taskRepository
                        .findByIdAndOrganizationId(
                                taskId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found"
                                )
                        );

        /*
         * Make sure the task actually belongs
         * to the requested project.
         */
        if (!task.getProject()
                .getId()
                .equals(projectId)) {

            throw new ResourceNotFoundException(
                    "Task not found"
            );
        }

        return toResponse(task);
    }

    // =========================================================
    // PUT - FULL UPDATE TASK
    // =========================================================

    @Override
    @Transactional
    public TaskResponse updateTask(
            Long projectId,
            Long taskId,
            UpdateTaskRequest request) {

        /*
         * Only MANAGER and ORG_ADMIN can update tasks.
         */
        organizationAuthorizationService
                .requireManagerOrAdmin();

        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * Find task safely inside the current organization.
         */
        Task task =
                getTaskForCurrentOrganization(
                        projectId,
                        taskId,
                        organizationId
                );

        requireVersionMatches(task, request.version());

        /*
         * PUT is treated as a full update.
         *
         * Required fields must be supplied.
         */
        if (request.title() == null
                || request.title().isBlank()) {

            throw new IllegalArgumentException(
                    "Task title is required"
            );
        }

        if (request.status() == null) {

            throw new IllegalArgumentException(
                    "Task status is required"
            );
        }

        if (request.priority() == null) {

            throw new IllegalArgumentException(
                    "Task priority is required"
            );
        }

        /*
         * Validate due date.
         */
        if (!java.util.Objects.equals(
                request.dueDate(), task.getDueDate())) {
            validateDueDate(
                    request.dueDate()
            );
        }

        /*
         * Apply complete update.
         */
        task.setTitle(
                normalizeTitle(request.title())
        );

        task.setDescription(
                normalizeDescription(
                        request.description()
                )
        );

        applyStatusChange(
                task,
                request.status(),
                true
        );

        task.setPriority(
                request.priority()
        );

        task.setDueDate(
                request.dueDate()
        );

        /*
         * Hibernate handles @Version increment.
         */
        Task updatedTask =
                taskRepository.save(task);

        return toResponse(updatedTask);
    }

    // =========================================================
    // MY TASKS - PAGINATED
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public com.workflowhub.backend.common.response.PagedResponse<TaskResponse> getMyTasksPage(
            int page,
            int size) {

        Long organizationId =
                requireCurrentOrganizationId();

        organizationAuthorizationService
                .requireActiveMembership();

        Long currentUserId =
                securityContextService.getCurrentUserId();

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        Math.max(page, 0),
                        Math.min(Math.max(size, 1), 100),
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.ASC,
                                "dueDate",
                                "id"
                        )
                );

        return com.workflowhub.backend.common.response.PagedResponse.from(
                taskRepository
                        .findAllByOrganizationIdAndAssignedToUserId(
                                organizationId,
                                currentUserId,
                                pageable
                        )
                        .map(this::toResponse)
        );
    }

    // =========================================================
    // LIST TASKS - PAGINATED
    // =========================================================

    @Override
    public com.workflowhub.backend.common.response.PagedResponse<TaskResponse> getTasksPage(
            Long projectId,
            int page,
            int size) {

        Long organizationId =
                requireCurrentOrganizationId();

        OrganizationMember membership =
                organizationAuthorizationService
                        .requireActiveMembership();

        Project project =
                projectRepository
                        .findByIdAndOrganizationId(
                                projectId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project not found"
                                )
                        );

        requireProjectAccess(
                project.getId(),
                membership
        );

        /*
         * Bounded page size, stable ordering (newest first, id as the
         * tie-breaker so pages never overlap).
         */
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        org.springframework.data.domain.Pageable pageable =
                org.springframework.data.domain.PageRequest.of(
                        safePage,
                        safeSize,
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.DESC,
                                "id"
                        )
                );

        return com.workflowhub.backend.common.response.PagedResponse.from(
                taskRepository
                        .findAllByProjectIdAndOrganizationId(
                                project.getId(),
                                organizationId,
                                pageable
                        )
                        .map(this::toResponse)
        );
    }

    // =========================================================
    // PATCH - PARTIAL UPDATE TASK
    // =========================================================

    @Override
    @Transactional
    public TaskResponse patchTask(
            Long projectId,
            Long taskId,
            UpdateTaskRequest request) {

        /*
         * Any ACTIVE organization member may reach this method.
         * What they may change is decided below:
         * MANAGER/ORG_ADMIN: any field.
         * Assignee (MEMBER): status only.
         */
        organizationAuthorizationService
                .requireActiveMembership();

        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * Find task safely inside the current organization.
         */
        Task task =
                getTaskForCurrentOrganization(
                        projectId,
                        taskId,
                        organizationId
                );

        /*
         * Update only fields supplied by the client.
         */

        requireVersionMatches(task, request.version());

        boolean privileged =
                organizationAuthorizationService.isManager()
                        || organizationAuthorizationService
                                .isOrganizationAdmin();

        if (!privileged) {

            Long currentUserId =
                    securityContextService.getCurrentUserId();

            boolean isAssignee =
                    task.getAssignedToUser() != null
                            && currentUserId.equals(
                                    task.getAssignedToUser().getId());

            if (!isAssignee) {
                throw new AccessDeniedException(
                        "Only a manager, an administrator or the "
                                + "assignee can update this task"
                );
            }

            if (request.title() != null
                    || request.description() != null
                    || request.priority() != null
                    || request.dueDate() != null) {

                throw new AccessDeniedException(
                        "Assignees can only update the task status"
                );
            }
        }

        if (request.title() != null) {

            task.setTitle(
                    normalizeTitle(
                            request.title()
                    )
            );
        }

        if (request.description() != null) {

            task.setDescription(
                    normalizeDescription(
                            request.description()
                    )
            );
        }

        applyStatusChange(
                task,
                request.status(),
                privileged
        );

        if (request.priority() != null) {

            task.setPriority(
                    request.priority()
            );
        }

        if (request.dueDate() != null) {

            if (!java.util.Objects.equals(
                    request.dueDate(), task.getDueDate())) {
                validateDueDate(
                        request.dueDate()
                );
            }

            task.setDueDate(
                    request.dueDate()
            );
        }

        /*
         * Save updated entity.
         */
        Task updatedTask =
                taskRepository.save(task);

        /*
         * Status changed by someone else: tell the task creator.
         */
        if (request.status() != null
                && updatedTask.getCreatedBy() != null
                && !updatedTask.getCreatedBy().getId().equals(
                        securityContextService.getCurrentUserId())) {

            notificationService.notifyUser(
                    updatedTask.getCreatedBy(),
                    com.workflowhub.backend.notification.entity.NotificationType.TASK_UPDATED,
                    "Task updated",
                    "\"" + updatedTask.getTitle()
                            + "\" is now " + updatedTask.getStatus() + "."
            );
        }

        return toResponse(updatedTask);
    }

    // =========================================================
    // DELETE TASK
    // =========================================================

    @Override
    @Transactional
    public void deleteTask(
            Long projectId,
                    Long taskId) {

            /*
             * Only ORG_ADMIN can delete tasks.
             */
            organizationAuthorizationService
                            .requireOrganizationAdmin();

            Long organizationId = requireCurrentOrganizationId();

            /*
             * Find task within current organization.
             */
            Task task = getTaskForCurrentOrganization(
                            projectId,
                            taskId,
                            organizationId);

            /*
             * Delete task.
             */
            taskRepository.delete(task);
    }
    

    // =========================================================
// ASSIGN TASK
// =========================================================

@Override
@Transactional
public TaskResponse assignTask(
        Long projectId,
        Long taskId,
        AssignTaskRequest request) {

    /*
     * Only ORG_ADMIN and MANAGER can assign tasks.
     */
    organizationAuthorizationService
            .requireManagerOrAdmin();

    /*
     * Get the organization from the JWT context.
     */
    Long organizationId =
            requireCurrentOrganizationId();

    /*
     * Find the task safely inside the
     * current organization and project.
     */
    Task task =
            getTaskForCurrentOrganization(
                    projectId,
                    taskId,
                    organizationId
            );

    /*
     * Find the user who should receive the task.
     */
    User user =
            userRepository
                    .findById(request.userId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "User not found"
                            )
                    );

    /*
     * Eligibility rule 1: the assignee must be an ACTIVE member of the
     * current organization. A ProjectMember row alone is not enough,
     * because removing or suspending an organization member does not
     * delete their ProjectMember rows.
     */
    boolean isActiveOrganizationMember =
            organizationMemberRepository
                    .findByUserIdAndOrganizationId(
                            user.getId(),
                            organizationId
                    )
                    .map(member ->
                            member.getStatus()
                                    == OrganizationMemberStatus.ACTIVE
                    )
                    .orElse(false);

    if (!isActiveOrganizationMember) {

        throw new BusinessException(
                "USER_ORGANIZATION_MEMBERSHIP_NOT_ACTIVE",
                "User is not an active member of this organization"
        );
    }

    /*
     * Eligibility rule 2: the assignee must be an explicit
     * ProjectMember. Being an organization member or belonging
     * to a participating team is not enough.
     */
    boolean isProjectMember =
            projectMemberRepository
                    .existsByProjectIdAndUserId(
                            projectId,
                            user.getId()
                    );

    if (!isProjectMember) {

        throw new AccessDeniedException(
                "User is not a member of this project"
        );
    }

    /*
     * Assign the user to the task.
     */
    task.setAssignedToUser(user);

    /*
     * Save the task.
     *
     * Hibernate will handle the @Version update.
     */
    Task updatedTask =
            taskRepository.save(task);

    /*
     * Tell the new assignee (not when assigning to yourself).
     */
    if (!user.getId().equals(
            securityContextService.getCurrentUserId())) {

        notificationService.notifyUser(
                user,
                com.workflowhub.backend.notification.entity.NotificationType.TASK_ASSIGNED,
                "Task assigned to you",
                "\"" + updatedTask.getTitle()
                        + "\" was assigned to you."
        );
    }

    return toResponse(updatedTask);
}

    // =========================================================
    // AUTHORIZATION
    // =========================================================

    /**
     * Determines whether the current user can access
     * a particular project.
     *
     * ORG_ADMIN:
     *      Can access all projects in the organization.
     *
     * MANAGER:
     *      Can access all projects in the organization.
     *
     * MEMBER:
     *      Must be a member of the requested project.
     */
    private void requireProjectAccess(
            Long projectId,
            OrganizationMember membership) {

        /*
         * ORG_ADMIN and MANAGER have organization-wide
         * project access.
         */
        if (membership.getRole() != OrganizationRole.MEMBER) {
            return;
        }

        /*
         * MEMBER must belong to the project.
         */
        Long userId =
                securityContextService.getCurrentUserId();

        boolean isProjectMember =
                projectMemberRepository
                        .existsByProjectIdAndUserId(
                                projectId,
                                userId
                        );

        if (!isProjectMember) {

            throw new AccessDeniedException(
                    "You do not have access to this project"
            );
        }
    }

    // =========================================================
    // HELPER - CURRENT ORGANIZATION
    // =========================================================

    private Long requireCurrentOrganizationId() {

        Long organizationId =
                securityContextService
                        .getCurrentOrganizationId();

        if (organizationId == null) {

            throw new AccessDeniedException(
                    "Organization context is required"
            );
        }

        return organizationId;
    }

    // =========================================================
    // HELPER - ACTIVE ORGANIZATION
    // =========================================================

    private Organization getActiveOrganization(
            Long organizationId) {

        Organization organization =
                organizationRepository
                        .findById(organizationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization not found"
                                )
                        );

        if (!"ACTIVE".equalsIgnoreCase(
                organization.getStatus())) {

            throw new AccessDeniedException(
                    "Organization is not active"
            );
        }

        return organization;
    }

    // =========================================================
    // HELPER - GET TASK SAFELY
    // =========================================================

    private Task getTaskForCurrentOrganization(
            Long projectId,
            Long taskId,
            Long organizationId) {

        /*
         * First verify that the project belongs
         * to the current organization.
         */
        projectRepository
                .findByIdAndOrganizationId(
                        projectId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
                );

        /*
         * Find task inside the current organization.
         */
        Task task =
                taskRepository
                        .findByIdAndOrganizationId(
                                taskId,
                                organizationId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Task not found"
                                )
                        );

        /*
         * Make sure task belongs to the requested project.
         */
        if (!task.getProject()
                .getId()
                .equals(projectId)) {

            throw new ResourceNotFoundException(
                    "Task not found"
            );
        }

        return task;
    }

    // =========================================================
    // HELPER - OPTIMISTIC LOCK TOKEN FROM THE CLIENT
    // =========================================================

    private void requireVersionMatches(
            Task task,
            Long expectedVersion) {

        if (expectedVersion != null
                && !expectedVersion.equals(task.getVersion())) {

            throw new BusinessException(
                    "TASK_VERSION_CONFLICT",
                    "The task was modified by another user. "
                            + "Please refresh and try again."
            );
        }
    }

    // =========================================================
    // HELPER - DUE DATE
    // =========================================================

    private void validateDueDate(
            LocalDate dueDate) {

        /*
         * Product rule (default, pending owner confirmation):
         * a due date cannot be set to a day in the past.
         * Today is allowed. Updates that leave the due date
         * unchanged are not re-validated, so overdue tasks stay editable.
         */
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Due date cannot be in the past"
            );
        }
    }

    // =========================================================
    // HELPER - STATUS TRANSITIONS
    // =========================================================

    /*
     * TODO        -> IN_PROGRESS, CANCELLED
     * IN_PROGRESS -> TODO, IN_REVIEW, DONE, CANCELLED
     * IN_REVIEW   -> IN_PROGRESS, DONE, CANCELLED
     * DONE        -> IN_PROGRESS (reopen)
     * CANCELLED   -> TODO (reopen)
     *
     * Cancelling and reopening need MANAGER or ORG_ADMIN.
     */
    private void applyStatusChange(
            Task task,
            com.workflowhub.backend.task.entity.TaskStatus target,
            boolean privileged) {

        com.workflowhub.backend.task.entity.TaskStatus current =
                task.getStatus();

        if (target == null || target == current) {
            return;
        }

        if (!com.workflowhub.backend.task.domain.TaskStatusTransitions
                .isAllowed(current, target)) {

            throw new BusinessException(
                    "INVALID_TASK_STATUS_TRANSITION",
                    "Cannot move a task from " + current
                            + " to " + target
            );
        }

        if (!privileged
                && com.workflowhub.backend.task.domain.TaskStatusTransitions
                        .requiresPrivilege(current, target)) {

            throw new AccessDeniedException(
                    "Only a manager or administrator can cancel "
                            + "or reopen a task"
            );
        }

        task.setStatus(target);
    }

    // =========================================================
    // HELPER - NORMALIZE TITLE
    // =========================================================

    private String normalizeTitle(
            String title) {

        if (title == null) {

            throw new IllegalArgumentException(
                    "Task title is required"
            );
        }

        String normalized =
                title.trim();

        if (normalized.isEmpty()) {

            throw new IllegalArgumentException(
                    "Task title cannot be empty"
            );
        }

        return normalized;
    }

    // =========================================================
    // HELPER - NORMALIZE DESCRIPTION
    // =========================================================

    private String normalizeDescription(
            String description) {

        if (description == null) {
            return null;
        }

        String normalized =
                description.trim();

        if (normalized.isEmpty()) {
            return null;
        }

        return normalized;
    }

    // =========================================================
    // HELPER - ENTITY TO RESPONSE
    // =========================================================

    private TaskResponse toResponse(
            Task task) {

        Long assignedToUserId = null;

        if (task.getAssignedToUser() != null) {

            assignedToUserId =
                    task.getAssignedToUser().getId();
        }

        return new TaskResponse(
                task.getId(),
                task.getProject().getId(),
                task.getOrganization().getId(),
                task.getCreatedBy().getId(),
                assignedToUserId,
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getPriority(),
                task.getDueDate(),
                task.getVersion(),
                task.getCreatedAt(),
                task.getUpdatedAt()
        );
    }
}