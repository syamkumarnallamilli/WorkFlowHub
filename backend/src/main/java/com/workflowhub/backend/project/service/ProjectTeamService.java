package com.workflowhub.backend.project.service;

import com.workflowhub.backend.project.dto.AddProjectTeamRequest;
import com.workflowhub.backend.project.dto.ProjectTeamResponse;

import java.util.List;

public interface ProjectTeamService {

    ProjectTeamResponse addTeam(
            Long projectId,
            AddProjectTeamRequest request
    );

    List<ProjectTeamResponse> getTeams(
            Long projectId
    );

    void removeTeam(
            Long projectId,
            Long teamId
    );
}