package com.nexusops.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.nio.charset.StandardCharsets;
import java.time.Duration;

@ConfigurationProperties(prefix = "security.jwt")
public record JwtProperties(

        String secret,
        String issuer,
        Duration accessTokenTtl,
        Duration refreshTokenTtl
) {

    public JwtProperties {

        if (secret == null ||
                secret.getBytes(StandardCharsets.UTF_8).length < 32) {

            throw new IllegalArgumentException(
                    "JWT secret must contain at least 32 bytes"
            );
        }

        if (issuer == null || issuer.isBlank()) {
            throw new IllegalArgumentException(
                    "JWT issuer is required"
            );
        }

        if (accessTokenTtl == null ||
                accessTokenTtl.isZero() ||
                accessTokenTtl.isNegative()) {

            throw new IllegalArgumentException(
                    "JWT access-token TTL must be positive"
            );
        }

        if (refreshTokenTtl == null ||
                refreshTokenTtl.isZero() ||
                refreshTokenTtl.isNegative()) {

            throw new IllegalArgumentException(
                    "Refresh-token TTL must be positive"
            );
        }
    }
}