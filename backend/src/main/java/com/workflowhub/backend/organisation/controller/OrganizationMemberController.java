package com.workflowhub.backend.organisation.controller;

import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.organisation.dto.OrganizationMemberResponse;
import com.workflowhub.backend.organisation.dto.UpdateMemberRoleRequest;
import com.workflowhub.backend.organisation.service.OrganizationMemberService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/organizations/{organizationId}/members")
public class OrganizationMemberController {

    private final OrganizationMemberService organizationMemberService;

    private final SecurityContextService securityContextService;

    public OrganizationMemberController(
            OrganizationMemberService organizationMemberService,
            SecurityContextService securityContextService
    ) {
        this.organizationMemberService =
                organizationMemberService;

        this.securityContextService =
                securityContextService;
    }

    // =========================================================
    // GET ALL MEMBERS
    // =========================================================

    @GetMapping
    public List<OrganizationMemberResponse> getOrganizationMembers(
            @PathVariable Long organizationId
    ) {

        Long currentUserId =
                securityContextService.getCurrentUserId();

        return organizationMemberService
                .getOrganizationMembers(
                        currentUserId,
                        organizationId
                );
    }

    // =========================================================
    // GET ONE MEMBER
    // =========================================================

    @GetMapping("/{memberUserId}")
    public OrganizationMemberResponse getOrganizationMember(
            @PathVariable Long organizationId,
            @PathVariable Long memberUserId
    ) {

        Long currentUserId =
                securityContextService.getCurrentUserId();

        return organizationMemberService
                .getOrganizationMember(
                        currentUserId,
                        organizationId,
                        memberUserId
                );
    }

    // =========================================================
    // UPDATE ROLE
    // =========================================================

    @PatchMapping("/{memberUserId}/role")
    public OrganizationMemberResponse updateMemberRole(
            @PathVariable Long organizationId,
            @PathVariable Long memberUserId,
            @Valid @RequestBody UpdateMemberRoleRequest request
    ) {

        Long currentUserId =
                securityContextService.getCurrentUserId();

        return organizationMemberService
                .updateMemberRole(
                        currentUserId,
                        organizationId,
                        memberUserId,
                        request.role()
                );
    }

    // =========================================================
    // REMOVE MEMBER
    // =========================================================

    @DeleteMapping("/{memberUserId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long organizationId,
            @PathVariable Long memberUserId
    ) {

        Long currentUserId =
                securityContextService.getCurrentUserId();

        organizationMemberService.removeMember(
                currentUserId,
                organizationId,
                memberUserId
        );

        return ResponseEntity.noContent().build();
    }
}