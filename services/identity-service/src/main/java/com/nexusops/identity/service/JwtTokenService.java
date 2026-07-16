package com.nexusops.identity.service;

import com.nexusops.identity.config.JwtProperties;
import com.nexusops.identity.security.TenantUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JwtTokenService {

    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public GeneratedToken generateAccessToken(
            TenantUserPrincipal principal
    ) {

        Instant issuedAt = Instant.now();

        Instant expiresAt = issuedAt.plus(
                jwtProperties.accessTokenTtl()
        );

        List<String> roles = principal
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .sorted()
                .toList();

        JwtClaimsSet claims = JwtClaimsSet
                .builder()
                .issuer(jwtProperties.issuer())
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .subject(
                        principal
                                .getUserId()
                                .toString()
                )
                .claim(
                        "userId",
                        principal.getUserId()
                )
                .claim(
                        "tenantId",
                        principal.getTenantId()
                )
                .claim(
                        "tenantCode",
                        principal.getTenantCode()
                )
                .claim(
                        "email",
                        principal.getEmail()
                )
                .claim(
                        "roles",
                        roles
                )
                .build();

        JwsHeader jwsHeader = JwsHeader
                .with(MacAlgorithm.HS256)
                .build();

        Jwt jwt = jwtEncoder.encode(
                JwtEncoderParameters.from(
                        jwsHeader,
                        claims
                )
        );

        return new GeneratedToken(
                jwt.getTokenValue(),
                jwtProperties
                        .accessTokenTtl()
                        .toSeconds()
        );
    }

    public record GeneratedToken(

            String value,
            long expiresInSeconds
    ) {
    }
}