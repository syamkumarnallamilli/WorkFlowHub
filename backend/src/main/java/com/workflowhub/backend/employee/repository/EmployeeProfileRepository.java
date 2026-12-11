package com.workflowhub.backend.employee.repository;

import com.workflowhub.backend.employee.entity.EmployeeProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeProfileRepository
        extends JpaRepository<EmployeeProfile, Long> {

    Optional<EmployeeProfile> findByOrganizationMemberId(Long organizationMemberId);

    Optional<EmployeeProfile> findByOrganizationMemberOrganizationIdAndOrganizationMemberUserId(
            Long organizationId,
            Long userId
    );

    List<EmployeeProfile> findAllByOrganizationMemberOrganizationId(Long organizationId);
}
