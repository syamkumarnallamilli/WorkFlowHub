package com.workflowhub.backend.project.repository;

import com.workflowhub.backend.project.entity.Project;
import com.workflowhub.backend.project.entity.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository
        extends JpaRepository<Project, Long> {

    List<Project> findAllByOrganizationId(
            Long organizationId
    );

    List<Project> findAllByOrganizationIdAndStatus(
            Long organizationId,
            ProjectStatus status
    );

    Optional<Project> findByIdAndOrganizationId(
            Long projectId,
            Long organizationId
    );
}