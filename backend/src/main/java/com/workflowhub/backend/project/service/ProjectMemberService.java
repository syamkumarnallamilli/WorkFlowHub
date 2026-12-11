package com.workflowhub.backend.project.service;

import com.workflowhub.backend.project.dto.AddProjectMemberRequest;
import com.workflowhub.backend.project.dto.ProjectMemberResponse;

import java.util.List;

public interface ProjectMemberService {

    ProjectMemberResponse addMember(
            Long projectId,
            AddProjectMemberRequest request
    );

    List<ProjectMemberResponse> getMembers(
            Long projectId
    );

    void removeMember(
            Long projectId,
            Long userId
    );
}