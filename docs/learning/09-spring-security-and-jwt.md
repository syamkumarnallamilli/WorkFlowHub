# 09 — Spring Security and JWT

## 1. What it means
Stateless authentication with short-lived access tokens and rotating refresh tokens.

## 2. Why WorkFlowHub needs it
Multi-tenant access must be decided per request; sessions on the server would not scale.

## 3. Real feature where it is used
Login, refresh, CSRF for cookie endpoints, 401 vs 403.

## 4. Source files
- `config/SecurityConfig.java`
- `auth/security/JwtAuthenticationFilter.java`
- `auth/service/RefreshTokenServiceImpl.java`

## 5. Code from the project
```java
// config/SecurityConfig.java
                                .exceptionHandling(handling -> handling
                                                .authenticationEntryPoint(
                                                                new HttpStatusEntryPoint(
                                                                                HttpStatus.UNAUTHORIZED)))

                                // =====================================================
                                // JWT FILTER
```

```java
// auth/service/RefreshTokenServiceImpl.java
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
```

## 6. How the code works internally
The filter reads the Bearer token and populates the security context. An `HttpStatusEntryPoint(401)` answers anonymous requests so a client can tell "refresh" from "forbidden". Refresh tokens are stored hashed; resetting a password revokes all of them.

## 7. Common mistakes
- Storing access tokens in localStorage (XSS).
- Returning 403 for expired tokens.
- Trusting role claims instead of re-reading membership.

## 8. Interview questions
1. Why keep the refresh token in an HttpOnly cookie?
2. What is refresh-token rotation?

## 9. Strong model answers
1. JavaScript cannot read it, limiting theft through XSS; CSRF protection covers the cookie endpoints.
2. Each refresh issues a new token and revokes the old one, so a stolen token can be used only once and reuse is detectable.

## 10. Practical exercise
Add a rate limit (for example 5 attempts per minute) to the login endpoint.
