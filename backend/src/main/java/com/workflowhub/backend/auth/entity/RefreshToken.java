package com.workflowhub.backend.auth.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import com.workflowhub.backend.user.entity.User;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "refresh_tokens",
        indexes = {
                @Index(
                        name = "idx_refresh_tokens_user_id",
                        columnList = "user_id"
                )
        }
)
public class RefreshToken extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /*
     * The user who owns this refresh-token session.
     *
     * IMPORTANT:
     *
     * RefreshToken is intentionally NOT connected
     * to Organization.
     *
     * A user can belong to multiple organizations,
     * and the same refresh session can be used
     * independently of organization context.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "user_id",
            nullable = false,
            foreignKey = @ForeignKey(
                    name = "fk_refresh_tokens_user"
            )
    )
    private User user;

    /*
     * SHA-256 hash of the actual refresh token.
     *
     * The raw refresh token is never stored
     * in the database.
     */
    @Column(
            name = "token_hash",
            nullable = false,
            length = 64,
            unique = true
    )
    private String tokenHash;

    /*
     * Time after which this refresh token
     * can no longer be used.
     */
    @Column(
            name = "expires_at",
            nullable = false
    )
    private LocalDateTime expiresAt;

    /*
     * NULL     -> token is active
     * NOT NULL -> token has been revoked
     */
    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    /*
     * Required by JPA.
     */
    protected RefreshToken() {
    }

    public RefreshToken(
            User user,
            String tokenHash,
            LocalDateTime expiresAt
    ) {
        this.user = user;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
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

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }

    public boolean isRevoked() {
        return revokedAt != null;
    }

    public boolean isExpired() {
        return !LocalDateTime.now().isBefore(expiresAt);
    }
}