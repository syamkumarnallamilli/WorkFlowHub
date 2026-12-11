package com.workflowhub.backend.employee.dto;

import com.workflowhub.backend.organisation.entity.OrganizationRole;

import java.time.LocalDate;
import java.util.Set;

public record EmployeeProfileResponse(
        Long profileId,
        Long organizationMemberId,
        Long userId,
        String firstName,
        String lastName,
        String username,
        String email,
        OrganizationRole organizationRole,
        String designation,
        String department,
        Integer totalExperienceMonths,
        LocalDate employmentStartDate,
        Set<String> skills
) {
}
