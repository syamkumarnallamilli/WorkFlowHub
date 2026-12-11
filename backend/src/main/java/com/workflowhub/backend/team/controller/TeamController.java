package com.workflowhub.backend.team.controller;

import com.workflowhub.backend.team.dto.CreateTeamRequest;
import com.workflowhub.backend.team.dto.TeamResponse;
import com.workflowhub.backend.team.dto.UpdateTeamRequest;
import com.workflowhub.backend.team.service.TeamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    @PostMapping
    public ResponseEntity<TeamResponse> createTeam(
            @Valid @RequestBody CreateTeamRequest request
    ) {
        TeamResponse response = teamService.createTeam(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<TeamResponse>> getTeams() {

        return ResponseEntity.ok(
                teamService.getTeams()
        );
    }

    @GetMapping("/{teamId}")
    public ResponseEntity<TeamResponse> getTeam(
            @PathVariable Long teamId
    ) {
        return ResponseEntity.ok(
                teamService.getTeam(teamId)
        );
    }

    @PutMapping("/{teamId}")
    public ResponseEntity<TeamResponse> updateTeam(
            @PathVariable Long teamId,
            @Valid @RequestBody UpdateTeamRequest request
    ) {
        return ResponseEntity.ok(
                teamService.updateTeam(teamId, request)
        );
    }

    @PatchMapping("/{teamId}/activate")
    public ResponseEntity<TeamResponse> activateTeam(
            @PathVariable Long teamId
    ) {
        return ResponseEntity.ok(
                teamService.activateTeam(teamId)
        );
    }

    @PatchMapping("/{teamId}/deactivate")
    public ResponseEntity<TeamResponse> deactivateTeam(
            @PathVariable Long teamId
    ) {
        return ResponseEntity.ok(
                teamService.deactivateTeam(teamId)
        );
    }
}