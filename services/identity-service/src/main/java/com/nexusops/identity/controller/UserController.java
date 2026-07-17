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

import com.nexusops.identity.dto.UpdateUserStatusRequest;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import com.nexusops.identity.dto.UpdateUserRolesRequest;
import org.springframework.web.bind.annotation.PutMapping;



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
    @PutMapping("/{id}/roles")
    public ResponseEntity<UserResponse> updateUserRoles(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRolesRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        Long tenantId = extractTenantId(jwt);

        return ResponseEntity.ok(
                userService.updateUserRoles(
                        tenantId,
                        authenticatedUserId,
                        id,
                        request
                )
        );
    }
    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> updateUserStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserStatusRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long authenticatedUserId =
                Long.valueOf(jwt.getSubject());

        Long tenantId = extractTenantId(jwt);

        return ResponseEntity.ok(
                userService.updateUserStatus(
                        tenantId,
                        authenticatedUserId,
                        id,
                        request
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