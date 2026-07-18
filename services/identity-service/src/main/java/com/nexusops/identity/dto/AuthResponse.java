package com.nexusops.identity.dto;

public record AuthResponse(

        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresInSeconds,
        long refreshExpiresInSeconds,
        UserResponse user
) {
}