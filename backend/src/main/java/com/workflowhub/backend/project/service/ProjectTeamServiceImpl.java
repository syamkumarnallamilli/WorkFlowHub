package com.workflowhub.backend.project.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.project.dto.AddProjectTeamRequest;
import com.workflowhub.backend.project.dto.ProjectTeamResponse;
import com.workflowhub.backend.project.entity.Project;
import com.workflowhub.backend.project.entity.ProjectTeam;
import com.workflowhub.backend.project.repository.ProjectMemberRepository;
import com.workflowhub.backend.project.repository.ProjectRepository;
import com.workflowhub.backend.project.repository.ProjectTeamRepository;
import com.workflowhub.backend.team.entity.Team;
import com.workflowhub.backend.team.entity.TeamStatus;
import com.workflowhub.backend.team.repository.TeamRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class ProjectTeamServiceImpl implements ProjectTeamService {

    private final ProjectTeamRepository projectTeamRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TeamRepository teamRepository;
    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService
            organizationAuthorizationService;

    public ProjectTeamServiceImpl(
            ProjectTeamRepository projectTeamRepository,
            ProjectRepository projectRepository,
            ProjectMemberRepository projectMemberRepository,
            TeamRepository teamRepository,
            SecurityContextService securityContextService,
            OrganizationAuthorizationService
                    organizationAuthorizationService
    ) {
        this.projectTeamRepository = projectTeamRepository;
        this.projectRepository = projectRepository;
        this.projectMemberRepository = projectMemberRepository;
        this.teamRepository = teamRepository;
        this.securityContextService = securityContextService;
        this.organizationAuthorizationService =
                organizationAuthorizationService;
    }

    @Override
    public ProjectTeamResponse addTeam(
            Long projectId,
            AddProjectTeamRequest request
    ) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        // Only ORG_ADMIN / MANAGER can manage project teams.
        organizationAuthorizationService.requireManagerOrAdmin();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // 1. Find project inside current organization.
        Project project = projectRepository
                .findByIdAndOrganizationId(
                        projectId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
                );

        // 2. Find team inside current organization.
        Team team = teamRepository
                .findByIdAndOrganizationId(
                        request.teamId(),
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found"
                        )
                );

        // 3. Team must be active.
        if (team.getStatus() != TeamStatus.ACTIVE) {
            throw new BusinessException(
                    "TEAM_NOT_ACTIVE",
                    "Inactive teams cannot be added to a project"
            );
        }

        // 4. Prevent duplicate project-team relationship.
        if (projectTeamRepository.existsByProjectIdAndTeamId(
                projectId,
                team.getId()
        )) {
            throw new BusinessException(
                    "PROJECT_TEAM_ALREADY_EXISTS",
                    "Team is already associated with this project"
            );
        }

        // 5. Create relationship.
        ProjectTeam projectTeam = new ProjectTeam(
                project,
                team,
                LocalDateTime.now()
        );

        ProjectTeam savedProjectTeam =
                projectTeamRepository.save(projectTeam);

        return toResponse(savedProjectTeam);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProjectTeamResponse> getTeams(
            Long projectId
    ) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        organizationAuthorizationService.requireActiveMembership();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // 1. Tenant-safe project lookup.
        Project project = projectRepository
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
         * Project visibility follows the existing project authorization
         * model.
         *
         * ORG_ADMIN / MANAGER:
         *     Can view project teams.
         *
         * MEMBER:
         *     Must be a ProjectMember.
         */
        if (!organizationAuthorizationService.isOrganizationAdmin()
                && !organizationAuthorizationService.isManager()) {

            Long currentUserId =
                    securityContextService.getCurrentUserId();

            if (currentUserId == null) {
                throw new AccessDeniedException(
                        "User context is required"
                );
            }

            boolean isProjectMember =
                    projectMemberRepository
                            .existsByProjectIdAndUserId(
                                    project.getId(),
                                    currentUserId
                            );

            if (!isProjectMember) {
                throw new AccessDeniedException(
                        "You do not have access to this project"
                );
            }
        }

        // 2. Return teams associated with project.
        return projectTeamRepository
                .findAllByProjectId(project.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public void removeTeam(
            Long projectId,
            Long teamId
    ) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        // Only ORG_ADMIN / MANAGER can remove project teams.
        organizationAuthorizationService.requireManagerOrAdmin();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // 1. Tenant-safe project lookup.
        Project project = projectRepository
                .findByIdAndOrganizationId(
                        projectId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Project not found"
                        )
                );

        // 2. Find project-team relationship.
        ProjectTeam projectTeam =
                projectTeamRepository
                        .findByProjectIdAndTeamId(
                                project.getId(),
                                teamId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Project team relationship not found"
                                )
                        );

        // 3. Remove only the relationship.
        //
        // This does NOT remove:
        // - TeamMember
        // - ProjectMember
        // - OrganizationMember
        // - Tasks
        projectTeamRepository.delete(projectTeam);
    }

    private ProjectTeamResponse toResponse(
            ProjectTeam projectTeam
    ) {

        Team team = projectTeam.getTeam();

        return new ProjectTeamResponse(
                projectTeam.getId(),
                projectTeam.getProject().getId(),
                team.getId(),
                team.getName(),
                team.getKey(),
                projectTeam.getJoinedAt()
        );
    }
}