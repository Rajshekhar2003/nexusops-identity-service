package com.nexusops.identity.dto;

import com.nexusops.identity.entity.enums.RoleName;

import java.time.LocalDateTime;
import java.util.List;

public record UserResponse(

        Long id,
        Long tenantId,
        String tenantCode,
        String firstName,
        String lastName,
        String email,
        boolean active,
        boolean emailVerified,
        List<RoleName> roles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}