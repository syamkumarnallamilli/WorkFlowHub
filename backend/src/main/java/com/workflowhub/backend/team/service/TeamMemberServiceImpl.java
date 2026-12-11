package com.workflowhub.backend.team.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import com.workflowhub.backend.team.dto.AddTeamMemberRequest;
import com.workflowhub.backend.team.dto.TeamMemberResponse;
import com.workflowhub.backend.team.entity.Team;
import com.workflowhub.backend.team.entity.TeamMember;
import com.workflowhub.backend.team.entity.TeamMemberStatus;
import com.workflowhub.backend.team.entity.TeamStatus;
import com.workflowhub.backend.team.repository.TeamMemberRepository;
import com.workflowhub.backend.team.repository.TeamRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class TeamMemberServiceImpl implements TeamMemberService {

    private final TeamMemberRepository teamMemberRepository;
    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService organizationAuthorizationService;

    public TeamMemberServiceImpl(
            TeamMemberRepository teamMemberRepository,
            TeamRepository teamRepository,
            UserRepository userRepository,
            OrganizationMemberRepository organizationMemberRepository,
            SecurityContextService securityContextService,
            OrganizationAuthorizationService organizationAuthorizationService
    ) {
        this.teamMemberRepository = teamMemberRepository;
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.organizationMemberRepository = organizationMemberRepository;
        this.securityContextService = securityContextService;
        this.organizationAuthorizationService =
                organizationAuthorizationService;
    }

    @Override
    public TeamMemberResponse addMember(
            Long teamId,
            AddTeamMemberRequest request
    ) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        // 1. Only ORG_ADMIN / MANAGER can manage team members
        organizationAuthorizationService.requireManagerOrAdmin();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // 2. Find team inside current organization
        Team team = teamRepository
                .findByIdAndOrganizationId(
                        teamId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found"
                        )
                );

        // 3. Team must be active
        if (team.getStatus() != TeamStatus.ACTIVE) {
            throw new BusinessException(
                    "TEAM_NOT_ACTIVE",
                    "Members cannot be added to an inactive team"
            );
        }

        // 4. Find target user
        User user = userRepository
                .findById(request.userId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        // 5. User must belong to the same organization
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

        // 6. Organization membership must be active
        if (organizationMember.getStatus()
                != OrganizationMemberStatus.ACTIVE) {

            throw new BusinessException(
                    "USER_ORGANIZATION_MEMBERSHIP_NOT_ACTIVE",
                    "User does not have an active organization membership"
            );
        }

        // 7. Check existing team membership
        TeamMember existingMember =
                teamMemberRepository
                        .findByTeamIdAndUserId(
                                teamId,
                                user.getId()
                        )
                        .orElse(null);

        if (existingMember != null) {

            // If previously removed, reactivate membership
            if (existingMember.getStatus()
                    == TeamMemberStatus.REMOVED) {

                existingMember.setStatus(
                        TeamMemberStatus.ACTIVE
                );

                existingMember.setJoinedAt(
                        LocalDateTime.now()
                );

                TeamMember reactivated =
                        teamMemberRepository.save(existingMember);

                return toResponse(reactivated);
            }

            throw new BusinessException(
                    "TEAM_MEMBER_ALREADY_EXISTS",
                    "User is already a member of this team"
            );
        }

        // 8. Create team membership
        TeamMember teamMember = new TeamMember(
                team,
                user,
                TeamMemberStatus.ACTIVE,
                LocalDateTime.now()
        );

        // 9. Save
        TeamMember savedMember =
                teamMemberRepository.save(teamMember);

        // 10. Response
        return toResponse(savedMember);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamMemberResponse> getMembers(
            Long teamId
    ) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        // Any active organization member can view team members
        organizationAuthorizationService.requireActiveMembership();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // Tenant-safe team lookup
        Team team = teamRepository
                .findByIdAndOrganizationId(
                        teamId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found"
                        )
                );

        return teamMemberRepository
                .findAllByTeamId(team.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public void removeMember(
            Long teamId,
            Long userId
    ) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        // Only ORG_ADMIN / MANAGER can remove team members
        organizationAuthorizationService.requireManagerOrAdmin();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // 1. Tenant-safe team lookup
        Team team = teamRepository
                .findByIdAndOrganizationId(
                        teamId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found"
                        )
                );

        // 2. Find membership
        TeamMember teamMember =
                teamMemberRepository
                        .findByTeamIdAndUserId(
                                team.getId(),
                                userId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Team member not found"
                                )
                        );

        // 3. Already removed
        if (teamMember.getStatus()
                == TeamMemberStatus.REMOVED) {

            throw new BusinessException(
                    "TEAM_MEMBER_ALREADY_REMOVED",
                    "User is already removed from this team"
            );
        }

        // 4. Soft remove
        teamMember.setStatus(
                TeamMemberStatus.REMOVED
        );

        teamMemberRepository.save(teamMember);
    }

    private TeamMemberResponse toResponse(
            TeamMember teamMember
    ) {

        User user = teamMember.getUser();

        return new TeamMemberResponse(
                teamMember.getId(),
                teamMember.getTeam().getId(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                teamMember.getStatus(),
                teamMember.getJoinedAt()
        );
    }
}