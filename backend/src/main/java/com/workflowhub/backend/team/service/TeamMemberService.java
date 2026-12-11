package com.workflowhub.backend.team.service;

import com.workflowhub.backend.team.dto.AddTeamMemberRequest;
import com.workflowhub.backend.team.dto.TeamMemberResponse;

import java.util.List;

public interface TeamMemberService {

    TeamMemberResponse addMember(
            Long teamId,
            AddTeamMemberRequest request
    );

    List<TeamMemberResponse> getMembers(
            Long teamId
    );

    void removeMember(
            Long teamId,
            Long userId
    );
}