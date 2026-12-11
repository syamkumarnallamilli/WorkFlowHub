package com.workflowhub.backend.team.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.organisation.repository.OrganizationRepository;
import com.workflowhub.backend.team.dto.CreateTeamRequest;
import com.workflowhub.backend.team.dto.TeamResponse;
import com.workflowhub.backend.team.dto.UpdateTeamRequest;
import com.workflowhub.backend.team.entity.Team;
import com.workflowhub.backend.team.entity.TeamStatus;
import com.workflowhub.backend.team.repository.TeamRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TeamServiceImpl implements com.workflowhub.backend.team.service.TeamService {

    private final TeamRepository teamRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService organizationAuthorizationService;

    public TeamServiceImpl(
            TeamRepository teamRepository,
            OrganizationRepository organizationRepository,
            UserRepository userRepository,
            SecurityContextService securityContextService,
            OrganizationAuthorizationService organizationAuthorizationService
    ) {
        this.teamRepository = teamRepository;
        this.organizationRepository = organizationRepository;
        this.userRepository = userRepository;
        this.securityContextService = securityContextService;
        this.organizationAuthorizationService = organizationAuthorizationService;
    }

    @Override
    public TeamResponse createTeam(CreateTeamRequest request) {

        // 1. Current authenticated user + organization
        Long userId = securityContextService.getCurrentUserId();
        Long organizationId = securityContextService.getCurrentOrganizationId();

        // 2. Only ORG_ADMIN / MANAGER can manage teams
        organizationAuthorizationService.requireManagerOrAdmin();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // 3. Find organization
        Organization organization = organizationRepository
                .findById(organizationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Organization not found"
                        )
                );

        // 4. Find creator
        User createdBy = userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        // 5. Normalize input
        String name = request.name().trim();
        String key = request.key().trim().toUpperCase();

        // 6. Check duplicate team name
        if (teamRepository.existsByOrganizationIdAndName(
                organizationId,
                name
        )) {
            throw new BusinessException(
                    "TEAM_NAME_ALREADY_EXISTS",
                    "A team with this name already exists"
            );
        }

        // 7. Check duplicate team key
        if (teamRepository.existsByOrganizationIdAndKey(
                organizationId,
                key
        )) {
            throw new BusinessException(
                    "TEAM_KEY_ALREADY_EXISTS",
                    "A team with this key already exists"
            );
        }

        // 8. Create team
        Team team = new Team(
                organization,
                createdBy,
                name,
                key,
                request.description(),
                TeamStatus.ACTIVE
        );

        // 9. Save
        Team savedTeam = teamRepository.save(team);

        // 10. Convert to response
        return toResponse(savedTeam);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TeamResponse> getTeams() {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        // User must have active membership
        organizationAuthorizationService.requireActiveMembership();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        return teamRepository
                .findAllByOrganizationId(organizationId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public TeamResponse getTeam(Long teamId) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        organizationAuthorizationService.requireActiveMembership();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        Team team = teamRepository
                .findByIdAndOrganizationId(teamId, organizationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found"
                        )
                );

        return toResponse(team);
    }

    @Override
    public TeamResponse updateTeam(
            Long teamId,
            UpdateTeamRequest request
    ) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        organizationAuthorizationService.requireManagerOrAdmin();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        // Find team only inside current organization
        Team team = teamRepository
                .findByIdAndOrganizationId(teamId, organizationId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found"
                        )
                );

        // Update name if supplied
        if (request.name() != null) {

            String name = request.name().trim();

            if (!name.equals(team.getName())
                    && teamRepository.existsByOrganizationIdAndName(
                    organizationId,
                    name
            )) {
                throw new BusinessException(
                        "TEAM_NAME_ALREADY_EXISTS",
                        "A team with this name already exists"
                );
            }

            team.setName(name);
        }

        // Update key if supplied
        if (request.key() != null) {

            String key = request.key().trim().toUpperCase();

            if (!key.equals(team.getKey())
                    && teamRepository.existsByOrganizationIdAndKey(
                    organizationId,
                    key
            )) {
                throw new BusinessException(
                        "TEAM_KEY_ALREADY_EXISTS",
                        "A team with this key already exists"
                );
            }

            team.setKey(key);
        }

        // Update description if supplied
        if (request.description() != null) {
            team.setDescription(request.description());
        }

        Team updatedTeam = teamRepository.save(team);

        return toResponse(updatedTeam);
    }

    @Override
    public TeamResponse activateTeam(Long teamId) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        organizationAuthorizationService.requireManagerOrAdmin();

        Team team = getTeamEntity(teamId, organizationId);

        team.setStatus(TeamStatus.ACTIVE);

        return toResponse(teamRepository.save(team));
    }

    @Override
    public TeamResponse deactivateTeam(Long teamId) {

        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        organizationAuthorizationService.requireManagerOrAdmin();

        Team team = getTeamEntity(teamId, organizationId);

        team.setStatus(TeamStatus.INACTIVE);

        return toResponse(teamRepository.save(team));
    }

    private Team getTeamEntity(
            Long teamId,
            Long organizationId
    ) {

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        return teamRepository
                .findByIdAndOrganizationId(
                        teamId,
                        organizationId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Team not found"
                        )
                );
    }

    private TeamResponse toResponse(Team team) {

        return new TeamResponse(
                team.getId(),
                team.getOrganization().getId(),
                team.getCreatedBy().getId(),
                team.getName(),
                team.getKey(),
                team.getDescription(),
                team.getStatus(),
                team.getCreatedAt(),
                team.getUpdatedAt()
        );
    }
}