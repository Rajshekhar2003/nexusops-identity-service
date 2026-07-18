package com.nexusops.identity.service;

import com.nexusops.identity.dto.AuthResponse;
import com.nexusops.identity.dto.LoginRequest;
import com.nexusops.identity.dto.RefreshTokenRequest;
import com.nexusops.identity.dto.UserResponse;
import com.nexusops.identity.entity.Role;
import com.nexusops.identity.entity.User;
import com.nexusops.identity.entity.enums.RoleName;
import com.nexusops.identity.exception.InvalidRefreshTokenException;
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
import com.nexusops.identity.dto.ChangePasswordRequest;
import com.nexusops.identity.exception.InvalidRequestException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    @Transactional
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

        RefreshTokenService.IssuedRefreshToken
                refreshToken =
                refreshTokenService.issue(user);

        return buildAuthResponse(
                user,
                principal,
                refreshToken
        );
    }

    @Transactional(
            noRollbackFor =
                    InvalidRefreshTokenException.class
    )
    public AuthResponse refresh(
            RefreshTokenRequest request
    ) {

        RefreshTokenService.RotatedRefreshToken
                rotatedRefreshToken =
                refreshTokenService.rotate(
                        request.refreshToken()
                );

        User user = rotatedRefreshToken.user();

        TenantUserPrincipal principal =
                TenantUserPrincipal.from(user);

        return buildAuthResponse(
                user,
                principal,
                rotatedRefreshToken.refreshToken()
        );
    }

    @Transactional
    public void logout(
            RefreshTokenRequest request
    ) {

        refreshTokenService.logout(
                request.refreshToken()
        );
    }
    @Transactional
    public void changePassword(
            Long userId,
            Long tenantId,
            ChangePasswordRequest request
    ) {

        User user = userRepository
                .findByIdAndTenant_Id(
                        userId,
                        tenantId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );

        if (!user.isActive() ||
                !user.getTenant().isActive()) {

            throw new InvalidRequestException(
                    "Cannot change password for an inactive account"
            );
        }

        if (!passwordEncoder.matches(
                request.currentPassword(),
                user.getPasswordHash()
        )) {
            throw new InvalidRequestException(
                    "Current password is incorrect"
            );
        }

        if (passwordEncoder.matches(
                request.newPassword(),
                user.getPasswordHash()
        )) {
            throw new InvalidRequestException(
                    "New password must be different " +
                            "from the current password"
            );
        }

        user.setPasswordHash(
                passwordEncoder.encode(
                        request.newPassword()
                )
        );

        userRepository.saveAndFlush(user);

        refreshTokenService.revokeAllForUser(
                userId
        );
    }

    private AuthResponse buildAuthResponse(
            User user,
            TenantUserPrincipal principal,
            RefreshTokenService.IssuedRefreshToken
                    refreshToken
    ) {

        JwtTokenService.GeneratedToken accessToken =
                jwtTokenService.generateAccessToken(
                        principal
                );

        return new AuthResponse(
                accessToken.value(),
                refreshToken.value(),
                "Bearer",
                accessToken.expiresInSeconds(),
                refreshToken.expiresInSeconds(),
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