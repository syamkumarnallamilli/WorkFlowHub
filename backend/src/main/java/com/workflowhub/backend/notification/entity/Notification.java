package com.workflowhub.backend.notification.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

@Entity
@Table(
        name = "notifications",
        indexes = {
                @Index(
                        name = "idx_notifications_user",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_notifications_user_read",
                        columnList = "user_id, is_read"
                )
        }
)
public class Notification extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_notifications_user"
            )
    )
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 50
    )
    private NotificationType type;

    @Column(
            nullable = false,
            length = 200
    )
    private String title;

    @Column(
            nullable = false,
            columnDefinition = "TEXT"
    )
    private String message;

    @Column(
            name = "is_read",
            nullable = false
    )
    private boolean read;

    protected Notification() {
    }

    public Notification(
            User user,
            NotificationType type,
            String title,
            String message
    ) {
        this.user = user;
        this.type = type;
        this.title = title;
        this.message = message;
        this.read = false;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public NotificationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public boolean isRead() {
        return read;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void markAsRead() {
        this.read = true;
    }
}