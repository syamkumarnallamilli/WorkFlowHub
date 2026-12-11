package com.workflowhub.backend.auth.controller;

import com.workflowhub.backend.auth.dto.AuthResponse;
import com.workflowhub.backend.auth.dto.LoginRequest;
import com.workflowhub.backend.auth.dto.RegisterRequest;
import com.workflowhub.backend.auth.dto.ResendVerificationRequest;
import com.workflowhub.backend.auth.dto.UserResponse;
import com.workflowhub.backend.auth.dto.VerifyEmailRequest;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.auth.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final String REFRESH_COOKIE =
            "workflowhub_refresh";

    private final AuthService authService;

    private final SecurityContextService securityContextService;

    /*
     * Controlled by COOKIE_SECURE (app.cookie.secure).
     * Must be true in any HTTPS deployment.
     */
    private final boolean cookieSecure;

    public AuthController(
            AuthService authService,
            SecurityContextService securityContextService,
            @org.springframework.beans.factory.annotation.Value(
                    "${app.cookie.secure:false}"
            ) boolean cookieSecure
    ) {
        this.authService = authService;
        this.securityContextService = securityContextService;
        this.cookieSecure = cookieSecure;
    }

    // =========================================================
    // REGISTER
    // =========================================================

    /**
     * Creates a new WorkFlowHub user account.
     *
     * Registration creates ONLY the user account.
     *
     * It does not create:
     *
     * - Organization
     * - OrganizationLocation
     * - OrganizationMember
     * - Access token
     * - Refresh token
     *
     * Email verification must be completed first.
     */
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        AuthService.AuthResult result =
                authService.register(request);

        return ResponseEntity.ok(
                result.response()
        );
    }

    // =========================================================
    // VERIFY EMAIL
    // =========================================================

    @PostMapping("/verify-email")
    public ResponseEntity<UserResponse> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request
    ) {

        UserResponse response =
                authService.verifyEmail(request);

        return ResponseEntity.ok(response);
    }

    // =========================================================
    // RESEND VERIFICATION
    // =========================================================

    @PostMapping("/resend-verification")
    public ResponseEntity<Void> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request
    ) {

        authService.resendVerificationEmail(
                request.email()
        );

        /*
         * The service intentionally does not reveal
         * whether the email exists.
         */
        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // LOGIN
    // =========================================================

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletResponse response
    ) {

        AuthService.AuthResult result =
                authService.login(request);

        /*
         * The refresh token is user/session scoped.
         *
         * It is NOT organization scoped.
         */
        if (result.refreshToken() != null) {

            addRefreshCookie(
                    response,
                    result.refreshToken()
            );
        }

        return ResponseEntity.ok(
                result.response()
        );
    }

    // =========================================================
    // SELECT ORGANIZATION
    // =========================================================

    /**
     * Selects an organization for the current authenticated user.
     *
     * The user must already be authenticated with an
     * identity-only access token.
     *
     * Selecting an organization issues a new short-lived
     * organization-context access token.
     *
     * No new refresh token is created here.
     */
    @PostMapping("/organizations/{organizationId}/select")
    public ResponseEntity<AuthResponse> selectOrganization(
            @PathVariable Long organizationId
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        AuthService.AuthResult result =
                authService.selectOrganization(
                        userId,
                        organizationId
                );

        return ResponseEntity.ok(
                result.response()
        );
    }

    // =========================================================
    // REFRESH
    // =========================================================

    /**
     * Generates a new access token using the refresh token
     * stored in the HttpOnly cookie.
     *
     * Refresh tokens are user/session scoped and do not
     * contain organization authorization.
     */
    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(
                    name = REFRESH_COOKIE,
                    required = false
            )
            String refreshToken,
            HttpServletResponse response
    ) {

        if (refreshToken == null ||
                refreshToken.isBlank()) {

            return ResponseEntity
                    .status(401)
                    .build();
        }

        AuthService.AuthResult result =
                authService.refresh(refreshToken);

        /*
         * Refresh token rotation.
         *
         * Old token is revoked.
         * New token is stored in the cookie.
         */
        if (result.refreshToken() != null) {

            addRefreshCookie(
                    response,
                    result.refreshToken()
            );
        }

        return ResponseEntity.ok(
                result.response()
        );
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    /**
     * Logout does not require an access token.
     *
     * The access token may already be expired.
     *
     * The refresh token is revoked and its browser cookie
     * is deleted.
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(
                    name = REFRESH_COOKIE,
                    required = false
            )
            String refreshToken,
            HttpServletResponse response
    ) {

        authService.logout(refreshToken);

        clearRefreshCookie(response);

        return ResponseEntity.noContent().build();
    }

    // =========================================================
    // CURRENT USER
    // =========================================================

    /**
     * Returns information about the currently authenticated user.
     */
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me() {

        Long userId =
                securityContextService.getCurrentUserId();

        return ResponseEntity.ok(
                authService.getCurrentUser(userId)
        );
    }

    // =========================================================
    // REFRESH COOKIE
    // =========================================================

    private void addRefreshCookie(
            HttpServletResponse response,
            String refreshToken
    ) {

        if (refreshToken == null ||
                refreshToken.isBlank()) {

            return;
        }

        /*
         * Using the Servlet Cookie API here keeps the code
         * compatible with the current project.
         */
        jakarta.servlet.http.Cookie cookie =
                new jakarta.servlet.http.Cookie(
                        REFRESH_COOKIE,
                        refreshToken
                );

        /*
         * JavaScript cannot read the refresh token.
         */
        cookie.setHttpOnly(true);

        /*
         * Local development is HTTP (app.cookie.secure=false).
         *
         * Production must use HTTPS and COOKIE_SECURE=true.
         */
        cookie.setSecure(cookieSecure);

        cookie.setPath("/");

        /*
         * Seven days.
         */
        cookie.setMaxAge(
                7 * 24 * 60 * 60
        );

        response.addCookie(cookie);
    }

    // =========================================================
    // CLEAR REFRESH COOKIE
    // =========================================================

    private void clearRefreshCookie(
            HttpServletResponse response
    ) {

        jakarta.servlet.http.Cookie cookie =
                new jakarta.servlet.http.Cookie(
                        REFRESH_COOKIE,
                        ""
                );

        cookie.setHttpOnly(true);
        cookie.setSecure(cookieSecure);
        cookie.setPath("/");
        cookie.setMaxAge(0);

        response.addCookie(cookie);
    }
}