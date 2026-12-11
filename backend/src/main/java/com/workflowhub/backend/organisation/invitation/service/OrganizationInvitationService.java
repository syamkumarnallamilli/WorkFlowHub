package com.workflowhub.backend.organisation.invitation.service;

import com.workflowhub.backend.organisation.invitation.dto.CreateInvitationRequest;
import com.workflowhub.backend.organisation.invitation.dto.InvitationPreviewResponse;
import com.workflowhub.backend.organisation.invitation.dto.InvitationResponse;

import java.util.List;

public interface OrganizationInvitationService {

    InvitationResponse createInvitation(
            Long inviterUserId,
            Long organizationId,
            CreateInvitationRequest request
    );

    List<InvitationResponse> getOrganizationInvitations(
            Long userId,
            Long organizationId
    );

    InvitationPreviewResponse previewInvitation(
            String token
    );

    void acceptInvitation(
            Long userId,
            String token
    );

    void rejectInvitation(
            Long userId,
            String token
    );

    void revokeInvitation(
            Long userId,
            Long organizationId,
            Long invitationId
    );
}