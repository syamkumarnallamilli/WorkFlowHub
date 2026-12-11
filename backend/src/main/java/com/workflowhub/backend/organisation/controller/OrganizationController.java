package com.workflowhub.backend.organisation.controller;

import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.organisation.dto.CreateOrganizationRequest;
import com.workflowhub.backend.organisation.dto.OrganizationResponse;
import com.workflowhub.backend.organisation.dto.UpdateOrganizationRequest;
import com.workflowhub.backend.organisation.service.OrganizationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    private final SecurityContextService securityContextService;

    public OrganizationController(
            OrganizationService organizationService,
            SecurityContextService securityContextService
    ) {
        this.organizationService =
                organizationService;

        this.securityContextService =
                securityContextService;
    }

    // =====================================================
    // CREATE ORGANIZATION
    // POST /api/organizations
    // =====================================================

    /**
     * Creates a new organization.
     *
     * The authenticated user becomes the
     * ORG_ADMIN of the newly created organization.
     *
     * Required:
     * - Authentication
     * - Verified email
     */
    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(
            @Valid @RequestBody CreateOrganizationRequest request
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        OrganizationResponse response =
                organizationService.createOrganization(
                        userId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // =====================================================
    // GET MY ORGANIZATIONS
    // GET /api/organizations
    // =====================================================

    /**
     * Returns all organizations in which
     * the authenticated user has membership.
     *
     * A user may belong to multiple organizations.
     */
    @GetMapping
    public ResponseEntity<List<OrganizationResponse>>
    getMyOrganizations() {

        Long userId =
                securityContextService.getCurrentUserId();

        List<OrganizationResponse> organizations =
                organizationService.getMyOrganizations(
                        userId
                );

        return ResponseEntity.ok(
                organizations
        );
    }

    // =====================================================
    // GET ORGANIZATION
    // GET /api/organizations/{organizationId}
    // =====================================================

    /**
     * Returns one specific organization.
     *
     * The service verifies that the authenticated
     * user has an ACTIVE membership in that organization.
     */
    @GetMapping("/{organizationId}")
    public ResponseEntity<OrganizationResponse>
    getOrganization(
            @PathVariable Long organizationId
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        OrganizationResponse response =
                organizationService.getOrganization(
                        userId,
                        organizationId
                );

        return ResponseEntity.ok(
                response
        );
    }

    // =====================================================
    // FULL UPDATE ORGANIZATION
    // PUT /api/organizations/{organizationId}
    // =====================================================

    /**
     * Fully updates an organization.
     *
     * Only an ORG_ADMIN can perform this operation.
     */
    @PutMapping("/{organizationId}")
    public ResponseEntity<OrganizationResponse>
    updateOrganization(
            @PathVariable Long organizationId,

            @Valid
            @RequestBody
            UpdateOrganizationRequest request
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        OrganizationResponse response =
                organizationService.updateOrganization(
                        userId,
                        organizationId,
                        request
                );

        return ResponseEntity.ok(
                response
        );
    }

    // =====================================================
    // PARTIAL UPDATE ORGANIZATION
    // PATCH /api/organizations/{organizationId}
    // =====================================================

    /**
     * Partially updates an organization.
     *
     * Only the fields supplied in the request
     * are updated.
     *
     * Only an ORG_ADMIN can perform this operation.
     */
    @PatchMapping("/{organizationId}")
    public ResponseEntity<OrganizationResponse>
    patchOrganization(
            @PathVariable Long organizationId,

            @Valid
            @RequestBody
            UpdateOrganizationRequest request
    ) {

        Long userId =
                securityContextService.getCurrentUserId();

        OrganizationResponse response =
                organizationService.patchOrganization(
                        userId,
                        organizationId,
                        request
                );

        return ResponseEntity.ok(
                response
        );
    }
}