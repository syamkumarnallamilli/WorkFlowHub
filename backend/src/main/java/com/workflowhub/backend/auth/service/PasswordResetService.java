package com.workflowhub.backend.auth.service;

import com.workflowhub.backend.auth.dto.ResetPasswordRequest;
import com.workflowhub.backend.common.email.EmailService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.entity.UserStatus;
import com.workflowhub.backend.user.repository.UserRepository;
import com.workflowhub.backend.verification.entity.VerificationToken;
import com.workflowhub.backend.verification.service.VerificationTokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Locale;

/**
 * Forgot / reset password.
 *
 * Security properties:
 * - requestReset never reveals whether the email exists.
 * - the code is a 6-digit OTP valid 10 minutes, stored only as a hash,
 *   limited to 5 attempts.
 * - a successful reset revokes every refresh token of the user, so
 *   other devices are signed out.
 */
@Service
public class PasswordResetService {

    private final UserRepository userRepository;
    private final VerificationTokenService verificationTokenService;
    private final PasswordEncoder passwordEncoder;
    private final RefreshTokenService refreshTokenService;
    private final EmailService emailService;

    public PasswordResetService(
            UserRepository userRepository,
            VerificationTokenService verificationTokenService,
            PasswordEncoder passwordEncoder,
            RefreshTokenService refreshTokenService,
            EmailService emailService
    ) {
        this.userRepository = userRepository;
        this.verificationTokenService = verificationTokenService;
        this.passwordEncoder = passwordEncoder;
        this.refreshTokenService = refreshTokenService;
        this.emailService = emailService;
    }

    @Transactional
    public void requestReset(String email) {

        userRepository
                .findByEmail(normalize(email))
                .filter(user -> user.isEmailVerified())
                .filter(user -> user.getStatus() == UserStatus.ACTIVE)
                .ifPresent(user -> {

                    String code =
                            verificationTokenService
                                    .createPasswordResetToken(user);

                    emailService.sendPasswordResetCode(
                            user.getEmail(),
                            code
                    );
                });

        // Always return normally: no account enumeration.
    }

    @Transactional
    public void reset(ResetPasswordRequest request) {

        User user =
                userRepository
                        .findByEmail(normalize(request.email()))
                        .filter(found -> found.getStatus() == UserStatus.ACTIVE)
                        .orElseThrow(() ->
                                new BusinessException(
                                        "INVALID_OTP",
                                        "Invalid OTP"
                                )
                        );

        VerificationToken token =
                verificationTokenService
                        .verifyPasswordResetToken(
                                user,
                                request.otp()
                        );

        token.setUsedAt(LocalDateTime.now());

        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );

        userRepository.save(user);

        refreshTokenService.revokeAllForUser(user.getId());
    }

    private String normalize(String email) {
        return email == null
                ? ""
                : email.trim().toLowerCase(Locale.ROOT);
    }
}
