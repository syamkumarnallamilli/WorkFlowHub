package com.workflowhub.backend.project.repository;

import com.workflowhub.backend.project.entity.ProjectTeam;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectTeamRepository
        extends JpaRepository<ProjectTeam, Long> {

    Optional<ProjectTeam> findByProjectIdAndTeamId(
            Long projectId,
            Long teamId
    );

    List<ProjectTeam> findAllByProjectId(
            Long projectId
    );

    List<ProjectTeam> findAllByTeamId(
            Long teamId
    );

    boolean existsByProjectIdAndTeamId(
            Long projectId,
            Long teamId
    );
}