package com.nexusops.identity.controller;

import com.nexusops.identity.dto.AuthResponse;
import com.nexusops.identity.dto.LoginRequest;
import com.nexusops.identity.dto.RefreshTokenRequest;
import com.nexusops.identity.dto.RegisterUserRequest;
import com.nexusops.identity.dto.UserResponse;
import com.nexusops.identity.service.AuthenticationService;
import com.nexusops.identity.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.nexusops.identity.dto.ChangePasswordRequest;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final AuthenticationService authenticationService;

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerFirstTenantAdmin(
            @Valid @RequestBody RegisterUserRequest request
    ) {

        UserResponse response =
                userService.registerFirstTenantAdmin(
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authenticationService.login(request)
        );
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        return ResponseEntity.ok(
                authenticationService.refresh(request)
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @Valid @RequestBody RefreshTokenRequest request
    ) {

        authenticationService.logout(request);

        return ResponseEntity
                .noContent()
                .build();
    }
    @PostMapping("/change-password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.valueOf(
                jwt.getSubject()
        );

        Number tenantIdClaim =
                jwt.getClaim("tenantId");

        Long tenantId =
                tenantIdClaim.longValue();

        authenticationService.changePassword(
                userId,
                tenantId,
                request
        );

        return ResponseEntity
                .noContent()
                .build();
    }
}