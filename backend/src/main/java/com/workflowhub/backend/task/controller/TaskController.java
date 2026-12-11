package com.workflowhub.backend.task.controller;

import com.workflowhub.backend.common.response.PagedResponse;
import com.workflowhub.backend.task.dto.AssignTaskRequest;
import com.workflowhub.backend.task.dto.CreateTaskRequest;
import com.workflowhub.backend.task.dto.TaskResponse;
import com.workflowhub.backend.task.dto.UpdateTaskRequest;
import com.workflowhub.backend.task.service.TaskService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // =========================================================
    // CREATE TASK
    // =========================================================

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
            @PathVariable Long projectId,
            @Valid @RequestBody CreateTaskRequest request
    ) {

        TaskResponse response =
                taskService.createTask(
                        projectId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =========================================================
    // GET ALL TASKS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<TaskResponse>> getTasks(
            @PathVariable Long projectId
    ) {

        List<TaskResponse> response =
                taskService.getTasks(projectId);

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // GET ONE TASK
    // =========================================================

    /*
     * Paginated list. page is zero-based; size is capped at 100.
     */
    @GetMapping("/page")
    public ResponseEntity<PagedResponse<TaskResponse>> getTasksPage(
            @PathVariable Long projectId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {

        return ResponseEntity.ok(
                taskService.getTasksPage(projectId, page, size)
        );
    }

    @GetMapping("/{taskId}")
    public ResponseEntity<TaskResponse> getTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {

        TaskResponse response =
                taskService.getTask(
                        projectId,
                        taskId
                );

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // PUT - FULL UPDATE
    // =========================================================

    @PutMapping("/{taskId}")
    public ResponseEntity<TaskResponse> updateTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @Valid @RequestBody UpdateTaskRequest request
    ) {

        TaskResponse response =
                taskService.updateTask(
                        projectId,
                        taskId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // PATCH - PARTIAL UPDATE
    // =========================================================

    @PatchMapping("/{taskId}")
    public ResponseEntity<TaskResponse> patchTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId,
            @RequestBody UpdateTaskRequest request
    ) {

        TaskResponse response =
                taskService.patchTask(
                        projectId,
                        taskId,
                        request
                );

        return ResponseEntity.ok(response);
    }
@PatchMapping("/{taskId}/assignee")
public ResponseEntity<TaskResponse> assignTask(
        @PathVariable Long projectId,
        @PathVariable Long taskId,
        @Valid @RequestBody AssignTaskRequest request
) {
    return ResponseEntity.ok(
            taskService.assignTask(
                    projectId,
                    taskId,
                    request
            )
    );
}
    // =========================================================
    // DELETE TASK
    // =========================================================

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(
            @PathVariable Long projectId,
            @PathVariable Long taskId
    ) {

        taskService.deleteTask(
                projectId,
                taskId
        );

        return ResponseEntity.noContent().build();
    }
}