package com.nexusops.identity.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationConverter jwtAuthenticationConverter
    ) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )
                .authorizeHttpRequests(auth -> auth

                        /*
                         * Public authentication and health endpoints.
                         */
                        .requestMatchers(
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/logout",
                                "/actuator/health"
                        )
                        .permitAll()

                        /*
                         * Only a platform administrator can register
                         * the first administrator for a tenant.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/register"
                        )
                        .hasRole("PLATFORM_ADMIN")

                        /*
                         * All tenant-management operations require
                         * platform-administrator authority.
                         */
                        .requestMatchers(
                                "/api/v1/tenants",
                                "/api/v1/tenants/**"
                        )
                        .hasRole("PLATFORM_ADMIN")

                        /*
                         * Every authenticated user can view
                         * their own profile.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/users/me"
                        )
                        .authenticated()

                        /*
                         * Tenant administrators can list and
                         * create users in their own tenant.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/users"
                        )
                        .hasRole("TENANT_ADMIN")

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/users"
                        )
                        .hasRole("TENANT_ADMIN")

                        /*
                         * Tenant administrators can manage user
                         * status and roles within their tenant.
                         */
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/users/*/status"
                        )
                        .hasRole("TENANT_ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/users/*/roles"
                        )
                        .hasRole("TENANT_ADMIN")

                        /*
                         * Any authenticated user can change
                         * their own password.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/auth/change-password"
                        )
                        .authenticated()

                        .anyRequest()
                        .authenticated()
                )
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                )
                .httpBasic(httpBasic ->
                        httpBasic.disable()
                );

        return http.build();
    }

    @Bean
    public JwtAuthenticationConverter
    jwtAuthenticationConverter() {

        JwtGrantedAuthoritiesConverter rolesConverter =
                new JwtGrantedAuthoritiesConverter();

        rolesConverter.setAuthoritiesClaimName("roles");
        rolesConverter.setAuthorityPrefix("");

        JwtAuthenticationConverter authenticationConverter =
                new JwtAuthenticationConverter();

        authenticationConverter
                .setJwtGrantedAuthoritiesConverter(
                        rolesConverter
                );

        authenticationConverter.setPrincipalClaimName(
                "email"
        );

        return authenticationConverter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {

        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }
}