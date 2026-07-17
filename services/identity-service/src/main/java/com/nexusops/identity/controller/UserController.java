package com.nexusops.identity.controller;

import com.nexusops.identity.dto.CreateUserRequest;
import com.nexusops.identity.dto.PageResponse;
import com.nexusops.identity.dto.UserResponse;
import com.nexusops.identity.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<PageResponse<UserResponse>> getUsers(
            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String sortDir,

            @AuthenticationPrincipal Jwt jwt
    ) {

        Long tenantId = extractTenantId(jwt);

        return ResponseEntity.ok(
                userService.getUsersForTenant(
                        tenantId,
                        page,
                        size,
                        sortBy,
                        sortDir
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.valueOf(jwt.getSubject());
        Long tenantId = extractTenantId(jwt);

        return ResponseEntity.ok(
                userService.getCurrentUser(
                        userId,
                        tenantId
                )
        );
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody CreateUserRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long tenantId = extractTenantId(jwt);

        UserResponse response =
                userService.createUserForTenant(
                        tenantId,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    private Long extractTenantId(Jwt jwt) {

        Number tenantIdClaim = jwt.getClaim("tenantId");

        return tenantIdClaim.longValue();
    }
}