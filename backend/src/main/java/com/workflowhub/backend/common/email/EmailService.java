package com.workflowhub.backend.common.email;

public interface EmailService {

    void sendOrganizationInvitation(
            String recipientEmail,
            String organizationName,
            String role,
            String invitationLink
    );

    void sendPasswordResetCode(
            String recipientEmail,
            String code
    );
}