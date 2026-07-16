package com.nexusops.identity.service;

import com.nexusops.identity.dto.AuthResponse;
import com.nexusops.identity.dto.LoginRequest;
import com.nexusops.identity.dto.UserResponse;
import com.nexusops.identity.entity.Role;
import com.nexusops.identity.entity.User;
import com.nexusops.identity.entity.enums.RoleName;
import com.nexusops.identity.exception.ResourceNotFoundException;
import com.nexusops.identity.repository.UserRepository;
import com.nexusops.identity.security.TenantUserDetailsService;
import com.nexusops.identity.security.TenantUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String loginIdentifier =
                TenantUserDetailsService.buildLoginIdentifier(
                        request.tenantCode(),
                        request.email()
                );

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                loginIdentifier,
                                request.password()
                        )
                );

        TenantUserPrincipal principal =
                (TenantUserPrincipal)
                        authentication.getPrincipal();

        User user = userRepository
                .findById(principal.getUserId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user no longer exists"
                        )
                );

        JwtTokenService.GeneratedToken generatedToken =
                jwtTokenService.generateAccessToken(
                        principal
                );

        return new AuthResponse(
                generatedToken.value(),
                "Bearer",
                generatedToken.expiresInSeconds(),
                mapToResponse(user)
        );
    }

    private UserResponse mapToResponse(User user) {

        List<RoleName> roles = user
                .getRoles()
                .stream()
                .map(Role::getName)
                .sorted()
                .toList();

        return new UserResponse(
                user.getId(),
                user.getTenant().getId(),
                user.getTenant().getCode(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.isActive(),
                user.isEmailVerified(),
                roles,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}