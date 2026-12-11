// package com.workflowhub.backend.verification.service;

// import com.workflowhub.backend.user.entity.User;
// import com.workflowhub.backend.verification.entity.VerificationToken;

// public interface VerificationTokenService {

//     String createEmailVerificationToken(User user);

//     VerificationToken verifyEmailVerificationToken(
//             User user,
//             String otp
//     );

//     void invalidateExistingEmailVerificationTokens(User user);
// }

package com.workflowhub.backend.verification.service;

import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.verification.entity.VerificationToken;

public interface VerificationTokenService {

    /*
     * Creates the first email verification OTP.
     *
     * Used during user registration.
     */
    String createEmailVerificationToken(
            User user
    );


    /*
     * Verifies the OTP submitted by the user.
     *
     * Returns the matching VerificationToken
     * after validation succeeds.
     */
    VerificationToken verifyEmailVerificationToken(
            User user,
            String otp
    );


    /*
     * Invalidates all existing email verification
     * tokens belonging to the user.
     *
     * This ensures only the latest OTP remains usable.
     */
    void invalidateExistingEmailVerificationTokens(
            User user
    );


    /*
     * Generates a new email verification OTP.
     *
     * Used when the user requests:
     *
     * POST /api/auth/resend-verification
     */
    String resendEmailVerificationToken(
            User user
    );

    /**
     * Creates a 6-digit password-reset code (valid 10 minutes) and
     * invalidates any earlier unused reset code for the user.
     * Only the SHA-256 hash is stored.
     */
    String createPasswordResetToken(
            User user
    );

    /**
     * Validates a submitted reset code. Every attempt is counted
     * (maximum 5). The caller marks the returned token as used.
     */
    VerificationToken verifyPasswordResetToken(
            User user,
            String otp
    );
}


// createEmailVerificationToken()
//         ↓
// Generate OTP
//         ↓
// Hash OTP
//         ↓
// Save token
//         ↓
// Return OTP




// verifyEmailVerificationToken()
//         ↓
// Hash submitted OTP
//         ↓
// Find token
//         ↓
// Check user
//         ↓
// Check expiry
//         ↓
// Check used
//         ↓
// Check attempts
//         ↓
// Increment attempt count
//         ↓
// Return validated token
//         ↓
// AuthService marks token used
//         ↓
// User.emailVerified = true