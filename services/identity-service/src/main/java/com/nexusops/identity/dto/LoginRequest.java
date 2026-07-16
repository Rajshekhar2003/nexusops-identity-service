package com.nexusops.identity.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequest(

        @NotBlank(message = "Tenant code is required")
        @Size(
                min = 3,
                max = 50,
                message = "Tenant code must be between 3 and 50 characters"
        )
        String tenantCode,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        String email,

        @NotBlank(message = "Password is required")
        String password
) {
}