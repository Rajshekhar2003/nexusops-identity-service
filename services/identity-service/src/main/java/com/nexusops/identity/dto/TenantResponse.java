package com.nexusops.identity.dto;

import java.time.LocalDateTime;

public record TenantResponse(
        Long id,
        String name,
        String code,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}