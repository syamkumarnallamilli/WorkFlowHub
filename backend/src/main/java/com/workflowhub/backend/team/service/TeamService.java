package com.workflowhub.backend.team.service;

import com.workflowhub.backend.team.dto.CreateTeamRequest;
import com.workflowhub.backend.team.dto.TeamResponse;
import com.workflowhub.backend.team.dto.UpdateTeamRequest;

import java.util.List;

public interface TeamService {

    TeamResponse createTeam(CreateTeamRequest request);

    List<TeamResponse> getTeams();

    TeamResponse getTeam(Long teamId);

    TeamResponse updateTeam(Long teamId, UpdateTeamRequest request);

    TeamResponse activateTeam(Long teamId);

    TeamResponse deactivateTeam(Long teamId);
}