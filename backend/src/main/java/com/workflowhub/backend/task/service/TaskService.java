package com.workflowhub.backend.task.service;

import com.workflowhub.backend.task.dto.AssignTaskRequest;
import com.workflowhub.backend.task.dto.CreateTaskRequest;
import com.workflowhub.backend.task.dto.TaskResponse;
import com.workflowhub.backend.task.dto.UpdateTaskRequest;

import com.workflowhub.backend.common.response.PagedResponse;

import java.util.List;

public interface TaskService {

    TaskResponse createTask(
            Long projectId,
            CreateTaskRequest request
    );

    PagedResponse<TaskResponse> getTasksPage(
            Long projectId,
            int page,
            int size
    );

    /** Tasks assigned to the current user in the current organization. */
    PagedResponse<TaskResponse> getMyTasksPage(
            int page,
            int size
    );

    List<TaskResponse> getTasks(
            Long projectId
    );

    TaskResponse getTask(
            Long projectId,
            Long taskId
    );

    TaskResponse updateTask(
            Long projectId,
            Long taskId,
            UpdateTaskRequest request
    );

    TaskResponse patchTask(
            Long projectId,
            Long taskId,
            UpdateTaskRequest request
    );

    TaskResponse assignTask(
        Long projectId,
        Long taskId,
        AssignTaskRequest request
);

    void deleteTask(
            Long projectId,
            Long taskId
    );
}