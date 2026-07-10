package com.nexusops.identity.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateTenantStatusRequest(

        @NotNull(message = "Active status is required")
        Boolean active
) {
}