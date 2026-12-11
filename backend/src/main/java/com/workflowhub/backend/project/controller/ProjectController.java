package com.workflowhub.backend.project.controller;

import com.workflowhub.backend.project.dto.CreateProjectRequest;
import com.workflowhub.backend.project.dto.ProjectOverviewResponse;
import com.workflowhub.backend.project.dto.ProjectResponse;
import com.workflowhub.backend.project.dto.UpdateProjectRequest;
import com.workflowhub.backend.project.service.ProjectService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(
            ProjectService projectService
    ) {
        this.projectService = projectService;
    }

    // =========================================================
    // CREATE
    // =========================================================

    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            @Valid @RequestBody CreateProjectRequest request
    ) {

        ProjectResponse response =
                projectService.createProject(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =========================================================
    // GET ALL
    // =========================================================

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects() {

        return ResponseEntity.ok(
                projectService.getProjects()
        );
    }

    // =========================================================
    // GET ONE
    // =========================================================

    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProject(
            @PathVariable Long projectId
    ) {

            return ResponseEntity.ok(
                            projectService.getProject(projectId));
    }

    
// =========================================================
// GET PROJECT OVERVIEW
// =========================================================

@GetMapping("/{projectId}/overview")
public ResponseEntity<ProjectOverviewResponse> getProjectOverview(
        @PathVariable Long projectId
) {

    return ResponseEntity.ok(
            projectService.getProjectOverview(projectId)
    );
}

    // =========================================================
    // PUT
    // =========================================================

    @PutMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request
    ) {

        return ResponseEntity.ok(
                projectService.updateProject(
                        projectId,
                        request
                )
        );
    }

    // =========================================================
    // PATCH
    // =========================================================

    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> patchProject(
            @PathVariable Long projectId,
            @Valid @RequestBody UpdateProjectRequest request
    ) {

        return ResponseEntity.ok(
                projectService.patchProject(
                        projectId,
                        request
                )
        );
    }

    // =========================================================
    // DELETE
    // =========================================================

    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            @PathVariable Long projectId
    ) {

        projectService.deleteProject(projectId);

        return ResponseEntity.noContent().build();
    }
}