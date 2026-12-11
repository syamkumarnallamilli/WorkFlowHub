package com.workflowhub.backend.organisation.service;

import com.workflowhub.backend.organisation.dto.CreateOrganizationRequest;
import com.workflowhub.backend.organisation.dto.OrganizationResponse;
import com.workflowhub.backend.organisation.dto.UpdateOrganizationRequest;

import java.util.List;

public interface OrganizationService {

    // Create a new organization.
    OrganizationResponse createOrganization(
            Long userId,
            CreateOrganizationRequest request
    );

    // Get all organizations accessible to the current user.
    List<OrganizationResponse> getMyOrganizations(
            Long userId
    );

    // Get one organization.
    OrganizationResponse getOrganization(
            Long userId,
            Long organizationId
    );

    // Fully update organization.
    OrganizationResponse updateOrganization(
            Long userId,
            Long organizationId,
            UpdateOrganizationRequest request
    );

    // Partially update organization.
    OrganizationResponse patchOrganization(
            Long userId,
            Long organizationId,
            UpdateOrganizationRequest request
    );
}