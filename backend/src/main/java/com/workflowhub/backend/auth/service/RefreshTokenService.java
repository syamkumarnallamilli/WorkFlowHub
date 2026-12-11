package com.workflowhub.backend.auth.service;

import com.workflowhub.backend.auth.entity.RefreshToken;
import com.workflowhub.backend.user.entity.User;

public interface RefreshTokenService {

    /*
     * Creates a refresh-token session for the user.
     *
     * IMPORTANT:
     *
     * No Organization parameter.
     *
     * Refresh tokens are organization-independent.
     */
    String createRefreshToken(
            User user
    );

    /*
     * Validates the raw refresh token and
     * returns its database session.
     */
    RefreshToken validateRefreshToken(
            String refreshToken
    );

    /*
     * Revokes the supplied refresh token.
     */
    void revokeRefreshToken(
            String refreshToken
    );

    /*
     * Revokes every active refresh token of the user
     * (used after a password reset).
     */
    void revokeAllForUser(
            Long userId
    );

    /*
     * Rotates the refresh token.
     *
     * Old token:
     * ACTIVE → REVOKED
     *
     * New token:
     * CREATED
     */
    String rotateRefreshToken(
            String refreshToken
    );
}