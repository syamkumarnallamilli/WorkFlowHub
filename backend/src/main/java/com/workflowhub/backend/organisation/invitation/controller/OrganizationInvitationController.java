package com.workflowhub.backend.organisation.invitation.controller;

import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.organisation.invitation.dto.CreateInvitationRequest;
import com.workflowhub.backend.organisation.invitation.dto.InvitationPreviewResponse;
import com.workflowhub.backend.organisation.invitation.dto.InvitationResponse;
import com.workflowhub.backend.organisation.invitation.service.OrganizationInvitationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class OrganizationInvitationController {

    private final OrganizationInvitationService invitationService;
    private final SecurityContextService securityContextService;

    public OrganizationInvitationController(
            OrganizationInvitationService invitationService,
            SecurityContextService securityContextService
    ) {
        this.invitationService = invitationService;
        this.securityContextService = securityContextService;
    }

    @PostMapping(
            "/api/organizations/{organizationId}/invitations"
    )
    public InvitationResponse createInvitation(
            @PathVariable Long organizationId,
            @Valid @RequestBody CreateInvitationRequest request
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        return invitationService.createInvitation(
                userId,
                organizationId,
                request
        );
    }

    @GetMapping(
            "/api/organizations/{organizationId}/invitations"
    )
    public List<InvitationResponse> getOrganizationInvitations(
            @PathVariable Long organizationId
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        return invitationService
                .getOrganizationInvitations(
                        userId,
                        organizationId
                );
    }

    /*
     * Public endpoint.
     *
     * The token itself is the invitation credential.
     * It does NOT authenticate the user.
     */
    @GetMapping(
            "/api/invitations/{token}"
    )
    public InvitationPreviewResponse previewInvitation(
            @PathVariable String token
    ) {

        return invitationService
                .previewInvitation(token);
    }

    @PostMapping(
            "/api/invitations/{token}/accept"
    )
    public ResponseEntity<Void> acceptInvitation(
            @PathVariable String token
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        invitationService.acceptInvitation(
                userId,
                token
        );

        return ResponseEntity.noContent().build();
    }

    @PostMapping(
            "/api/invitations/{token}/reject"
    )
    public ResponseEntity<Void> rejectInvitation(
            @PathVariable String token
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        invitationService.rejectInvitation(
                userId,
                token
        );

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping(
            "/api/organizations/{organizationId}/invitations/{invitationId}"
    )
    public ResponseEntity<Void> revokeInvitation(
            @PathVariable Long organizationId,
            @PathVariable Long invitationId
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        invitationService.revokeInvitation(
                userId,
                organizationId,
                invitationId
        );

        return ResponseEntity.noContent().build();
    }
}