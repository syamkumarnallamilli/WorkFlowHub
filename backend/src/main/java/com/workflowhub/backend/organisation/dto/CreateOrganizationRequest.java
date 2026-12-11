package com.workflowhub.backend.organisation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateOrganizationRequest(

        @NotBlank(message = "Organization name is required")
        @Size(
                max = 100,
                message = "Organization name must not exceed 100 characters"
        )
        String name,

        @NotBlank(message = "Organization slug is required")
        @Size(
                max = 100,
                message = "Organization slug must not exceed 100 characters"
        )
        String slug,

        @NotBlank(message = "Location name is required")
        @Size(
                max = 100,
                message = "Location name must not exceed 100 characters"
        )
        String locationName,

        @NotBlank(message = "Address is required")
        @Size(
                max = 255,
                message = "Address must not exceed 255 characters"
        )
        String addressLine1,

        @NotBlank(message = "City is required")
        @Size(
                max = 100,
                message = "City must not exceed 100 characters"
        )
        String city,

        @NotBlank(message = "State is required")
        @Size(
                max = 100,
                message = "State must not exceed 100 characters"
        )
        String state,

        @NotBlank(message = "Country is required")
        @Size(
                max = 100,
                message = "Country must not exceed 100 characters"
        )
        String country,

        @NotBlank(message = "Postal code is required")
        @Size(
                max = 20,
                message = "Postal code must not exceed 20 characters"
        )
        String postalCode
) {
}