package com.workflowhub.backend.employee.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.auth.security.SecurityContextService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.employee.dto.EmployeeProfileResponse;
import com.workflowhub.backend.employee.dto.UpdateEmployeeProfileRequest;
import com.workflowhub.backend.employee.entity.EmployeeProfile;
import com.workflowhub.backend.employee.repository.EmployeeProfileRepository;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class EmployeeProfileServiceImpl implements EmployeeProfileService {

    private final EmployeeProfileRepository employeeProfileRepository;
    private final OrganizationMemberRepository organizationMemberRepository;
    private final SecurityContextService securityContextService;
    private final OrganizationAuthorizationService organizationAuthorizationService;

    public EmployeeProfileServiceImpl(
            EmployeeProfileRepository employeeProfileRepository,
            OrganizationMemberRepository organizationMemberRepository,
            SecurityContextService securityContextService,
            OrganizationAuthorizationService organizationAuthorizationService
    ) {
        this.employeeProfileRepository = employeeProfileRepository;
        this.organizationMemberRepository = organizationMemberRepository;
        this.securityContextService = securityContextService;
        this.organizationAuthorizationService = organizationAuthorizationService;
    }

    @Override
    
    public EmployeeProfileResponse getMyProfile() {
        OrganizationMember membership =
                organizationAuthorizationService.requireActiveMembership();

        EmployeeProfile profile = getOrCreateProfile(membership);
        return toResponse(profile);
    }

    @Override
    public EmployeeProfileResponse updateMyProfile(
            UpdateEmployeeProfileRequest request
    ) {
        OrganizationMember membership =
                organizationAuthorizationService.requireActiveMembership();

        EmployeeProfile profile = getOrCreateProfile(membership);
        applyUpdates(profile, request);

        return toResponse(employeeProfileRepository.save(profile));
    }

    @Override
    
    public List<EmployeeProfileResponse> getEmployees() {
        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        organizationAuthorizationService.requireActiveMembership();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        return organizationMemberRepository
                .findByOrganizationIdAndStatus(
                        organizationId,
                        OrganizationMemberStatus.ACTIVE
                )
                .stream()
                .map(this::getOrCreateProfile)
                .map(this::toResponse)
                .toList();
    }

    @Override
    
    public EmployeeProfileResponse getEmployee(Long userId) {
        OrganizationMember membership =
                getTargetMembership(userId);

        EmployeeProfile profile = getOrCreateProfile(membership);
        return toResponse(profile);
    }

    @Override
    public EmployeeProfileResponse updateEmployee(
            Long userId,
            UpdateEmployeeProfileRequest request
    ) {
        OrganizationMember currentMembership =
                organizationAuthorizationService.requireActiveMembership();

        if (currentMembership.getUser().getId().equals(userId)) {
            EmployeeProfile profile = getOrCreateProfile(currentMembership);
            applyUpdates(profile, request);
            return toResponse(employeeProfileRepository.save(profile));
        }

        // Only ORG_ADMIN can update another employee's official profile.
        organizationAuthorizationService.requireOrganizationAdmin();

        OrganizationMember targetMembership = getTargetMembership(userId);
        EmployeeProfile profile = getOrCreateProfile(targetMembership);
        applyUpdates(profile, request);

        return toResponse(employeeProfileRepository.save(profile));
    }

    private OrganizationMember getTargetMembership(Long userId) {
        Long organizationId =
                securityContextService.getCurrentOrganizationId();

        organizationAuthorizationService.requireActiveMembership();

        if (organizationId == null) {
            throw new BusinessException(
                    "ORGANIZATION_CONTEXT_REQUIRED",
                    "Organization context is required"
            );
        }

        return organizationMemberRepository
                .findByOrganizationIdAndUserIdAndStatus(
                        organizationId,
                        userId,
                        OrganizationMemberStatus.ACTIVE
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found in the current organization"
                        )
                );
    }

    private EmployeeProfile getOrCreateProfile(
            OrganizationMember membership
    ) {
        return employeeProfileRepository
                .findByOrganizationMemberId(membership.getId())
                .orElseGet(() ->
                        employeeProfileRepository.save(
                                new EmployeeProfile(membership)
                        )
                );
    }

    private void applyUpdates(
            EmployeeProfile profile,
            UpdateEmployeeProfileRequest request
    ) {
        if (request.designation() != null) {
            profile.setDesignation(normalizeText(request.designation()));
        }

        if (request.department() != null) {
            profile.setDepartment(normalizeText(request.department()));
        }

        if (request.totalExperienceMonths() != null) {
            profile.setTotalExperienceMonths(
                    request.totalExperienceMonths()
            );
        }

        if (request.employmentStartDate() != null) {
            profile.setEmploymentStartDate(
                    request.employmentStartDate()
            );
        }

        if (request.skills() != null) {
            profile.setSkills(normalizeSkills(request.skills()));
        }
    }

    private Set<String> normalizeSkills(Set<String> skills) {
        return skills.stream()
                .filter(skill -> skill != null && !skill.isBlank())
                .map(String::trim)
                .map(skill -> skill.replaceAll("\\s+", " "))
                .collect(Collectors.toCollection(() ->
                        new TreeSetIgnoringCase()
                ));
    }

    private String normalizeText(String value) {
        String normalized = value.trim().replaceAll("\\s+", " ");
        return normalized.isBlank() ? null : normalized;
    }

    private EmployeeProfileResponse toResponse(EmployeeProfile profile) {
        OrganizationMember membership = profile.getOrganizationMember();
        var user = membership.getUser();

        return new EmployeeProfileResponse(
                profile.getId(),
                membership.getId(),
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getUsername(),
                user.getEmail(),
                membership.getRole(),
                profile.getDesignation(),
                profile.getDepartment(),
                profile.getTotalExperienceMonths(),
                profile.getEmploymentStartDate(),
                new LinkedHashSet<>(profile.getSkills())
        );
    }

    /**
     * Small case-insensitive TreeSet implementation used only to
     * normalize skill names while preserving the first spelling.
     */
    private static class TreeSetIgnoringCase extends java.util.TreeSet<String> {
        TreeSetIgnoringCase() {
            super(String.CASE_INSENSITIVE_ORDER);
        }
    }
}
