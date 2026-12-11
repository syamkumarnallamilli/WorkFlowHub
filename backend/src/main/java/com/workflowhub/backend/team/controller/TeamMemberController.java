package com.workflowhub.backend.team.controller;

import com.workflowhub.backend.team.dto.AddTeamMemberRequest;
import com.workflowhub.backend.team.dto.TeamMemberResponse;
import com.workflowhub.backend.team.service.TeamMemberService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams/{teamId}/members")
public class TeamMemberController {

    private final TeamMemberService teamMemberService;

    public TeamMemberController(
            TeamMemberService teamMemberService
    ) {
        this.teamMemberService = teamMemberService;
    }

    @PostMapping
    public ResponseEntity<TeamMemberResponse> addMember(
            @PathVariable Long teamId,
            @Valid @RequestBody AddTeamMemberRequest request
    ) {

        TeamMemberResponse response =
                teamMemberService.addMember(
                        teamId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<TeamMemberResponse>> getMembers(
            @PathVariable Long teamId
    ) {

        return ResponseEntity.ok(
                teamMemberService.getMembers(teamId)
        );
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long teamId,
            @PathVariable Long userId
    ) {

        teamMemberService.removeMember(
                teamId,
                userId
        );

        return ResponseEntity.noContent().build();
    }
}