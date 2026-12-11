package com.workflowhub.backend.notification.service;

import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.common.response.PagedResponse;
import com.workflowhub.backend.notification.dto.NotificationResponse;
import com.workflowhub.backend.notification.entity.Notification;
import com.workflowhub.backend.notification.entity.NotificationType;
import com.workflowhub.backend.notification.repository.NotificationRepository;
import com.workflowhub.backend.user.entity.User;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final SecurityContextService securityContextService;

    public NotificationServiceImpl(
            NotificationRepository notificationRepository,
            SecurityContextService securityContextService
    ) {
        this.notificationRepository = notificationRepository;
        this.securityContextService = securityContextService;
    }

    @Override
    @Transactional
    public void notifyUser(
            User recipient,
            NotificationType type,
            String title,
            String message
    ) {

        if (recipient == null) {
            return;
        }

        notificationRepository.save(
                new Notification(
                        recipient,
                        type,
                        truncate(title, 200),
                        message == null ? "" : message
                )
        );
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<NotificationResponse> getMyNotifications(
            boolean unreadOnly,
            int page,
            int size
    ) {

        Long userId = securityContextService.getCurrentUserId();

        Pageable pageable =
                PageRequest.of(
                        Math.max(page, 0),
                        Math.min(Math.max(size, 1), 100),
                        Sort.by(Sort.Direction.DESC, "createdAt", "id")
                );

        return PagedResponse.from(
                (unreadOnly
                        ? notificationRepository
                                .findAllByUserIdAndReadFalse(userId, pageable)
                        : notificationRepository
                                .findAllByUserId(userId, pageable)
                ).map(this::toResponse)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public long countMyUnread() {
        return notificationRepository.countByUserIdAndReadFalse(
                securityContextService.getCurrentUserId()
        );
    }

    @Override
    @Transactional
    public void markRead(Long notificationId) {

        Long userId = securityContextService.getCurrentUserId();

        Notification notification =
                notificationRepository
                        .findById(notificationId)
                        .filter(found ->
                                found.getUser().getId().equals(userId)
                        )
                        // Other people's notifications look nonexistent.
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Notification not found"
                                )
                        );

        if (!notification.isRead()) {
            notification.markAsRead();
            notificationRepository.save(notification);
        }
    }

    @Override
    @Transactional
    public int markAllRead() {

        var unread =
                notificationRepository
                        .findAllByUserIdAndReadFalseOrderByCreatedAtDesc(
                                securityContextService.getCurrentUserId()
                        );

        for (Notification notification : unread) {
            notification.markAsRead();
        }

        notificationRepository.saveAll(unread);

        return unread.size();
    }

    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
