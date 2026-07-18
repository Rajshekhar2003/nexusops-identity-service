package com.nexusops.identity.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(
        PlatformAdminProperties.class
)
public class PlatformAdminConfig {
}