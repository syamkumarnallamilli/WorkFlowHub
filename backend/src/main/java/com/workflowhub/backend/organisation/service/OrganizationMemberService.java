package com.workflowhub.backend.organisation.service;

import com.workflowhub.backend.organisation.dto.OrganizationMemberResponse;

import java.util.List;

public interface OrganizationMemberService {

    List<OrganizationMemberResponse> getOrganizationMembers(
            Long userId,
            Long organizationId
    );

    OrganizationMemberResponse getOrganizationMember(
            Long userId,
            Long organizationId,
            Long memberUserId
    );

    OrganizationMemberResponse updateMemberRole(
            Long userId,
            Long organizationId,
            Long memberUserId,
            String newRole
    );

    void removeMember(
            Long userId,
            Long organizationId,
            Long memberUserId
    );
}