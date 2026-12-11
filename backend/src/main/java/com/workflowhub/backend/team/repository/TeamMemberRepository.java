package com.workflowhub.backend.team.repository;

import com.workflowhub.backend.team.entity.TeamMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TeamMemberRepository
        extends JpaRepository<TeamMember, Long> {

    Optional<TeamMember> findByTeamIdAndUserId(
            Long teamId,
            Long userId
    );

    List<TeamMember> findAllByTeamId(
            Long teamId
    );

    List<TeamMember> findAllByUserId(
            Long userId
    );

    boolean existsByTeamIdAndUserId(
            Long teamId,
            Long userId
    );
}