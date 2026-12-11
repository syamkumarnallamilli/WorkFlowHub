package com.workflowhub.backend.project.controller;

import com.workflowhub.backend.project.dto.AddProjectMemberRequest;
import com.workflowhub.backend.project.dto.ProjectMemberResponse;
import com.workflowhub.backend.project.service.ProjectMemberService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/members")
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    public ProjectMemberController(
            ProjectMemberService projectMemberService
    ) {
        this.projectMemberService = projectMemberService;
    }

    // =========================================================
    // ADD MEMBER
    // =========================================================

    @PostMapping
    public ResponseEntity<ProjectMemberResponse> addMember(
            @PathVariable Long projectId,
            @Valid @RequestBody AddProjectMemberRequest request
    ) {

        ProjectMemberResponse response =
                projectMemberService.addMember(
                        projectId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =========================================================
    // GET MEMBERS
    // =========================================================

    @GetMapping
    public ResponseEntity<List<ProjectMemberResponse>> getMembers(
            @PathVariable Long projectId
    ) {

        return ResponseEntity.ok(
                projectMemberService.getMembers(projectId)
        );
    }

    // =========================================================
    // REMOVE MEMBER
    // =========================================================

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long projectId,
            @PathVariable Long userId
    ) {

        projectMemberService.removeMember(
                projectId,
                userId
        );

        return ResponseEntity.noContent().build();
    }
}