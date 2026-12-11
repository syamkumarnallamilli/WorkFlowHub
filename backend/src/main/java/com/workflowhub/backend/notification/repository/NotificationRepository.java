package com.workflowhub.backend.notification.repository;

import com.workflowhub.backend.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    Page<Notification> findAllByUserId(
            Long userId,
            Pageable pageable
    );

    Page<Notification> findAllByUserIdAndReadFalse(
            Long userId,
            Pageable pageable
    );

    long countByUserIdAndReadFalse(
            Long userId
    );

    List<Notification> findAllByUserIdOrderByCreatedAtDesc(
            Long userId
    );

    List<Notification> findAllByUserIdAndReadFalseOrderByCreatedAtDesc(
            Long userId
    );
}