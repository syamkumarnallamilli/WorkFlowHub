package com.workflowhub.backend.auth.service;

import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.user.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {

    private static final String CLAIM_PLATFORM_ROLE = "platform_role";
    private static final String CLAIM_ORGANIZATION_ID = "org_id";
    private static final String CLAIM_ORGANIZATION_ROLE = "org_role";

    private final SecretKey secretKey;
    private final long accessTokenExpiration;

    public JwtService(
            @Value("${security.jwt.secret}") String secret,
            @Value("${security.jwt.access-token-expiration}") long accessTokenExpiration
    ) {
        this.secretKey = Keys.hmacShaKeyFor(
                secret.getBytes(StandardCharsets.UTF_8)
        );

        this.accessTokenExpiration = accessTokenExpiration;
    }

    /**
     * Creates a short-lived access token.
     *
     * Identity-only token:
     *
     * {
     *     sub: userId,
     *     platform_role: USER
     * }
     *
     * Organization-context token:
     *
     * {
     *     sub: userId,
     *     platform_role: USER,
     *     org_id: 10,
     *     org_role: MEMBER
     * }
     *
     * Organization ID and organization role must always
     * appear together.
     */
    public String generateAccessToken(
            User user,
            Long organizationId,
            String organizationRole
    ) {

        /*
         * Organization context must be all-or-nothing.
         */
        if ((organizationId == null) != (organizationRole == null)) {
            throw new IllegalArgumentException(
                    "Organization ID and organization role must be provided together"
            );
        }

        Map<String, Object> claims = new HashMap<>();

        /*
         * Global platform-level role.
         */
        claims.put(
                CLAIM_PLATFORM_ROLE,
                user.getPlatformRole().name()
        );

        /*
         * Optional organization context.
         */
        if (organizationId != null) {
            claims.put(
                    CLAIM_ORGANIZATION_ID,
                    organizationId
            );

            claims.put(
                    CLAIM_ORGANIZATION_ROLE,
                    organizationRole
            );
        }

        Date now = new Date();

        Date expiration = new Date(
                now.getTime() + accessTokenExpiration
        );

        return Jwts.builder()
                .claims(claims)
                .subject(user.getId().toString())
                .issuedAt(now)
                .expiration(expiration)
                .signWith(secretKey)
                .compact();
    }

    /**
     * Extracts authenticated user's ID.
     */
    public Long extractUserId(String token) {

        String subject =
                extractAllClaims(token).getSubject();

        if (subject == null || subject.isBlank()) {
            throw new IllegalArgumentException(
                    "JWT subject is missing"
            );
        }

        return Long.valueOf(subject);
    }

    /**
     * Extracts global platform role.
     */
    public String extractPlatformRole(String token) {

        String platformRole =
                extractAllClaims(token)
                        .get(CLAIM_PLATFORM_ROLE, String.class);

        if (platformRole == null || platformRole.isBlank()) {
            throw new IllegalArgumentException(
                    "JWT platform role is missing"
            );
        }

        return platformRole;
    }

    /**
     * Extracts organization ID.
     *
     * Returns null for an identity-only token.
     */
    public Long extractOrganizationId(String token) {

        Claims claims = extractAllClaims(token);

        Object organizationId =
                claims.get(CLAIM_ORGANIZATION_ID);

        if (organizationId == null) {
            return null;
        }

        if (organizationId instanceof Number number) {
            return number.longValue();
        }

        return Long.valueOf(
                organizationId.toString()
        );
    }

    /**
     * Extracts organization role.
     *
     * Returns null for an identity-only token.
     */
    public OrganizationRole extractOrganizationRole(
            String token
    ) {

        String role =
                extractAllClaims(token)
                        .get(
                                CLAIM_ORGANIZATION_ROLE,
                                String.class
                        );

        if (role == null) {
            return null;
        }

        return OrganizationRole.valueOf(role);
    }

    /**
     * Validates JWT signature, structure and expiration.
     */
    public boolean isValid(String token) {

        try {
            extractAllClaims(token);
            return true;

        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Parses and verifies the signed JWT.
     */
    public Claims extractAllClaims(String token) {

        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}