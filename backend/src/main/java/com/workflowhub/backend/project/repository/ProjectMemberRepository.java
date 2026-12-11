package com.workflowhub.backend.project.repository;

import com.workflowhub.backend.project.entity.ProjectMember;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, Long> {

    // ============================================================
    // FIND SPECIFIC PROJECT MEMBER
    // ============================================================

    Optional<ProjectMember> findByProjectIdAndUserId(
            Long projectId,
            Long userId
    );

    // ============================================================
    // FIND ALL MEMBERS OF A PROJECT
    // ============================================================

    List<ProjectMember> findAllByProjectId(
            Long projectId
    );

    // ============================================================
    // FIND ALL PROJECT MEMBERSHIPS OF A USER
    // ============================================================

    List<ProjectMember> findAllByUserId(
            Long userId
    );

    // ============================================================
    // CHECK PROJECT MEMBERSHIP
    // ============================================================

    boolean existsByProjectIdAndUserId(
            Long projectId,
            Long userId
    );
}