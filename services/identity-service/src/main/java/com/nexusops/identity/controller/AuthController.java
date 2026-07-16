package com.nexusops.identity.controller;

import com.nexusops.identity.dto.AuthResponse;
import com.nexusops.identity.dto.LoginRequest;
import com.nexusops.identity.dto.RegisterUserRequest;
import com.nexusops.identity.dto.UserResponse;
import com.nexusops.identity.service.AuthenticationService;
import com.nexusops.identity.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
                userService.registerFirstTenantAdmin(request);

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
}