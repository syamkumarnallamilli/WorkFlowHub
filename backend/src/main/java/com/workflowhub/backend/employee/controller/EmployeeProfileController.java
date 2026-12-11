package com.workflowhub.backend.employee.controller;

import com.workflowhub.backend.employee.dto.EmployeeProfileResponse;
import com.workflowhub.backend.employee.dto.UpdateEmployeeProfileRequest;
import com.workflowhub.backend.employee.service.EmployeeProfileService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeProfileController {

    private final EmployeeProfileService employeeProfileService;

    public EmployeeProfileController(
            EmployeeProfileService employeeProfileService
    ) {
        this.employeeProfileService = employeeProfileService;
    }

    @GetMapping("/me/profile")
    public ResponseEntity<EmployeeProfileResponse> getMyProfile() {
        return ResponseEntity.ok(
                employeeProfileService.getMyProfile()
        );
    }

    @PutMapping("/me/profile")
    public ResponseEntity<EmployeeProfileResponse> updateMyProfile(
            @Valid @RequestBody UpdateEmployeeProfileRequest request
    ) {
        return ResponseEntity.ok(
                employeeProfileService.updateMyProfile(request)
        );
    }

    @GetMapping
    public ResponseEntity<List<EmployeeProfileResponse>> getEmployees() {
        return ResponseEntity.ok(
                employeeProfileService.getEmployees()
        );
    }

    @GetMapping("/{userId}")
    public ResponseEntity<EmployeeProfileResponse> getEmployee(
            @PathVariable Long userId
    ) {
        return ResponseEntity.ok(
                employeeProfileService.getEmployee(userId)
        );
    }

    @PutMapping("/{userId}/profile")
    public ResponseEntity<EmployeeProfileResponse> updateEmployee(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateEmployeeProfileRequest request
    ) {
        return ResponseEntity.ok(
                employeeProfileService.updateEmployee(
                        userId,
                        request
                )
        );
    }
}
