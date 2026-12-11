package com.workflowhub.backend.organisation.repository;

import com.workflowhub.backend.organisation.entity.OrganizationLocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganizationLocationRepository
        extends JpaRepository<OrganizationLocation, Long> {

    List<OrganizationLocation> findAllByOrganizationId(
            Long organizationId
    );

    List<OrganizationLocation> findAllByOrganizationIdAndPrimaryTrue(
            Long organizationId
    );
}