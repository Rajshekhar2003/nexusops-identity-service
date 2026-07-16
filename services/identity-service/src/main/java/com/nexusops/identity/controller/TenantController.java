package com.nexusops.identity.controller;

import com.nexusops.identity.dto.CreateTenantRequest;
import com.nexusops.identity.dto.PageResponse;
import com.nexusops.identity.dto.TenantResponse;
import com.nexusops.identity.dto.UpdateTenantRequest;
import com.nexusops.identity.dto.UpdateTenantStatusRequest;
import com.nexusops.identity.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    public ResponseEntity<TenantResponse> createTenant(
            @Valid @RequestBody CreateTenantRequest request
    ) {

        TenantResponse response =
                tenantService.createTenant(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<PageResponse<TenantResponse>> getAllTenants(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(defaultValue = "createdAt")
            String sortBy,

            @RequestParam(defaultValue = "desc")
            String sortDir,

            @RequestParam(required = false)
            String search,

            @RequestParam(required = false)
            Boolean active
    ) {

        PageResponse<TenantResponse> response =
                tenantService.getAllTenants(
                        page,
                        size,
                        sortBy,
                        sortDir,
                        search,
                        active
                );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse> getTenantById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                tenantService.getTenantById(id)
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse> updateTenant(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTenantRequest request
    ) {

        return ResponseEntity.ok(
                tenantService.updateTenant(id, request)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TenantResponse> updateTenantStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTenantStatusRequest request
    ) {

        return ResponseEntity.ok(
                tenantService.updateTenantStatus(id, request)
        );
    }
}