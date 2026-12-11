package com.workflowhub.backend.verification.service;

import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.verification.entity.VerificationToken;
import com.workflowhub.backend.verification.entity.VerificationTokenType;
import com.workflowhub.backend.verification.repository.VerificationTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class VerificationTokenServiceImpl
        implements VerificationTokenService {

    private static final int OTP_EXPIRATION_MINUTES = 10;

    private static final int MAX_ATTEMPTS = 5;

    private final VerificationTokenRepository verificationTokenRepository;

    private final SecureRandom secureRandom =
            new SecureRandom();

    public VerificationTokenServiceImpl(
            VerificationTokenRepository verificationTokenRepository
    ) {
        this.verificationTokenRepository =
                verificationTokenRepository;
    }

    @Override
    @Transactional
    public String createEmailVerificationToken(
            User user
    ) {

        invalidateExistingEmailVerificationTokens(user);

        String otp = generateOtp();

        String tokenHash = hashToken(otp);

        LocalDateTime expiresAt =
                LocalDateTime.now()
                        .plusMinutes(OTP_EXPIRATION_MINUTES);

        VerificationToken verificationToken =
                new VerificationToken(
                        user,
                        tokenHash,
                        VerificationTokenType.EMAIL_VERIFICATION,
                        expiresAt
                );

        verificationTokenRepository.save(
                verificationToken
        );

        return otp;
    }

    @Override
    @Transactional
    public VerificationToken verifyEmailVerificationToken(
            User user,
            String otp
    ) {

        if (otp == null || !otp.matches("\\d{6}")) {
            throw new BusinessException(
                    "INVALID_OTP",
                    "Invalid OTP"
            );
        }

        /*
         * Find the currently active OTP for this user.
         *
         * We intentionally do NOT search the database
         * using the submitted OTP hash.
         *
         * Otherwise wrong OTP attempts could never
         * be counted.
         */
        VerificationToken token =
                verificationTokenRepository
                        .findByUserIdAndTypeAndUsedAtIsNull(
                                user.getId(),
                                VerificationTokenType.EMAIL_VERIFICATION
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "INVALID_OTP",
                                        "Invalid OTP"
                                )
                        );

        /*
         * Check expiration before processing
         * the submitted OTP.
         */
        if (token.isExpired()) {
            throw new BusinessException(
                    "OTP_EXPIRED",
                    "OTP has expired"
            );
        }

        /*
         * Check whether the user has already
         * exhausted the allowed attempts.
         */
        if (token.hasExceededMaxAttempts(MAX_ATTEMPTS)) {
            throw new BusinessException(
                    "OTP_ATTEMPTS_EXCEEDED",
                    "Maximum OTP attempts exceeded"
            );
        }

        /*
         * IMPORTANT:
         *
         * Count EVERY verification attempt,
         * including an incorrect OTP.
         */
        token.incrementAttemptCount();

        verificationTokenRepository.save(token);

        /*
         * Hash the submitted OTP.
         */
        String submittedHash =
                hashToken(otp);

        /*
         * Compare the submitted OTP with the
         * stored hash.
         */
        if (!MessageDigest.isEqual(
                submittedHash.getBytes(StandardCharsets.UTF_8),
                token.getTokenHash().getBytes(StandardCharsets.UTF_8)
        )) {

            throw new BusinessException(
                    "INVALID_OTP",
                    "Invalid OTP"
            );
        }

        /*
         * OTP is valid.
         *
         * AuthService will mark it as used and
         * verify the user's email.
         */
        return token;
    }

    @Override
    @Transactional
    public void invalidateExistingEmailVerificationTokens(
            User user
    ) {

        List<VerificationToken> tokens =
                verificationTokenRepository
                        .findAllByUserIdAndType(
                                user.getId(),
                                VerificationTokenType.EMAIL_VERIFICATION
                        );

        LocalDateTime now =
                LocalDateTime.now();

        for (VerificationToken token : tokens) {

            if (!token.isUsed()) {
                token.setUsedAt(now);
            }
        }

        verificationTokenRepository.saveAll(tokens);
    }

    @Override
    @Transactional
    public String resendEmailVerificationToken(
            User user
    ) {

        return createEmailVerificationToken(user);
    }

    // =========================================================
    // PASSWORD RESET
    // =========================================================

    @Override
    @Transactional
    public String createPasswordResetToken(
            User user
    ) {

        invalidateExistingTokens(
                user,
                VerificationTokenType.PASSWORD_RESET
        );

        String otp = generateOtp();

        verificationTokenRepository.save(
                new VerificationToken(
                        user,
                        hashToken(otp),
                        VerificationTokenType.PASSWORD_RESET,
                        LocalDateTime.now()
                                .plusMinutes(OTP_EXPIRATION_MINUTES)
                )
        );

        return otp;
    }

    @Override
    @Transactional
    public VerificationToken verifyPasswordResetToken(
            User user,
            String otp
    ) {

        if (otp == null || !otp.matches("\\d{6}")) {
            throw new BusinessException(
                    "INVALID_OTP",
                    "Invalid OTP"
            );
        }

        VerificationToken token =
                verificationTokenRepository
                        .findByUserIdAndTypeAndUsedAtIsNull(
                                user.getId(),
                                VerificationTokenType.PASSWORD_RESET
                        )
                        .orElseThrow(() ->
                                new BusinessException(
                                        "INVALID_OTP",
                                        "Invalid OTP"
                                )
                        );

        if (token.isExpired()) {
            throw new BusinessException(
                    "OTP_EXPIRED",
                    "OTP has expired"
            );
        }

        if (token.hasExceededMaxAttempts(MAX_ATTEMPTS)) {
            throw new BusinessException(
                    "OTP_ATTEMPTS_EXCEEDED",
                    "Maximum OTP attempts exceeded"
            );
        }

        // Count every attempt, including wrong codes.
        token.incrementAttemptCount();
        verificationTokenRepository.save(token);

        if (!MessageDigest.isEqual(
                hashToken(otp).getBytes(StandardCharsets.UTF_8),
                token.getTokenHash().getBytes(StandardCharsets.UTF_8)
        )) {
            throw new BusinessException(
                    "INVALID_OTP",
                    "Invalid OTP"
            );
        }

        return token;
    }

    private void invalidateExistingTokens(
            User user,
            VerificationTokenType type
    ) {

        List<VerificationToken> tokens =
                verificationTokenRepository
                        .findAllByUserIdAndType(
                                user.getId(),
                                type
                        );

        LocalDateTime now = LocalDateTime.now();

        for (VerificationToken token : tokens) {
            if (!token.isUsed()) {
                token.setUsedAt(now);
            }
        }

        verificationTokenRepository.saveAll(tokens);
    }

    private String generateOtp() {

        int minimum = 100000;
        int maximum = 999999;

        int otpNumber =
                secureRandom.nextInt(
                        maximum - minimum + 1
                ) + minimum;

        return String.valueOf(otpNumber);
    }

    private String hashToken(
            String token
    ) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash =
                    digest.digest(
                            token.getBytes(
                                    StandardCharsets.UTF_8
                            )
                    );

            StringBuilder hexString =
                    new StringBuilder();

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

            throw new IllegalStateException(
                    "SHA-256 algorithm is not available",
                    exception
            );
        }
    }
}