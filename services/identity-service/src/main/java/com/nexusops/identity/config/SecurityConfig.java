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
                        .requestMatchers(
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/refresh",
                                "/api/v1/auth/logout",
                                "/actuator/health"
                        )
                        .permitAll()

                        /*
                         * Temporarily public so a new tenant can be
                         * bootstrapped before PLATFORM_ADMIN is added.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/tenants"
                        )
                        .permitAll()

                        /*
                         * Every authenticated user can view
                         * their own profile.
                         */
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/users/me"
                        )
                        .authenticated()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/users"
                        )
                        .hasRole("TENANT_ADMIN")

                        /*
                         * Only tenant administrators can create
                         * users inside their own tenant.
                         */
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/users"
                        )
                        .hasRole("TENANT_ADMIN")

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