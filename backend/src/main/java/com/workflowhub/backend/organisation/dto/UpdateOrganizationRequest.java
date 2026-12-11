package com.workflowhub.backend.organisation.dto;

import jakarta.validation.constraints.Size;

/**
 * Request used for PUT and PATCH organization updates.
 *
 * We intentionally do not use @NotBlank here because PATCH
 * allows the client to send only the field it wants to change.
 */
public record UpdateOrganizationRequest(

        @Size(
                max = 100,
                message = "Organization name must not exceed 100 characters"
        )
        String name,

        @Size(
                max = 100,
                message = "Organization slug must not exceed 100 characters"
        )
        String slug,

        @Size(
                max = 30,
                message = "Organization status must not exceed 30 characters"
        )
        String status
) {
}