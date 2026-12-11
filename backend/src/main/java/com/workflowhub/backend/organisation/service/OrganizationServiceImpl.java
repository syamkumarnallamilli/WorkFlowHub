package com.workflowhub.backend.organisation.service;

import com.workflowhub.backend.auth.security.OrganizationAuthorizationService;
import com.workflowhub.backend.common.exception.BusinessException;
import com.workflowhub.backend.common.exception.ResourceNotFoundException;
import com.workflowhub.backend.organisation.dto.CreateOrganizationRequest;
import com.workflowhub.backend.organisation.dto.OrganizationResponse;
import com.workflowhub.backend.organisation.dto.UpdateOrganizationRequest;
import com.workflowhub.backend.organisation.entity.Organization;
import com.workflowhub.backend.organisation.entity.OrganizationLocation;
import com.workflowhub.backend.organisation.entity.OrganizationMember;
import com.workflowhub.backend.organisation.entity.OrganizationMemberStatus;
import com.workflowhub.backend.organisation.entity.OrganizationRole;
import com.workflowhub.backend.organisation.repository.OrganizationLocationRepository;
import com.workflowhub.backend.organisation.repository.OrganizationMemberRepository;
import com.workflowhub.backend.organisation.repository.OrganizationRepository;
import com.workflowhub.backend.user.entity.User;
import com.workflowhub.backend.user.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrganizationServiceImpl
        implements OrganizationService {

    private final OrganizationRepository organizationRepository;

    private final OrganizationAuthorizationService
            organizationAuthorizationService;

    private final OrganizationLocationRepository
            organizationLocationRepository;

    private final OrganizationMemberRepository
            organizationMemberRepository;

    private final UserRepository userRepository;

    public OrganizationServiceImpl(
            OrganizationRepository organizationRepository,
            OrganizationLocationRepository organizationLocationRepository,
            OrganizationMemberRepository organizationMemberRepository,
            OrganizationAuthorizationService organizationAuthorizationService,
            UserRepository userRepository
    ) {
        this.organizationRepository =
                organizationRepository;

        this.organizationLocationRepository =
                organizationLocationRepository;

        this.organizationMemberRepository =
                organizationMemberRepository;

        this.organizationAuthorizationService =
                organizationAuthorizationService;

        this.userRepository =
                userRepository;
    }

    // =========================================================
    // CREATE ORGANIZATION
    // =========================================================

    /**
     * Creates:
     *
     * 1. Organization
     * 2. Primary OrganizationLocation
     * 3. OrganizationMember
     *
     * The authenticated user automatically becomes
     * ORG_ADMIN of the newly created organization.
     *
     * All three operations belong to one transaction.
     *
     * Endpoint:
     * POST /api/organizations
     */
    @Override
    @Transactional
    public OrganizationResponse createOrganization(
            Long userId,
            CreateOrganizationRequest request
    ) {

        // -----------------------------------------------------
        // 1. Find authenticated user
        // -----------------------------------------------------

        User user =
                userRepository.findById(userId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found"
                                )
                        );

        // -----------------------------------------------------
        // 2. User must have verified email
        // -----------------------------------------------------

        if (!user.isEmailVerified()) {
            throw new BusinessException(
                    "EMAIL_NOT_VERIFIED",
                    "Email must be verified before creating an organization"
            );
        }

        // -----------------------------------------------------
        // 3. Normalize organization data
        // -----------------------------------------------------

        String name =
                request.name().trim();

        String slug =
                normalizeSlug(request.slug());

        // -----------------------------------------------------
        // 4. Check duplicate slug
        // -----------------------------------------------------

        if (organizationRepository.existsBySlug(slug)) {
            throw new BusinessException(
                    "ORGANIZATION_SLUG_ALREADY_EXISTS",
                    "An organization with this slug already exists"
            );
        }

        // -----------------------------------------------------
        // 5. Create organization
        // -----------------------------------------------------

        Organization organization =
                new Organization(
                        name,
                        slug,
                        "ACTIVE"
                );

        Organization savedOrganization =
                organizationRepository.save(
                        organization
                );

        // -----------------------------------------------------
        // 6. Create primary organization location
        // -----------------------------------------------------

        OrganizationLocation primaryLocation =
                new OrganizationLocation(
                        savedOrganization,
                        request.locationName().trim(),
                        request.addressLine1().trim(),
                        request.city().trim(),
                        request.state().trim(),
                        request.country().trim(),
                        request.postalCode().trim(),
                        true
                );

        OrganizationLocation savedLocation =
                organizationLocationRepository.save(
                        primaryLocation
                );

        // -----------------------------------------------------
        // 7. Create organization membership
        // -----------------------------------------------------

        OrganizationMember membership =
                new OrganizationMember(
                        savedOrganization,
                        user,
                        OrganizationMemberStatus.ACTIVE,
                        OrganizationRole.ORG_ADMIN,
                        LocalDateTime.now()
                );

        organizationMemberRepository.save(
                membership
        );

        // -----------------------------------------------------
        // 8. Build response
        // -----------------------------------------------------

        return buildOrganizationResponse(
                savedOrganization,
                savedLocation,
                membership
        );
    }

    // =========================================================
    // GET MY ORGANIZATIONS
    // =========================================================

    /**
     * Returns all organizations to which the authenticated
     * user belongs.
     *
     * Endpoint:
     * GET /api/organizations
     *
     * A user can belong to multiple organizations.
     */
    @Override
    @Transactional
    public List<OrganizationResponse> getMyOrganizations(
            Long userId
    ) {

        // -----------------------------------------------------
        // 1. Verify user exists
        // -----------------------------------------------------

        userRepository
                .findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found"
                        )
                );

        // -----------------------------------------------------
        // 2. Find all memberships
        // -----------------------------------------------------

        List<OrganizationMember> memberships =
                organizationMemberRepository
                        .findAllByUserId(userId);

        // -----------------------------------------------------
        // 3. Convert memberships into responses
        // -----------------------------------------------------

        return memberships.stream()
                .map(membership -> {

                    Organization organization =
                            membership.getOrganization();

                    OrganizationLocation location =
                            organizationLocationRepository
                                    .findAllByOrganizationIdAndPrimaryTrue(
                                            organization.getId()
                                    )
                                    .stream()
                                    .findFirst()
                                    .orElse(null);

                    return buildOrganizationResponse(
                            organization,
                            location,
                            membership
                    );
                })
                .toList();
    }

    // =========================================================
    // GET ONE ORGANIZATION
    // =========================================================

    /**
     * Returns one organization.
     *
     * Endpoint:
     * GET /api/organizations/{organizationId}
     *
     * The authenticated user must have an ACTIVE membership
     * in the requested organization.
     */
    @Override
    @Transactional
    public OrganizationResponse getOrganization(
            Long userId,
            Long organizationId
    ) {

        // -----------------------------------------------------
        // 1. Validate active organization membership
        // -----------------------------------------------------

        OrganizationMember membership =
                organizationAuthorizationService
                        .requireActiveMembershipForOrganization(
                                userId,
                                organizationId
                        );

        // -----------------------------------------------------
        // 2. Find organization
        // -----------------------------------------------------

        Organization organization =
                organizationRepository
                        .findById(organizationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization not found"
                                )
                        );

        // -----------------------------------------------------
        // 3. Find primary location
        // -----------------------------------------------------

        OrganizationLocation location =
                organizationLocationRepository
                        .findAllByOrganizationIdAndPrimaryTrue(
                                organizationId
                        )
                        .stream()
                        .findFirst()
                        .orElse(null);

        // -----------------------------------------------------
        // 4. Build response
        // -----------------------------------------------------

        return buildOrganizationResponse(
                organization,
                location,
                membership
        );
    }

    // =========================================================
    // PUT ORGANIZATION
    // =========================================================

    /**
     * Fully updates an existing organization.
     *
     * Endpoint:
     * PUT /api/organizations/{organizationId}
     *
     * Only ORG_ADMIN can perform this operation.
     */
    @Override
    @Transactional
    public OrganizationResponse updateOrganization(
            Long userId,
            Long organizationId,
            UpdateOrganizationRequest request
    ) {

        // -----------------------------------------------------
        // 1. Validate active membership
        // 2. Validate ORG_ADMIN role
        // -----------------------------------------------------

        OrganizationMember membership =
                organizationAuthorizationService
                        .requireOrganizationAdminForOrganization(
                                userId,
                                organizationId
                        );

        // -----------------------------------------------------
        // 3. Find existing organization
        // -----------------------------------------------------

        Organization organization =
                organizationRepository
                        .findById(organizationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization not found"
                                )
                        );

        // -----------------------------------------------------
        // 4. Update name
        // -----------------------------------------------------

        if (request.name() != null &&
                !request.name().isBlank()) {

            organization.setName(
                    request.name().trim()
            );
        }

        // -----------------------------------------------------
        // 5. Update slug
        // -----------------------------------------------------

        if (request.slug() != null &&
                !request.slug().isBlank()) {

            String newSlug =
                    normalizeSlug(request.slug());

            /*
             * If the new slug belongs to another organization,
             * reject the update.
             *
             * If it is the current organization's slug,
             * allow the request.
             */
            if (!newSlug.equals(organization.getSlug()) &&
                    organizationRepository.existsBySlug(newSlug)) {

                throw new BusinessException(
                        "ORGANIZATION_SLUG_ALREADY_EXISTS",
                        "An organization with this slug already exists"
                );
            }

            organization.setSlug(newSlug);
        }

        // -----------------------------------------------------
        // 6. Update status
        // -----------------------------------------------------

        if (request.status() != null &&
                !request.status().isBlank()) {

            organization.setStatus(
                    request.status()
                            .trim()
                            .toUpperCase()
            );
        }

        // -----------------------------------------------------
        // 7. Save organization
        // -----------------------------------------------------

        Organization savedOrganization =
                organizationRepository.save(
                        organization
                );

        // -----------------------------------------------------
        // 8. Find primary location
        // -----------------------------------------------------

        OrganizationLocation location =
                organizationLocationRepository
                        .findAllByOrganizationIdAndPrimaryTrue(
                                organizationId
                        )
                        .stream()
                        .findFirst()
                        .orElse(null);

        // -----------------------------------------------------
        // 9. Build response
        // -----------------------------------------------------

        return buildOrganizationResponse(
                savedOrganization,
                location,
                membership
        );
    }

    // =========================================================
    // PATCH ORGANIZATION
    // =========================================================

    /**
     * Partially updates an existing organization.
     *
     * Endpoint:
     * PATCH /api/organizations/{organizationId}
     *
     * Only supplied fields are changed.
     *
     * Only ORG_ADMIN can perform this operation.
     */
    @Override
    @Transactional
    public OrganizationResponse patchOrganization(
            Long userId,
            Long organizationId,
            UpdateOrganizationRequest request
    ) {

        // -----------------------------------------------------
        // 1. Validate active membership
        // 2. Validate ORG_ADMIN role
        // -----------------------------------------------------

        OrganizationMember membership =
                organizationAuthorizationService
                        .requireOrganizationAdminForOrganization(
                                userId,
                                organizationId
                        );

        // -----------------------------------------------------
        // 3. Find existing organization
        // -----------------------------------------------------

        Organization organization =
                organizationRepository
                        .findById(organizationId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Organization not found"
                                )
                        );

        // -----------------------------------------------------
        // 4. PATCH name
        // -----------------------------------------------------

        if (request.name() != null &&
                !request.name().isBlank()) {

            organization.setName(
                    request.name().trim()
            );
        }

        // -----------------------------------------------------
        // 5. PATCH slug
        // -----------------------------------------------------

        if (request.slug() != null &&
                !request.slug().isBlank()) {

            String newSlug =
                    normalizeSlug(request.slug());

            if (!newSlug.equals(organization.getSlug()) &&
                    organizationRepository.existsBySlug(newSlug)) {

                throw new BusinessException(
                        "ORGANIZATION_SLUG_ALREADY_EXISTS",
                        "An organization with this slug already exists"
                );
            }

            organization.setSlug(newSlug);
        }

        // -----------------------------------------------------
        // 6. PATCH status
        // -----------------------------------------------------

        if (request.status() != null &&
                !request.status().isBlank()) {

            organization.setStatus(
                    request.status()
                            .trim()
                            .toUpperCase()
            );
        }

        // -----------------------------------------------------
        // 7. Save organization
        // -----------------------------------------------------

        Organization savedOrganization =
                organizationRepository.save(
                        organization
                );

        // -----------------------------------------------------
        // 8. Find primary location
        // -----------------------------------------------------

        OrganizationLocation location =
                organizationLocationRepository
                        .findAllByOrganizationIdAndPrimaryTrue(
                                organizationId
                        )
                        .stream()
                        .findFirst()
                        .orElse(null);

        // -----------------------------------------------------
        // 9. Build response
        // -----------------------------------------------------

        return buildOrganizationResponse(
                savedOrganization,
                location,
                membership
        );
    }

    // =========================================================
    // BUILD ORGANIZATION RESPONSE
    // =========================================================

    /**
     * Converts database entities into the API response DTO.
     *
     * Keeps entity-to-response mapping in one place.
     */
    private OrganizationResponse buildOrganizationResponse(
            Organization organization,
            OrganizationLocation location,
            OrganizationMember membership
    ) {

        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getSlug(),
                organization.getStatus(),

                location != null
                        ? location.getId()
                        : null,

                location != null
                        ? location.getLocationName()
                        : null,

                location != null
                        ? location.getCity()
                        : null,

                location != null
                        ? location.getState()
                        : null,

                location != null
                        ? location.getCountry()
                        : null,

                location != null
                        ? location.getPostalCode()
                        : null,

                membership.getRole().name()
        );
    }

    // =========================================================
    // SLUG NORMALIZATION
    // =========================================================

    /**
     * Converts a slug into a consistent format.
     *
     * Example:
     *
     * "Syam Technologies"
     *       ↓
     * "syam-technologies"
     *
     * "  SYAM-TECHNOLOGIES  "
     *       ↓
     * "syam-technologies"
     */
    private String normalizeSlug(String slug) {

        return slug
                .trim()
                .toLowerCase()
                .replaceAll("\\s+", "-");
    }
}