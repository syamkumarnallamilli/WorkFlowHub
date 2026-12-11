package com.workflowhub.backend.team.dto;

import com.workflowhub.backend.team.entity.TeamMemberStatus;

import java.time.LocalDateTime;

public record TeamMemberResponse(

        Long teamMemberId,

        Long teamId,

        Long userId,

        String firstName,

        String lastName,

        String email,

        TeamMemberStatus status,

        LocalDateTime joinedAt

) {
}