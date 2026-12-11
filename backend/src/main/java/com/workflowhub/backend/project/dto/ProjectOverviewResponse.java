package com.workflowhub.backend.project.dto;

import com.workflowhub.backend.task.dto.TaskResponse;

import java.util.List;

public record ProjectOverviewResponse(

        ProjectResponse project,

        long memberCount,

        List<ProjectMemberResponse> members,

        long taskCount,

        List<TaskResponse> tasks
) {
}