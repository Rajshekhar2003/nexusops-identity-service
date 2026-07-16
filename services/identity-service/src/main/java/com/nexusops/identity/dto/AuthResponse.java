package com.nexusops.identity.dto;

public record AuthResponse(

        String accessToken,
        String tokenType,
        long expiresInSeconds,
        UserResponse user
) {
}