package com.workflowhub.backend.employee.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record UpdateEmployeeProfileRequest(

        @Size(max = 100, message = "Designation must not exceed 100 characters")
        String designation,

        @Size(max = 100, message = "Department must not exceed 100 characters")
        String department,

        @Min(value = 0, message = "Experience cannot be negative")
        @Max(value = 1200, message = "Experience is too large")
        Integer totalExperienceMonths,

        LocalDate employmentStartDate,

        Set<@Size(max = 100, message = "Skill must not exceed 100 characters") String> skills
) {
}
