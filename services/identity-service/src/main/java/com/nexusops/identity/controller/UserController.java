package com.nexusops.identity.controller;

import com.nexusops.identity.dto.UserResponse;
import com.nexusops.identity.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser(
            @AuthenticationPrincipal Jwt jwt
    ) {

        Long userId = Long.valueOf(jwt.getSubject());

        Number tenantIdClaim = jwt.getClaim("tenantId");
        Long tenantId = tenantIdClaim.longValue();

        return ResponseEntity.ok(
                userService.getCurrentUser(
                        userId,
                        tenantId
                )
        );
    }
}