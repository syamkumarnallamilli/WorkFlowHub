package com.workflowhub.backend.auth.dto;

/**
 * Data Transfer Object (DTO) used to send safe user information
 * from the backend to the frontend.
 *
 * This class does NOT contain sensitive information such as:
 * - password
 * - passwordHash
 * - refreshToken
 *
 * It only contains information that the frontend needs.
 */
public record UserResponse(

        /**
         * Unique ID of the user.
         */
        Long id,

        /**
         * User's normalized email address.
         */
        String email,

        /**
         * User's first name.
         */
        String firstName,

        /**
         * User's last name.
         */
                String lastName,
                        String username,

        /**
         * Indicates whether the user has successfully
         * verified ownership of their email address.
         *
         * false → email verification is still pending
         * true  → email has been verified
         */
        boolean emailVerified,

        /**
         * Global/platform-level role.
         *
         * Example:
         * USER
         * PLATFORM_ADMIN
         *
         * This is NOT the organization role.
         *
         * Organization roles such as:
         * ORG_ADMIN
         * MANAGER
         * MEMBER
         *
         * belong to OrganizationMember.
         */
        String platformRole
) {
}