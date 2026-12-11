package com.workflowhub.backend.task.repository;

import com.workflowhub.backend.task.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface CommentRepository
        extends JpaRepository<Comment, Long> {

    Page<Comment> findAllByTaskId(
            Long taskId,
            Pageable pageable
    );

    List<Comment> findAllByTaskId(
            Long taskId
    );

    List<Comment> findAllByUserId(
            Long userId
    );
}