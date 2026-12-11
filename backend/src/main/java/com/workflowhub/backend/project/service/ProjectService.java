package com.workflowhub.backend.project.service;

import com.workflowhub.backend.project.dto.CreateProjectRequest;
import com.workflowhub.backend.project.dto.ProjectOverviewResponse;
import com.workflowhub.backend.project.dto.ProjectResponse;
import com.workflowhub.backend.project.dto.UpdateProjectRequest;

import java.util.List;

public interface ProjectService {

    ProjectResponse createProject(
            CreateProjectRequest request
    );

    List<ProjectResponse> getProjects();

    ProjectResponse getProject(
            Long projectId
    );
    ProjectOverviewResponse getProjectOverview(Long projectId);

    ProjectResponse updateProject(
            Long projectId,
            UpdateProjectRequest request
    );

    ProjectResponse patchProject(
            Long projectId,
            UpdateProjectRequest request
    );

    void deleteProject(
            Long projectId
    );
}