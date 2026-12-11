package com.workflowhub.backend.organisation.dto;

public record OrganizationResponse(

        Long id,

        String name,

        String slug,

        String status,

        Long primaryLocationId,

        String primaryLocationName,

        String city,

        String state,

        String country,

        String postalCode,

        String role
) {
}