package com.nexusops.identity.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(
        prefix = "security.bootstrap.platform-admin"
)
public record PlatformAdminProperties(

        boolean enabled,
        String tenantName,
        String tenantCode,
        String firstName,
        String lastName,
        String email,
        String password
) {

    public PlatformAdminProperties {

        if (enabled) {
            requireText(tenantName, "Platform tenant name");
            requireText(tenantCode, "Platform tenant code");
            requireText(firstName, "Platform admin first name");
            requireText(lastName, "Platform admin last name");
            requireText(email, "Platform admin email");
            requireText(password, "Platform admin password");

            if (!email.contains("@") ||
                    email.length() > 150) {
                throw new IllegalArgumentException(
                        "Platform admin email is invalid"
                );
            }

            if (password.length() < 8 ||
                    password.length() > 72) {
                throw new IllegalArgumentException(
                        "Platform admin password must be " +
                                "between 8 and 72 characters"
                );
            }
        }
    }

    private static void requireText(
            String value,
            String fieldName
    ) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    fieldName + " is required"
            );
        }
    }
}