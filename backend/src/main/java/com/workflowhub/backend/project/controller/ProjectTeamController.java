package com.workflowhub.backend.project.controller;

import com.workflowhub.backend.project.dto.AddProjectTeamRequest;
import com.workflowhub.backend.project.dto.ProjectTeamResponse;
import com.workflowhub.backend.project.service.ProjectTeamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/teams")
public class ProjectTeamController {

    private final ProjectTeamService projectTeamService;

    public ProjectTeamController(
            ProjectTeamService projectTeamService
    ) {
        this.projectTeamService = projectTeamService;
    }

    @PostMapping
    public ResponseEntity<ProjectTeamResponse> addTeam(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectTeamRequest request
    ) {

        ProjectTeamResponse response =
                projectTeamService.addTeam(
                        projectId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ProjectTeamResponse>> getTeams(
            @PathVariable Long projectId
    ) {

        return ResponseEntity.ok(
                projectTeamService.getTeams(projectId)
        );
    }

    @DeleteMapping("/{teamId}")
    public ResponseEntity<Void> removeTeam(
            @PathVariable Long projectId,
            @PathVariable Long teamId
    ) {

        projectTeamService.removeTeam(
                projectId,
                teamId
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}