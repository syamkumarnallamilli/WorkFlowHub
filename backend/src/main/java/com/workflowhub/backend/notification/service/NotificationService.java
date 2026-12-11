package com.workflowhub.backend.notification.service;

import com.workflowhub.backend.common.response.PagedResponse;
import com.workflowhub.backend.notification.dto.NotificationResponse;
import com.workflowhub.backend.notification.entity.NotificationType;
import com.workflowhub.backend.user.entity.User;

public interface NotificationService {

    /**
     * Persists a notification for the recipient. Joins the caller's
     * transaction so it is rolled back together with the business change.
     */
    void notifyUser(
            User recipient,
            NotificationType type,
            String title,
            String message
    );

    PagedResponse<NotificationResponse> getMyNotifications(
            boolean unreadOnly,
            int page,
            int size
    );

    long countMyUnread();

    /** Marks one of the CURRENT user's notifications as read. */
    void markRead(Long notificationId);

    /** Marks all of the current user's notifications as read. */
    int markAllRead();
}
