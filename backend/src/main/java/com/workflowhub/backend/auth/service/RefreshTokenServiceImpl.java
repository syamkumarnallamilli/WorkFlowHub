
package com.workflowhub.backend.auth.service;

import com.workflowhub.backend.auth.entity.RefreshToken;
import com.workflowhub.backend.auth.repository.RefreshTokenRepository;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.entity.UserStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;

@Service
public class RefreshTokenServiceImpl
        implements RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    /*
     * Refresh-token lifetime.
     *
     * Example:
     *
     * 604800 seconds = 7 days.
     */
    private final long refreshTokenExpiration;

    /*
     * SecureRandom generates cryptographically secure
     * unpredictable refresh-token values.
     */
    private final SecureRandom secureRandom =
            new SecureRandom();


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public RefreshTokenServiceImpl(
            RefreshTokenRepository refreshTokenRepository,
            @Value("${security.jwt.refresh-token-expiration}")
            long refreshTokenExpiration
    ) {
        this.refreshTokenRepository =
                refreshTokenRepository;

        this.refreshTokenExpiration =
                refreshTokenExpiration;
    }


    // =========================================================
    // CREATE REFRESH TOKEN
    // =========================================================

    /**
     * Creates a new refresh-token session.
     *
     * IMPORTANT:
     *
     * RefreshToken belongs only to the User/Session.
     *
     * It is NOT organization-specific.
     */
    @Override
    @Transactional
    public String createRefreshToken(
            User user
    ) {

        // ---------------------------------------------------------
        // 1. VALIDATE USER
        // ---------------------------------------------------------

        if (user == null) {

            throw new BusinessException(
                    "INVALID_REFRESH_TOKEN_USER",
                    "Refresh token user is required"
            );
        }

        // ---------------------------------------------------------
        // 2. USER MUST BE ACTIVE
        // ---------------------------------------------------------

        if (user.getStatus() != UserStatus.ACTIVE) {

            throw new BusinessException(
                    "ACCOUNT_NOT_ACTIVE",
                    "User account is not active"
            );
        }

        // ---------------------------------------------------------
        // 3. GENERATE SECURE RANDOM TOKEN
        // ---------------------------------------------------------

        /*
         * 64 random bytes = 512 bits of entropy.
         */
        byte[] randomBytes =
                new byte[64];

        secureRandom.nextBytes(
                randomBytes
        );

        // ---------------------------------------------------------
        // 4. CONVERT TO URL-SAFE TOKEN
        // ---------------------------------------------------------

        String rawToken =
                Base64.getUrlEncoder()
                        .withoutPadding()
                        .encodeToString(
                                randomBytes
                        );

        // ---------------------------------------------------------
        // 5. HASH TOKEN
        // ---------------------------------------------------------

        /*
         * NEVER store the raw refresh token.
         *
         * Database stores only SHA-256(token).
         */
        String tokenHash =
                hashToken(rawToken);

        // ---------------------------------------------------------
        // 6. CALCULATE EXPIRATION
        // ---------------------------------------------------------

        LocalDateTime expiresAt =
                LocalDateTime.now()
                        .plusSeconds(
                                refreshTokenExpiration
                        );

        // ---------------------------------------------------------
        // 7. CREATE REFRESH TOKEN ENTITY
        // ---------------------------------------------------------

        RefreshToken refreshToken =
                new RefreshToken(
                        user,
                        tokenHash,
                        expiresAt
                );

        // ---------------------------------------------------------
        // 8. SAVE
        // ---------------------------------------------------------

        refreshTokenRepository.save(
                refreshToken
        );

        // ---------------------------------------------------------
        // 9. RETURN RAW TOKEN
        // ---------------------------------------------------------

        /*
         * Raw token is returned only to the application layer.
         *
         * AuthController should place it inside an
         * HttpOnly + Secure cookie.
         */
        return rawToken;
    }


    // =========================================================
    // VALIDATE REFRESH TOKEN
    // =========================================================

    /**
     * Validates a refresh token without modifying it.
     *
     * Used when the caller only wants to check whether
     * a refresh token is currently valid.
     */
    @Override
    @Transactional(readOnly = true)
    public RefreshToken validateRefreshToken(
            String rawRefreshToken
    ) {

        // ---------------------------------------------------------
        // 1. VALIDATE INPUT
        // ---------------------------------------------------------

        validateRawRefreshToken(
                rawRefreshToken
        );

        // ---------------------------------------------------------
        // 2. HASH RAW TOKEN
        // ---------------------------------------------------------

        String tokenHash =
                hashToken(rawRefreshToken);

        // ---------------------------------------------------------
        // 3. FIND ACTIVE TOKEN
        // ---------------------------------------------------------

        RefreshToken refreshToken =
                refreshTokenRepository
                        .findByTokenHashAndRevokedAtIsNull(
                                tokenHash
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "INVALID_REFRESH_TOKEN",
                                        "Invalid refresh token"
                                )
                        );

        // ---------------------------------------------------------
        // 4. CHECK EXPIRATION
        // ---------------------------------------------------------

        if (refreshToken.isExpired()) {

            throw new BusinessException(
                    "REFRESH_TOKEN_EXPIRED",
                    "Refresh token has expired"
            );
        }

        // ---------------------------------------------------------
        // 5. CHECK USER STATUS
        // ---------------------------------------------------------

        User user =
                refreshToken.getUser();

        if (user == null
                || user.getStatus() != UserStatus.ACTIVE) {

            throw new BusinessException(
                    "INVALID_REFRESH_TOKEN",
                    "Invalid refresh token"
            );
        }

        // ---------------------------------------------------------
        // 6. RETURN VALID TOKEN
        // ---------------------------------------------------------

        return refreshToken;
    }


    // =========================================================
    // REVOKE REFRESH TOKEN
    // =========================================================

    /**
     * Revokes a refresh token.
     *
     * This operation is intentionally idempotent.
     *
     * If the token does not exist, nothing happens.
     *
     * If it is already revoked, nothing happens.
     */
    @Override
    @Transactional
    public void revokeRefreshToken(
            String rawRefreshToken
    ) {

        // ---------------------------------------------------------
        // 1. IGNORE EMPTY TOKEN
        // ---------------------------------------------------------

        if (rawRefreshToken == null
                || rawRefreshToken.isBlank()) {

            return;
        }

        // ---------------------------------------------------------
        // 2. HASH TOKEN
        // ---------------------------------------------------------

        String tokenHash =
                hashToken(rawRefreshToken);

        // ---------------------------------------------------------
        // 3. FIND TOKEN
        // ---------------------------------------------------------

        refreshTokenRepository
                .findByTokenHash(tokenHash)
                .ifPresent(refreshToken -> {

                    // -------------------------------------------------
                    // 4. REVOKE ONLY IF CURRENTLY ACTIVE
                    // -------------------------------------------------

                    if (!refreshToken.isRevoked()) {

                        refreshToken.setRevokedAt(
                                LocalDateTime.now()
                        );

                        refreshTokenRepository.save(
                                refreshToken
                        );
                    }
                });
    }


    // =========================================================
    // ROTATE REFRESH TOKEN
    // =========================================================

    /**
     * Rotates a refresh token securely.
     *
     * Flow:
     *
     * raw refresh token
     *          ↓
     * hash token
     *          ↓
     * acquire database row lock
     *          ↓
     * verify token is active
     *          ↓
     * verify expiration
     *          ↓
     * verify user
     *          ↓
     * revoke old token
     *          ↓
     * create new token
     *          ↓
     * return new raw token
     *
     * IMPORTANT:
     *
     * PESSIMISTIC_WRITE prevents two concurrent requests
     * from successfully rotating the same refresh token.
     */
    @Override
    @Transactional
    public String rotateRefreshToken(
            String rawRefreshToken
    ) {

        // ---------------------------------------------------------
        // 1. VALIDATE INPUT
        // ---------------------------------------------------------

        validateRawRefreshToken(
                rawRefreshToken
        );

        // ---------------------------------------------------------
        // 2. HASH TOKEN
        // ---------------------------------------------------------

        String tokenHash =
                hashToken(rawRefreshToken);

        // ---------------------------------------------------------
        // 3. LOCK TOKEN ROW
        // ---------------------------------------------------------

        /*
         * IMPORTANT:
         *
         * We intentionally DO NOT call:
         *
         * validateRefreshToken()
         *
         * here.
         *
         * validateRefreshToken() performs a normal read.
         *
         * Rotation requires a database row lock so that
         * concurrent requests cannot both rotate the same token.
         */
        RefreshToken oldToken =
                refreshTokenRepository
                        .findByTokenHashForUpdate(
                                tokenHash
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "INVALID_REFRESH_TOKEN",
                                        "Invalid refresh token"
                                )
                        );

        // ---------------------------------------------------------
        // 4. CHECK REVOCATION
        // ---------------------------------------------------------

        if (oldToken.isRevoked()) {

            /*
             * This is important for refresh-token rotation.
             *
             * If request A already rotated this token,
             * request B will acquire the row lock afterward
             * and see that the token is now revoked.
             *
             * Therefore request B fails.
             */
            throw new BusinessException(
                    "INVALID_REFRESH_TOKEN",
                    "Invalid refresh token"
            );
        }

        // ---------------------------------------------------------
        // 5. CHECK EXPIRATION
        // ---------------------------------------------------------

        if (oldToken.isExpired()) {

            throw new BusinessException(
                    "REFRESH_TOKEN_EXPIRED",
                    "Refresh token has expired"
            );
        }

        // ---------------------------------------------------------
        // 6. GET USER
        // ---------------------------------------------------------

        User user =
                oldToken.getUser();

        // ---------------------------------------------------------
        // 7. CHECK USER
        // ---------------------------------------------------------

        if (user == null
                || user.getStatus() != UserStatus.ACTIVE) {

            throw new BusinessException(
                    "INVALID_REFRESH_TOKEN",
                    "Invalid refresh token"
            );
        }

        // ---------------------------------------------------------
        // 8. REVOKE OLD TOKEN
        // ---------------------------------------------------------

        oldToken.setRevokedAt(
                LocalDateTime.now()
        );

        /*
         * Because the entity is managed inside the transaction,
         * explicit save is not strictly required.
         *
         * Keeping save() here makes the state transition explicit.
         */
        refreshTokenRepository.save(
                oldToken
        );

        // ---------------------------------------------------------
        // 9. CREATE NEW REFRESH TOKEN
        // ---------------------------------------------------------

        /*
         * The new refresh token belongs to the same User.
         *
         * There is intentionally NO organization relationship.
         */
        return createRefreshToken(
                user
        );
    }


    // =========================================================
    // RAW TOKEN VALIDATION
    // =========================================================

    /**
     * Validates the raw refresh-token input before hashing.
     */
    private void validateRawRefreshToken(
            String rawRefreshToken
    ) {

        if (rawRefreshToken == null
                || rawRefreshToken.isBlank()) {

            throw new BusinessException(
                    "INVALID_REFRESH_TOKEN",
                    "Invalid refresh token"
            );
        }
    }


    // =========================================================
    // SHA-256 HASH
    // =========================================================

    /**
     * Creates a SHA-256 hash of the raw refresh token.
     *
     * The database stores the resulting hash rather than
     * the raw token.
     */
    @Override
    @Transactional
    public void revokeAllForUser(
            Long userId
    ) {

        LocalDateTime now = LocalDateTime.now();

        for (RefreshToken refreshToken :
                refreshTokenRepository
                        .findAllByUserIdAndRevokedAtIsNull(userId)) {

            refreshToken.setRevokedAt(now);
            refreshTokenRepository.save(refreshToken);
        }
    }

    private String hashToken(
            String token
    ) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance(
                            "SHA-256"
                    );

            byte[] hash =
                    digest.digest(
                            token.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder hexString =
                    new StringBuilder(
                            hash.length * 2
                    );

            for (byte b : hash) {

                String hex =
                        Integer.toHexString(
                                0xff & b
                        );

                if (hex.length() == 1) {
                    hexString.append('0');
                }

                hexString.append(hex);
            }

            return hexString.toString();

        } catch (NoSuchAlgorithmException exception) {

            /*
             * SHA-256 is required by the Java platform.
             *
             * If it is unavailable, this is a server
             * configuration/runtime failure rather than a
             * user input problem.
             */
            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }
}
