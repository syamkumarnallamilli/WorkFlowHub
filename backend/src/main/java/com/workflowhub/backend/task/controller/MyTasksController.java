package com.workflowhub.backend.task.controller;

import com.workflowhub.backend.common.response.PagedResponse;
import com.workflowhub.backend.task.dto.TaskResponse;
import com.workflowhub.backend.task.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** "My work": tasks assigned to the current user, across projects. */
@RestController
@RequestMapping("/api/tasks")
public class MyTasksController {

    private final TaskService taskService;

    public MyTasksController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping("/mine")
    public ResponseEntity<PagedResponse<TaskResponse>> myTasks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(
                taskService.getMyTasksPage(page, size)
        );
    }
}
