package com.workflowhub.backend.common.email;

import org.springframework.stereotype.Service;

@Service
public class ConsoleEmailService implements EmailService {

    @Override
    public void sendOrganizationInvitation(
            String recipientEmail,
            String organizationName,
            String role,
            String invitationLink
    ) {

        System.out.println();
        System.out.println("======================================");
        System.out.println("WORKFLOWHUB ORGANIZATION INVITATION");
        System.out.println("======================================");
        System.out.println("To: " + recipientEmail);
        System.out.println("Organization: " + organizationName);
        System.out.println("Role: " + role);
        System.out.println("Invitation Link:");
        System.out.println(invitationLink);
        System.out.println("======================================");
        System.out.println();
    }

    /*
     * Development only: prints the code instead of sending email.
     * Replace with a real provider before production.
     */
    @Override
    public void sendPasswordResetCode(
            String recipientEmail,
            String code
    ) {

        System.out.println();
        System.out.println("======================================");
        System.out.println("WORKFLOWHUB PASSWORD RESET CODE");
        System.out.println("======================================");
        System.out.println("To: " + recipientEmail);
        System.out.println("Code: " + code);
        System.out.println("======================================");
        System.out.println();
    }
}