package com.workflowhub.backend.verification.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "verification_tokens",
        indexes = {
                @Index(
                        name = "idx_verification_tokens_user_id",
                        columnList = "user_id"
                ),
                @Index(
                        name = "idx_verification_tokens_token_hash",
                        columnList = "token_hash",
                        unique = true
                ),
                @Index(
                        name = "idx_verification_tokens_expires_at",
                        columnList = "expires_at"
                )
        }
)
public class VerificationToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_verification_tokens_user"
            )
    )
    private User user;

    @Column(
            name = "token_hash",
            nullable = false,
            length = 64,
            unique = true
    )
    private String tokenHash;

    @Enumerated(EnumType.STRING)
    @Column(
            nullable = false,
            length = 30
    )
    private VerificationTokenType type;

    @Column(
            name = "expires_at",
            nullable = false
    )
    private LocalDateTime expiresAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(
            name = "attempt_count",
            nullable = false
    )
    private int attemptCount = 0;

    protected VerificationToken() {
    }

    public VerificationToken(
            User user,
            String tokenHash,
            VerificationTokenType type,
            LocalDateTime expiresAt
    ) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.type = type;
        this.expiresAt = expiresAt;
        this.attemptCount = 0;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public String getTokenHash() {
        return tokenHash;
    }

    public VerificationTokenType getType() {
        return type;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public int getAttemptCount() {
        return attemptCount;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public void incrementAttemptCount() {
        this.attemptCount++;
    }

    public boolean isUsed() {
        return usedAt != null;
    }

    public boolean isExpired() {
        return !LocalDateTime.now().isBefore(expiresAt);
    }

    public boolean hasExceededMaxAttempts(int maxAttempts) {
        return attemptCount >= maxAttempts;
    }
}