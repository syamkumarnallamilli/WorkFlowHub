package com.workflowhub.backend.project.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.repository.OrganizationRepository;
import com.workflowhub.backend.project.dto.CreateProjectRequest;
import com.workflowhub.backend.project.dto.ProjectMemberResponse;
import com.workflowhub.backend.project.dto.ProjectOverviewResponse;
import com.workflowhub.backend.project.dto.ProjectResponse;
import com.workflowhub.backend.project.dto.UpdateProjectRequest;
import com.workflowhub.backend.project.entity.Project;
import com.workflowhub.backend.project.entity.ProjectMember;
import com.workflowhub.backend.project.entity.ProjectStatus;
import com.workflowhub.backend.project.repository.ProjectMemberRepository;
import com.workflowhub.backend.project.repository.ProjectRepository;
import com.workflowhub.backend.task.dto.TaskResponse;
import com.workflowhub.backend.task.entity.Task;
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
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final TaskRepository taskRepository;

    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService organizationAuthorizationService;


    // ============================================================
    // CREATE PROJECT
    // ============================================================

    @Override
    @Transactional
    public ProjectResponse createProject(CreateProjectRequest request) {

        /*
         * Only ORG_ADMIN and MANAGER can create projects.
         */
        organizationAuthorizationService.requireManagerOrAdmin();

        Long organizationId = requireCurrentOrganizationId();

        validateDates(
                request.startDate(),
                request.dueDate()
        );

        Organization organization =
                getActiveOrganization(organizationId);

        Long currentUserId =
                securityContextService.getCurrentUserId();

        User currentUser =
                userRepository
                        .findById(currentUserId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Current user not found"
                                )
                        );

        Project project = new Project(
                organization,
                currentUser,
                normalizeName(request.name()),
                normalizeDescription(request.description()),
                ProjectStatus.PLANNING,
                request.startDate(),
                request.dueDate()
        );

        Project savedProject =
                projectRepository.save(project);

        return toResponse(savedProject);
    }


    // ============================================================
    // GET ALL PROJECTS
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public List<ProjectResponse> getProjects() {

        /*
         * User must belong to the current organization.
         */
        organizationAuthorizationService
                .requireActiveMembership();

        Long organizationId =
                requireCurrentOrganizationId();

        Long currentUserId =
                securityContextService.getCurrentUserId();

        OrganizationRole currentRole =
                organizationAuthorizationService
                        .getCurrentActiveRole();

        /*
         * ORG_ADMIN and MANAGER
         *
         * Can see every project in the organization.
         */
        if (currentRole == OrganizationRole.ORG_ADMIN
                || currentRole == OrganizationRole.MANAGER) {

            return projectRepository
                    .findAllByOrganizationId(organizationId)
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }

        /*
         * MEMBER
         *
         * Can see only projects where the user
         * is explicitly a ProjectMember.
         */
        List<ProjectMember> memberships =
                projectMemberRepository
                        .findAllByUserId(currentUserId);

        return memberships
                .stream()
                .map(ProjectMember::getProject)
                .filter(project ->
                        project.getOrganization()
                                .getId()
                                .equals(organizationId)
                )
                .map(this::toResponse)
                .toList();
    }


    // ============================================================
    // GET SINGLE PROJECT
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public ProjectResponse getProject(Long projectId) {

        organizationAuthorizationService
                .requireActiveMembership();

        Long organizationId =
                requireCurrentOrganizationId();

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

        OrganizationRole currentRole =
                organizationAuthorizationService
                        .getCurrentActiveRole();

        /*
         * ORG_ADMIN and MANAGER can access
         * every project in their organization.
         */
        if (currentRole == OrganizationRole.ORG_ADMIN
                || currentRole == OrganizationRole.MANAGER) {

            return toResponse(project);
        }

        /*
         * MEMBER can access only if they are
         * explicitly a ProjectMember.
         */
        if (currentRole == OrganizationRole.MEMBER) {

            Long currentUserId =
                    securityContextService.getCurrentUserId();

            boolean isProjectMember =
                    projectMemberRepository
                            .existsByProjectIdAndUserId(
                                    projectId,
                                    currentUserId
                            );

            if (!isProjectMember) {
                throw new AccessDeniedException(
                        "You do not have access to this project"
                );
            }
        }

        return toResponse(project);
    }


    // ============================================================
    // GET PROJECT OVERVIEW
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public ProjectOverviewResponse getProjectOverview(
            Long projectId
    ) {

        /*
         * User must belong to the current organization.
         */
        OrganizationMember membership =
                organizationAuthorizationService
                        .requireActiveMembership();

        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * Tenant isolation.
         *
         * We never trust organizationId from the request.
         * It comes from the authenticated JWT.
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
         * MEMBER:
         * must explicitly belong to this project.
         *
         * ORG_ADMIN / MANAGER:
         * automatically allowed.
         */
        requireProjectAccess(
                project.getId(),
                membership
        );

        /*
         * Get project members.
         */
        List<ProjectMemberResponse> members =
                projectMemberRepository
                        .findAllByProjectId(projectId)
                        .stream()
                        .map(this::toProjectMemberResponse)
                        .toList();

        /*
         * Get project tasks.
         *
         * Organization ID is included to maintain
         * tenant isolation.
         */
        List<TaskResponse> tasks =
                taskRepository
                        .findAllByProjectIdAndOrganizationId(
                                projectId,
                                organizationId
                        )
                        .stream()
                        .map(this::toTaskResponse)
                        .toList();

        /*
         * Convert project entity to response.
         */
        ProjectResponse projectResponse =
                toResponse(project);

        /*
         * Build complete overview response.
         */
        return new ProjectOverviewResponse(
                projectResponse,
                members.size(),
                members,
                tasks.size(),
                tasks
        );
    }


    // ============================================================
    // UPDATE PROJECT
    // ============================================================

    @Override
    @Transactional
    public ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request
    ) {

        /*
         * ORG_ADMIN and MANAGER can update projects.
         */
        organizationAuthorizationService
                .requireManagerOrAdmin();

        Long organizationId =
                requireCurrentOrganizationId();

        Project project =
                getProjectForCurrentOrganization(
                        projectId,
                        organizationId
                );

        if (request.name() != null) {
            project.setName(
                    normalizeName(request.name())
            );
        }

        if (request.description() != null) {
            project.setDescription(
                    normalizeDescription(
                            request.description()
                    )
            );
        }

        if (request.status() != null) {
            project.setStatus(request.status());
        }

        if (request.startDate() != null) {
            project.setStartDate(request.startDate());
        }

        if (request.dueDate() != null) {
            project.setDueDate(request.dueDate());
        }

        validateDates(
                project.getStartDate(),
                project.getDueDate()
        );

        validateFinalStateDates(project);

        Project updatedProject =
                projectRepository.save(project);

        return toResponse(updatedProject);
    }


    // ============================================================
    // PATCH PROJECT
    // ============================================================

    @Override
    @Transactional
    public ProjectResponse patchProject(
            Long projectId,
            UpdateProjectRequest request
    ) {

        /*
         * Same authorization as PUT.
         */
        organizationAuthorizationService
                .requireManagerOrAdmin();

        Long organizationId =
                requireCurrentOrganizationId();

        Project project =
                getProjectForCurrentOrganization(
                        projectId,
                        organizationId
                );

        if (request.name() != null) {
            project.setName(
                    normalizeName(request.name())
            );
        }

        if (request.description() != null) {
            project.setDescription(
                    normalizeDescription(
                            request.description()
                    )
            );
        }

        if (request.status() != null) {
            project.setStatus(request.status());
        }

        if (request.startDate() != null) {
            project.setStartDate(request.startDate());
        }

        if (request.dueDate() != null) {
            project.setDueDate(request.dueDate());
        }

        validateDates(
                project.getStartDate(),
                project.getDueDate()
        );

        validateFinalStateDates(project);

        Project updatedProject =
                projectRepository.save(project);

        return toResponse(updatedProject);
    }


    // ============================================================
    // DELETE PROJECT
    // ============================================================

    @Override
    @Transactional
    public void deleteProject(Long projectId) {

        /*
         * Only ORG_ADMIN can delete projects.
         */
        organizationAuthorizationService
                .requireOrganizationAdmin();

        Long organizationId =
                requireCurrentOrganizationId();

        Project project =
                getProjectForCurrentOrganization(
                        projectId,
                        organizationId
                );

        projectRepository.delete(project);
    }


    // ============================================================
    // HELPER - PROJECT ACCESS
    // ============================================================

    private void requireProjectAccess(
            Long projectId,
            OrganizationMember membership
    ) {

        /*
         * ORG_ADMIN and MANAGER have access
         * to every project in their organization.
         */
        if (membership.getRole() == OrganizationRole.ORG_ADMIN
                || membership.getRole() == OrganizationRole.MANAGER) {

            return;
        }

        /*
         * MEMBER must explicitly belong
         * to the project.
         */
        if (membership.getRole() == OrganizationRole.MEMBER) {

            Long currentUserId =
                    securityContextService.getCurrentUserId();

            boolean isProjectMember =
                    projectMemberRepository
                            .existsByProjectIdAndUserId(
                                    projectId,
                                    currentUserId
                            );

            if (!isProjectMember) {
                throw new AccessDeniedException(
                        "You do not have access to this project"
                );
            }
        }
    }


    // ============================================================
    // HELPER - CURRENT ORGANIZATION
    // ============================================================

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


    // ============================================================
    // HELPER - ACTIVE ORGANIZATION
    // ============================================================

    private Organization getActiveOrganization(
            Long organizationId
    ) {

        Organization organization =
                organizationRepository
                        .findById(organizationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization not found"
                                )
                        );

        if (!"ACTIVE".equalsIgnoreCase(
                organization.getStatus()
        )) {

            throw new AccessDeniedException(
                    "Organization is not active"
            );
        }

        return organization;
    }


    // ============================================================
    // HELPER - TENANT SAFE PROJECT LOOKUP
    // ============================================================

    private Project getProjectForCurrentOrganization(
            Long projectId,
            Long organizationId
    ) {

        return projectRepository
                .findByIdAndOrganizationId(
                        projectId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
                );
    }


    // ============================================================
    // HELPER - DATE VALIDATION
    // ============================================================

    private void validateDates(
            LocalDate startDate,
            LocalDate dueDate
    ) {

        if (startDate != null
                && dueDate != null
                && startDate.isAfter(dueDate)) {

            throw new IllegalArgumentException(
                    "Start date cannot be after due date"
            );
        }
    }


    // ============================================================
    // HELPER - FINAL STATE VALIDATION
    // ============================================================

    private void validateFinalStateDates(
            Project project
    ) {

        if (project.getStatus() == ProjectStatus.COMPLETED
                && project.getDueDate() == null) {

            throw new IllegalArgumentException(
                    "Completed project must have a due date"
            );
        }
    }


    // ============================================================
    // HELPER - NORMALIZE NAME
    // ============================================================

    private String normalizeName(String name) {

        if (name == null) {
            return null;
        }

        String normalized = name.trim();

        if (normalized.isEmpty()) {
            throw new IllegalArgumentException(
                    "Project name cannot be empty"
            );
        }

        return normalized;
    }


    // ============================================================
    // HELPER - NORMALIZE DESCRIPTION
    // ============================================================

    private String normalizeDescription(
            String description
    ) {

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


    // ============================================================
    // HELPER - PROJECT RESPONSE MAPPER
    // ============================================================

    private ProjectResponse toResponse(
            Project project
    ) {

        return new ProjectResponse(
                project.getId(),
                project.getOrganization().getId(),
                project.getName(),
                project.getDescription(),
                project.getStatus(),
                project.getCreatedBy().getId(),
                project.getStartDate(),
                project.getDueDate(),
                project.getCreatedAt(),
                project.getUpdatedAt()
        );
    }


    // ============================================================
    // HELPER - PROJECT MEMBER RESPONSE MAPPER
    // ============================================================

    private ProjectMemberResponse toProjectMemberResponse(
            ProjectMember projectMember
    ) {

        User user = projectMember.getUser();

        return new ProjectMemberResponse(
                projectMember.getId(),
                projectMember.getProject().getId(),
                user.getId(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                projectMember.getJoinedAt()
        );
    }


    // ============================================================
    // HELPER - TASK RESPONSE MAPPER
    // ============================================================

    private TaskResponse toTaskResponse(Task task) {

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