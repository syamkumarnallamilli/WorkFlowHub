package com.workflowhub.backend.project.dto;

import java.time.LocalDateTime;

public record ProjectTeamResponse(

        Long projectTeamId,

        Long projectId,

        Long teamId,

        String teamName,

        String teamKey,

        LocalDateTime joinedAt

) {
}