package com.workflowhub.backend.project.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import com.workflowhub.backend.project.dto.AddProjectMemberRequest;
import com.workflowhub.backend.project.dto.ProjectMemberResponse;
import com.workflowhub.backend.project.entity.Project;
import com.workflowhub.backend.project.entity.ProjectMember;
import com.workflowhub.backend.project.repository.ProjectMemberRepository;
import com.workflowhub.backend.project.repository.ProjectRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProjectMemberServiceImpl
        implements ProjectMemberService {

    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final UserRepository userRepository;
    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService organizationAuthorizationService;
    private final com.workflowhub.backend.notification.service.NotificationService notificationService;

    public ProjectMemberServiceImpl(
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            OrganizationMemberRepository organizationMemberRepository,
            UserRepository userRepository,
            SecurityContextService securityContextService,
            OrganizationAuthorizationService organizationAuthorizationService,
            com.workflowhub.backend.notification.service.NotificationService notificationService
    ) {
        this.notificationService = notificationService;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.organizationMemberRepository = organizationMemberRepository;
        this.userRepository = userRepository;
        this.securityContextService = securityContextService;
        this.organizationAuthorizationService =
                organizationAuthorizationService;
    }

    // =========================================================
    // ADD MEMBER
    // =========================================================

    @Override
    @Transactional
    public ProjectMemberResponse addMember(
            Long projectId,
            AddProjectMemberRequest request
    ) {

        /*
         * Only ORG_ADMIN and MANAGER can manage
         * project membership.
         */
        organizationAuthorizationService.requireManagerOrAdmin();

        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * Find project inside the CURRENT organization.
         *
         * This is critical for tenant isolation.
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
         * Find target user.
         */
        User user =
                userRepository.findById(request.userId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        /*
         * Target user must belong to the same organization.
         */
        OrganizationMember organizationMember =
                organizationMemberRepository
                        .findByUserIdAndOrganizationId(
                                user.getId(),
                                organizationId
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "USER_NOT_ORGANIZATION_MEMBER",
                                        "User is not a member of this organization"
                                )
                        );

        /*
         * Membership must be ACTIVE.
         */
        if (organizationMember.getStatus()
                != OrganizationMemberStatus.ACTIVE) {

            throw new BusinessException(
                    "USER_ORGANIZATION_MEMBERSHIP_INACTIVE",
                    "User's organization membership is not active"
            );
        }

        /*
         * Prevent duplicate project membership.
         */
        if (projectMemberRepository
                .existsByProjectIdAndUserId(
                        projectId,
                        user.getId()
                )) {

            throw new BusinessException(
                    "PROJECT_MEMBER_ALREADY_EXISTS",
                    "User is already a member of this project"
            );
        }

        /*
         * Create project membership.
         */
        ProjectMember projectMember =
                new ProjectMember(
                        project,
                        user,
                        LocalDateTime.now()
                );

        ProjectMember saved =
                projectMemberRepository.save(projectMember);

        notificationService.notifyUser(
                user,
                com.workflowhub.backend.notification.entity.NotificationType.PROJECT_MEMBER_ADDED,
                "Added to a project",
                "You were added to the project \""
                        + project.getName() + "\"."
        );

        return toResponse(saved);
    }

    // =========================================================
    // GET MEMBERS
    // =========================================================

    @Override
    @Transactional(readOnly = true)
    public List<ProjectMemberResponse> getMembers(
            Long projectId
    ) {

        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * First make sure project belongs to
         * current organization.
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
         * Organization Admin and Manager can see
         * every project's members.
         */
        if (organizationAuthorizationService.isOrganizationAdmin()
                || organizationAuthorizationService.isManager()) {

            return projectMemberRepository
                    .findAllByProjectId(project.getId())
                    .stream()
                    .map(this::toResponse)
                    .toList();
        }

        /*
         * MEMBER can only see a project if
         * they belong to it.
         */
        Long currentUserId =
                securityContextService.getCurrentUserId();

        boolean isProjectMember =
                projectMemberRepository
                        .existsByProjectIdAndUserId(
                                projectId,
                                currentUserId
                        );

        if (!isProjectMember) {
            throw new org.springframework.security.access.AccessDeniedException(
                    "You do not have access to this project"
            );
        }

        return projectMemberRepository
                .findAllByProjectId(project.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // =========================================================
    // REMOVE MEMBER
    // =========================================================

    @Override
    @Transactional
    public void removeMember(
            Long projectId,
            Long userId
    ) {

        /*
         * Only ORG_ADMIN and MANAGER can remove
         * project members.
         */
        organizationAuthorizationService.requireManagerOrAdmin();

        Long organizationId =
                requireCurrentOrganizationId();

        /*
         * Tenant-safe project lookup.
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
         * Find project membership.
         */
        ProjectMember projectMember =
                projectMemberRepository
                        .findByProjectIdAndUserId(
                                project.getId(),
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project member not found"
                                )
                        );

        projectMemberRepository.delete(projectMember);
    }

    // =========================================================
    // HELPERS
    // =========================================================

    private Long requireCurrentOrganizationId() {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        return organizationId;
    }

    private ProjectMemberResponse toResponse(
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
}