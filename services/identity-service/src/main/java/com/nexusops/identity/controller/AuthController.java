package com.nexusops.identity.controller;

import com.nexusops.identity.dto.RegisterUserRequest;
import com.nexusops.identity.dto.UserResponse;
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
}