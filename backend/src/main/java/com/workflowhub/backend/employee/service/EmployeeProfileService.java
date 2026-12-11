package com.workflowhub.backend.employee.service;

import com.workflowhub.backend.employee.dto.EmployeeProfileResponse;
import com.workflowhub.backend.employee.dto.UpdateEmployeeProfileRequest;

import java.util.List;

public interface EmployeeProfileService {

    EmployeeProfileResponse getMyProfile();

    EmployeeProfileResponse updateMyProfile(UpdateEmployeeProfileRequest request);

    List<EmployeeProfileResponse> getEmployees();

    EmployeeProfileResponse getEmployee(Long userId);

    EmployeeProfileResponse updateEmployee(
            Long userId,
            UpdateEmployeeProfileRequest request
    );
}
