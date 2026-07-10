package com.nexusops.identity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateTenantRequest(

        @NotBlank(message = "Tenant name is required")
        @Size(max = 100, message = "Tenant name must not exceed 100 characters")
        String name,

        @NotBlank(message = "Tenant code is required")
        @Size(min = 3, max = 50, message = "Tenant code must be between 3 and 50 characters")
        String code
) {
}