package com.workflowhub.backend.auth.service;

import com.workflowhub.backend.auth.dto.AuthResponse;
import com.workflowhub.backend.auth.dto.LoginRequest;
import com.workflowhub.backend.auth.dto.OrganizationContextResponse;
import com.workflowhub.backend.auth.dto.RegisterRequest;
import com.workflowhub.backend.auth.dto.UserResponse;
import com.workflowhub.backend.auth.dto.VerifyEmailRequest;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.entity.UserStatus;
import com.workflowhub.backend.user.repository.UserRepository;
import com.workflowhub.backend.verification.service.VerificationTokenService;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final VerificationTokenService verificationTokenService;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public AuthService(
            UserRepository userRepository,
            VerificationTokenService verificationTokenService,
            OrganizationMemberRepository organizationMemberRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService
    ) {
        this.userRepository = userRepository;
        this.verificationTokenService = verificationTokenService;
        this.organizationMemberRepository =
                organizationMemberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    // =========================================================
    // INTERNAL AUTH RESULT
    // =========================================================

    /**
     * Internal authentication result.
     *
     * AuthResponse:
     *      Returned to the frontend.
     *
     * refreshToken:
     *      Returned separately so AuthController can store it
     *      inside an HttpOnly cookie.
     */
    public record AuthResult(
            AuthResponse response,
            String refreshToken
    ) {
    }

    // =========================================================
    // REGISTER
    // =========================================================

    /**
     * Creates a WorkFlowHub user account.
     *
     * Registration creates ONLY the user.
     *
     * It does NOT create:
     *
     * - Organization
     * - OrganizationLocation
     * - OrganizationMember
     * - Access token
     * - Refresh token
     */
    @Transactional
    public AuthResult register(RegisterRequest request) {

        // ---------------------------------------------------------
        // 1. NORMALIZE USERNAME
        // ---------------------------------------------------------

        String username =
                normalizeUsername(request.username());

        // ---------------------------------------------------------
        // 2. CHECK DUPLICATE USERNAME
        // ---------------------------------------------------------

        if (userRepository.existsByUsername(username)) {
            throw new BusinessException(
                    "USERNAME_ALREADY_EXISTS",
                    "Username is already in use"
            );
        }

        // ---------------------------------------------------------
        // 3. NORMALIZE EMAIL
        // ---------------------------------------------------------

        String email =
                normalizeEmail(request.email());

        // ---------------------------------------------------------
        // 4. CHECK DUPLICATE EMAIL
        // ---------------------------------------------------------

        if (userRepository.existsByEmail(email)) {
            throw new BusinessException(
                    "EMAIL_ALREADY_EXISTS",
                    "An account with this email already exists"
            );
        }

        // ---------------------------------------------------------
        // 5. VALIDATE PASSWORD
        // ---------------------------------------------------------

        if (request.password() == null
                || request.password().isBlank()) {

            throw new BusinessException(
                    "INVALID_PASSWORD",
                    "Password is required"
            );
        }

        // ---------------------------------------------------------
        // 6. VALIDATE FIRST NAME
        // ---------------------------------------------------------

        if (request.firstName() == null
                || request.firstName().isBlank()) {

            throw new BusinessException(
                    "INVALID_FIRST_NAME",
                    "First name is required"
            );
        }

        String firstName =
                request.firstName().trim();

        // ---------------------------------------------------------
        // 7. NORMALIZE LAST NAME
        // ---------------------------------------------------------

        /*
         * Last name is optional.
         */
        String lastName =
                request.lastName() == null
                        ? null
                        : request.lastName().trim();

        // ---------------------------------------------------------
        // 8. HASH PASSWORD
        // ---------------------------------------------------------

        String passwordHash =
                passwordEncoder.encode(
                        request.password()
                );

        // ---------------------------------------------------------
        // 9. CREATE USER
        // ---------------------------------------------------------

        User user = new User(
                email,
                username,
                passwordHash,
                firstName,
                lastName
        );

        // ---------------------------------------------------------
        // 10. SAVE USER
        // ---------------------------------------------------------

        User savedUser =
                userRepository.save(user);

        // ---------------------------------------------------------
        // 11. CREATE EMAIL VERIFICATION OTP
        // ---------------------------------------------------------

        String otp =
                verificationTokenService
                        .createEmailVerificationToken(
                                savedUser
                        );

        // ---------------------------------------------------------
        // 12. DEVELOPMENT ONLY
        // ---------------------------------------------------------

        /*
         * TEMPORARY DEVELOPMENT BEHAVIOR.
         *
         * Do NOT keep OTP logging in production.
         *
         * Production flow:
         *
         * AuthService
         *      ↓
         * VerificationEmailService
         *      ↓
         * Email Provider
         *      ↓
         * User
         *
         * OTP must never be returned in the API response.
         */
        System.out.println(
                "WORKFLOWHUB DEVELOPMENT OTP"
        );

        System.out.println(
                "Email: " + savedUser.getEmail()
        );

        System.out.println(
                "OTP: " + otp
        );

        // ---------------------------------------------------------
        // 13. BUILD RESPONSE
        // ---------------------------------------------------------

        UserResponse userResponse =
                toUserResponse(savedUser);

        AuthResponse response =
                new AuthResponse(
                        null,
                        userResponse,
                        List.of()
                );

        // ---------------------------------------------------------
        // 14. RETURN
        // ---------------------------------------------------------

        return new AuthResult(
                response,
                null
        );
    }

    // =========================================================
    // VERIFY EMAIL
    // =========================================================

    /**
     * Verifies the user's email address using an OTP.
     *
     * Flow:
     *
     * Email + OTP
     *      ↓
     * Find User
     *      ↓
     * Check verification state
     *      ↓
     * Verify OTP
     *      ↓
     * Mark OTP as used
     *      ↓
     * Mark email as verified
     *      ↓
     * Transaction commits
     */
    @Transactional
    public UserResponse verifyEmail(
            VerifyEmailRequest request
    ) {

        // ---------------------------------------------------------
        // 1. NORMALIZE EMAIL
        // ---------------------------------------------------------

        String email =
                normalizeEmail(request.email());

        // ---------------------------------------------------------
        // 2. VALIDATE OTP INPUT
        // ---------------------------------------------------------

        if (request.otp() == null
                || request.otp().isBlank()) {

            throw new BusinessException(
                    "INVALID_VERIFICATION_REQUEST",
                    "Invalid email or verification code"
            );
        }

        // ---------------------------------------------------------
        // 3. FIND USER
        // ---------------------------------------------------------

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "INVALID_VERIFICATION_REQUEST",
                                        "Invalid email or verification code"
                                )
                        );

        // ---------------------------------------------------------
        // 4. CHECK VERIFICATION STATE
        // ---------------------------------------------------------

        if (user.isEmailVerified()) {

            throw new BusinessException(
                    "EMAIL_ALREADY_VERIFIED",
                    "Email is already verified"
            );
        }

        // ---------------------------------------------------------
        // 5. VERIFY OTP
        // ---------------------------------------------------------

        /*
         * VerificationTokenService handles:
         *
         * - OTP format
         * - OTP hashing
         * - token lookup
         * - token ownership
         * - expiration
         * - used state
         * - attempt limit
         */
        var verificationToken =
                verificationTokenService
                        .verifyEmailVerificationToken(
                                user,
                                request.otp()
                        );

        // ---------------------------------------------------------
        // 6. MARK OTP AS USED
        // ---------------------------------------------------------

        verificationToken.setUsedAt(
                LocalDateTime.now()
        );

        // ---------------------------------------------------------
        // 7. MARK EMAIL AS VERIFIED
        // ---------------------------------------------------------

        user.setEmailVerified(true);

        // ---------------------------------------------------------
        // 8. SAVE USER
        // ---------------------------------------------------------

        userRepository.save(user);

        /*
         * Both changes are part of the same transaction:
         *
         * VerificationToken.usedAt
         * +
         * User.emailVerified
         *
         * If the transaction fails, both changes roll back.
         */

        // ---------------------------------------------------------
        // 9. RETURN SAFE RESPONSE
        // ---------------------------------------------------------

        return toUserResponse(user);
    }

    // =========================================================
    // RESEND EMAIL VERIFICATION
    // =========================================================

    /**
     * Resends an email verification OTP.
     *
     * Unknown email:
     *      Do nothing.
     *
     * Already verified:
     *      Do nothing.
     *
     * Unverified user:
     *      Generate a new OTP.
     *
     * IMPORTANT:
     *
     * Rate limiting must be added before allowing unlimited
     * resend requests.
     */
    @Transactional
    public void resendVerificationEmail(
            String email
    ) {

        // ---------------------------------------------------------
        // 1. NORMALIZE EMAIL
        // ---------------------------------------------------------

        String normalizedEmail =
                normalizeEmail(email);

        // ---------------------------------------------------------
        // 2. FIND USER
        // ---------------------------------------------------------

        var optionalUser =
                userRepository.findByEmail(
                        normalizedEmail
                );

        /*
         * Do not reveal whether the email exists.
         *
         * This prevents account enumeration.
         */
        if (optionalUser.isEmpty()) {
            return;
        }

        User user =
                optionalUser.get();

        // ---------------------------------------------------------
        // 3. CHECK VERIFICATION STATE
        // ---------------------------------------------------------

        if (user.isEmailVerified()) {
            return;
        }

        // ---------------------------------------------------------
        // 4. CREATE NEW OTP
        // ---------------------------------------------------------

        String otp =
                verificationTokenService
                        .resendEmailVerificationToken(
                                user
                        );

        // ---------------------------------------------------------
        // 5. DEVELOPMENT ONLY
        // ---------------------------------------------------------

        /*
         * TEMPORARY ONLY.
         *
         * Replace this with an email service before production.
         */
        System.out.println(
                "WORKFLOWHUB DEVELOPMENT OTP"
        );

        System.out.println(
                "Email: " + user.getEmail()
        );

        System.out.println(
                "OTP: " + otp
        );
    }

    // =========================================================
    // LOGIN
    // =========================================================

    /**
     * Authenticates an existing WorkFlowHub user.
     *
     * Flow:
     *
     * Email
     *      ↓
     * User
     *      ↓
     * Account status
     *      ↓
     * Password
     *      ↓
     * Email verification
     *      ↓
     * Active memberships
     *      ↓
     * Access token
     *      ↓
     * User/session refresh token
     */
    @Transactional
    public AuthResult login(
            LoginRequest request
    ) {

        // ---------------------------------------------------------
        // 1. NORMALIZE EMAIL
        // ---------------------------------------------------------

        String email =
                normalizeEmail(request.email());

        // ---------------------------------------------------------
        // 2. VALIDATE PASSWORD INPUT
        // ---------------------------------------------------------

        if (request.password() == null
                || request.password().isBlank()) {

            throw new BusinessException(
                    "INVALID_CREDENTIALS",
                    "Invalid email or password"
            );
        }

        // ---------------------------------------------------------
        // 3. FIND USER
        // ---------------------------------------------------------

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "INVALID_CREDENTIALS",
                                        "Invalid email or password"
                                )
                        );

        // ---------------------------------------------------------
        // 4. CHECK ACCOUNT STATUS
        // ---------------------------------------------------------

        validateUserStatus(user);

        // ---------------------------------------------------------
        // 5. CHECK PASSWORD
        // ---------------------------------------------------------

        if (!passwordEncoder.matches(
                request.password(),
                user.getPasswordHash()
        )) {

            throw new BusinessException(
                    "INVALID_CREDENTIALS",
                    "Invalid email or password"
            );
        }

        // ---------------------------------------------------------
        // 6. CHECK EMAIL VERIFICATION
        // ---------------------------------------------------------

        if (!user.isEmailVerified()) {

            throw new BusinessException(
                    "EMAIL_NOT_VERIFIED",
                    "Email address is not verified"
            );
        }

        // ---------------------------------------------------------
        // 7. FIND ACTIVE ORGANIZATION MEMBERSHIPS
        // ---------------------------------------------------------

        /*
         * Ask the database for ACTIVE memberships directly.
         *
         * This is better than loading every membership and
         * filtering in Java.
         */
        List<OrganizationMember> activeMembers =
                organizationMemberRepository
                        .findByUserIdAndStatus(
                                user.getId(),
                                OrganizationMemberStatus.ACTIVE
                        );

        // ---------------------------------------------------------
        // 8. CONVERT ORGANIZATIONS TO DTOs
        // ---------------------------------------------------------

        List<OrganizationContextResponse> organizations =
                activeMembers
                        .stream()
                        .map(this::toOrganizationResponse)
                        .toList();

        // ---------------------------------------------------------
        // 9. DETERMINE ACCESS TOKEN CONTEXT
        // ---------------------------------------------------------

        String accessToken;

        // ---------------------------------------------------------
        // CASE 1: EXACTLY ONE ACTIVE ORGANIZATION
        // ---------------------------------------------------------

        if (activeMembers.size() == 1) {

            OrganizationMember member =
                    activeMembers.get(0);

            /*
             * Convenience behavior:
             *
             * Exactly one active organization means we can
             * immediately create an organization-context token.
             *
             * IMPORTANT:
             *
             * The refresh token remains organization-independent.
             */
            accessToken =
                    jwtService.generateAccessToken(
                            user,
                            member.getOrganization().getId(),
                            member.getRole().name()
                    );

        } else {

            // -----------------------------------------------------
            // CASE 2: ZERO OR MULTIPLE ORGANIZATIONS
            // -----------------------------------------------------

            /*
             * Zero organizations:
             *
             * User is authenticated but has no organization.
             *
             * Multiple organizations:
             *
             * User must select an organization.
             *
             * Therefore the token contains identity only.
             */
            accessToken =
                    jwtService.generateAccessToken(
                            user,
                            null,
                            null
                    );
        }

        // ---------------------------------------------------------
        // 10. CREATE USER/SESSION-SCOPED REFRESH TOKEN
        // ---------------------------------------------------------

        /*
         * RefreshToken:
         *
         * - belongs to the user/session
         * - is NOT organization-scoped
         * - is NOT proof of organization membership
         */
        String refreshToken =
                refreshTokenService.createRefreshToken(
                        user
                );

        // ---------------------------------------------------------
        // 11. BUILD RESPONSE
        // ---------------------------------------------------------

        AuthResponse response =
                new AuthResponse(
                        accessToken,
                        toUserResponse(user),
                        organizations
                );

        // ---------------------------------------------------------
        // 12. RETURN
        // ---------------------------------------------------------

        return new AuthResult(
                response,
                refreshToken
        );
    }

    // =========================================================
    // SELECT ORGANIZATION
    // =========================================================

    /**
     * Creates an organization-context access token after
     * the authenticated user selects an organization.
     *
     * Selecting an organization does NOT create a new
     * refresh-token session.
     */
    @Transactional
    public AuthResult selectOrganization(
            Long userId,
            Long organizationId
    ) {

        // ---------------------------------------------------------
        // 1. VALIDATE USER ID
        // ---------------------------------------------------------

        if (userId == null) {

            throw new BusinessException(
                    "INVALID_USER_ID",
                    "User ID is required"
            );
        }

        // ---------------------------------------------------------
        // 2. VALIDATE ORGANIZATION ID
        // ---------------------------------------------------------

        if (organizationId == null) {

            throw new BusinessException(
                    "INVALID_ORGANIZATION_ID",
                    "Organization ID is required"
            );
        }

        // ---------------------------------------------------------
        // 3. FIND USER
        // ---------------------------------------------------------

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "USER_NOT_FOUND",
                                        "User was not found"
                                )
                        );

        // ---------------------------------------------------------
        // 4. CHECK USER STATUS
        // ---------------------------------------------------------

        validateUserStatus(user);

        // ---------------------------------------------------------
        // 5. CHECK EMAIL VERIFICATION
        // ---------------------------------------------------------

        if (!user.isEmailVerified()) {

            throw new BusinessException(
                    "EMAIL_NOT_VERIFIED",
                    "Email address is not verified"
            );
        }

        // ---------------------------------------------------------
        // 6. FIND MEMBERSHIP
        // ---------------------------------------------------------

        OrganizationMember member =
                organizationMemberRepository
                        .findByOrganizationIdAndUserId(
                                organizationId,
                                userId
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "ORGANIZATION_ACCESS_DENIED",
                                        "You do not have access to this organization"
                                )
                        );

        // ---------------------------------------------------------
        // 7. CHECK MEMBERSHIP STATUS
        // ---------------------------------------------------------

        if (member.getStatus()
                != OrganizationMemberStatus.ACTIVE) {

            throw new BusinessException(
                    "ORGANIZATION_MEMBERSHIP_INACTIVE",
                    "Your organization membership is not active"
            );
        }

        // ---------------------------------------------------------
        // 8. GENERATE ORGANIZATION-CONTEXT ACCESS TOKEN
        // ---------------------------------------------------------

        String accessToken =
                jwtService.generateAccessToken(
                        user,
                        organizationId,
                        member.getRole().name()
                );

        // ---------------------------------------------------------
        // 9. GET ACTIVE ORGANIZATIONS
        // ---------------------------------------------------------

        List<OrganizationContextResponse> organizations =
                organizationMemberRepository
                        .findByUserIdAndStatus(
                                userId,
                                OrganizationMemberStatus.ACTIVE
                        )
                        .stream()
                        .map(this::toOrganizationResponse)
                        .toList();

        // ---------------------------------------------------------
        // 10. BUILD RESPONSE
        // ---------------------------------------------------------

        AuthResponse response =
                new AuthResponse(
                        accessToken,
                        toUserResponse(user),
                        organizations
                );

        /*
         * Do not create a new refresh token.
         *
         * The existing refresh-token session remains valid.
         */
        return new AuthResult(
                response,
                null
        );
    }

    // =========================================================
    // REFRESH ACCESS TOKEN
    // =========================================================

    /**
     * Refreshes the authenticated user's access session.
     *
     * Refresh token is organization-independent.
     *
     * Flow:
     *
     * Refresh token
     *      ↓
     * Validate token
     *      ↓
     * Get User
     *      ↓
     * Validate User status
     *      ↓
     * Rotate refresh token
     *      ↓
     * Create identity-only access token
     */
    @Transactional
    public AuthResult refresh(
            String refreshToken
    ) {

        // ---------------------------------------------------------
        // 1. VALIDATE REFRESH TOKEN
        // ---------------------------------------------------------

        var currentRefreshToken =
                refreshTokenService
                        .validateRefreshToken(
                                refreshToken
                        );

        // ---------------------------------------------------------
        // 2. GET USER
        // ---------------------------------------------------------

        User user =
                currentRefreshToken.getUser();

        // ---------------------------------------------------------
        // 3. CHECK USER STATUS
        // ---------------------------------------------------------

        /*
         * Do not issue a new access token to a suspended
         * or deactivated account.
         */
        validateUserStatus(user);

        // ---------------------------------------------------------
        // 4. ROTATE REFRESH TOKEN
        // ---------------------------------------------------------

        String newRefreshToken =
                refreshTokenService
                        .rotateRefreshToken(
                                refreshToken
                        );

        // ---------------------------------------------------------
        // 5. GENERATE IDENTITY-ONLY ACCESS TOKEN
        // ---------------------------------------------------------

        /*
         * Organization selection is intentionally separate
         * from refresh.
         */
        String accessToken =
                jwtService.generateAccessToken(
                        user,
                        null,
                        null
                );

        // ---------------------------------------------------------
        // 6. GET ACTIVE ORGANIZATIONS
        // ---------------------------------------------------------

        List<OrganizationContextResponse> organizations =
                organizationMemberRepository
                        .findByUserIdAndStatus(
                                user.getId(),
                                OrganizationMemberStatus.ACTIVE
                        )
                        .stream()
                        .map(this::toOrganizationResponse)
                        .toList();

        // ---------------------------------------------------------
        // 7. BUILD RESPONSE
        // ---------------------------------------------------------

        AuthResponse response =
                new AuthResponse(
                        accessToken,
                        toUserResponse(user),
                        organizations
                );

        // ---------------------------------------------------------
        // 8. RETURN
        // ---------------------------------------------------------

        return new AuthResult(
                response,
                newRefreshToken
        );
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    /**
     * Revokes the refresh-token session.
     *
     * Logout is intentionally safe to call even when the
     * refresh token is missing.
     */
    @Transactional
    public void logout(
            String refreshToken
    ) {

        if (refreshToken == null
                || refreshToken.isBlank()) {

            return;
        }

        refreshTokenService.revokeRefreshToken(
                refreshToken
        );
    }

    // =========================================================
    // CURRENT USER
    // =========================================================

    /**
     * Returns the currently authenticated user's safe data.
     *
     * The user ID must come from SecurityContextService.
     *
     * Never trust a client-provided user ID for /me.
     */
    public UserResponse getCurrentUser(
            Long userId
    ) {

        if (userId == null) {

            throw new BusinessException(
                    "INVALID_USER_ID",
                    "User ID is required"
            );
        }

        User user =
                userRepository
                        .findById(userId)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "USER_NOT_FOUND",
                                        "User was not found"
                                )
                        );

        return toUserResponse(user);
    }

    // =========================================================
    // USER STATUS VALIDATION
    // =========================================================

    /**
     * Centralizes account-status validation.
     *
     * This prevents login, organization selection and
     * refresh from accidentally implementing different
     * status rules.
     */
    private void validateUserStatus(
            User user
    ) {

        if (user.getStatus()
                == UserStatus.DEACTIVATED) {

            throw new BusinessException(
                    "ACCOUNT_DEACTIVATED",
                    "Account is deactivated"
            );
        }

        if (user.getStatus()
                == UserStatus.SUSPENDED) {

            throw new BusinessException(
                    "ACCOUNT_SUSPENDED",
                    "Account is suspended"
            );
        }
    }

    // =========================================================
    // ORGANIZATION RESPONSE MAPPING
    // =========================================================

    /**
     * Converts OrganizationMember into the DTO returned
     * to the frontend.
     */
    private OrganizationContextResponse
    toOrganizationResponse(
            OrganizationMember member
    ) {

        return new OrganizationContextResponse(
                member.getOrganization().getId(),
                member.getOrganization().getName(),
                member.getOrganization().getSlug(),
                member.getRole().name()
        );
    }

    // =========================================================
    // USER RESPONSE MAPPING
    // =========================================================

    /**
     * Converts User entity into a safe UserResponse DTO.
     *
     * Never return:
     *
     * - password
     * - passwordHash
     * - refreshToken
     */
   private UserResponse toUserResponse(
        User user
) {
    return new UserResponse(
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName(),
            user.getUsername(),
            user.isEmailVerified(),
            user.getPlatformRole().name()
    );
}

    // =========================================================
    // EMAIL NORMALIZATION
    // =========================================================

    /**
     * Normalizes email for consistent comparison/storage.
     */
    private String normalizeEmail(
            String email
    ) {

        if (email == null
                || email.isBlank()) {

            throw new BusinessException(
                    "INVALID_EMAIL",
                    "Email is required"
            );
        }

        return email
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    // =========================================================
    // USERNAME NORMALIZATION
    // =========================================================

    /**
     * Normalizes the public username.
     */
    private String normalizeUsername(
            String username
    ) {

        if (username == null
                || username.isBlank()) {

            throw new BusinessException(
                    "INVALID_USERNAME",
                    "Username is required"
            );
        }

        return username
                .trim()
                .toLowerCase(Locale.ROOT);
    }
}