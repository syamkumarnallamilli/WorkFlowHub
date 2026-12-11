package com.workflowhub.backend.auth.dto;

import java.util.List;

public record AuthResponse(
        String accessToken,
        UserResponse user,
        List<OrganizationContextResponse> organizations
) {
}