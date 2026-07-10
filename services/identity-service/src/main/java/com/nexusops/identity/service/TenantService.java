package com.nexusops.identity.service;

import com.nexusops.identity.dto.CreateTenantRequest;
import com.nexusops.identity.dto.TenantResponse;
import com.nexusops.identity.dto.UpdateTenantRequest;
import com.nexusops.identity.dto.UpdateTenantStatusRequest;
import com.nexusops.identity.entity.Tenant;
import com.nexusops.identity.exception.DuplicateResourceException;
import com.nexusops.identity.exception.ResourceNotFoundException;
import com.nexusops.identity.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TenantService {

    private final TenantRepository tenantRepository;

    @Transactional
    public TenantResponse createTenant(CreateTenantRequest request) {

        String normalizedName = request.name().trim();
        String normalizedCode = request.code().trim().toUpperCase();

        if (tenantRepository.existsByName(normalizedName)) {
            throw new DuplicateResourceException(
                    "Tenant name already exists: " + normalizedName
            );
        }

        if (tenantRepository.existsByCode(normalizedCode)) {
            throw new DuplicateResourceException(
                    "Tenant code already exists: " + normalizedCode
            );
        }

        Tenant tenant = Tenant.builder()
                .name(normalizedName)
                .code(normalizedCode)
                .build();

        Tenant savedTenant = tenantRepository.save(tenant);

        return mapToResponse(savedTenant);
    }
    @Transactional(readOnly = true)
    public List<TenantResponse> getAllTenants() {
        return tenantRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    @Transactional(readOnly = true)
    public TenantResponse getTenantById(Long id) {

        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Tenant not found with id: " + id
                        )
                );

        return mapToResponse(tenant);
    }
    @Transactional
    public TenantResponse updateTenant(Long id, UpdateTenantRequest request) {

        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Tenant not found with id: " + id
                        )
                );

        String normalizedName = request.name().trim();
        String normalizedCode = request.code().trim().toUpperCase();

        if (tenantRepository.existsByNameAndIdNot(normalizedName, id)) {
            throw new DuplicateResourceException(
                    "Tenant name already exists: " + normalizedName
            );
        }

        if (tenantRepository.existsByCodeAndIdNot(normalizedCode, id)) {
            throw new DuplicateResourceException(
                    "Tenant code already exists: " + normalizedCode
            );
        }

        tenant.setName(normalizedName);
        tenant.setCode(normalizedCode);

        Tenant updatedTenant = tenantRepository.saveAndFlush(tenant);

        return mapToResponse(updatedTenant);
    }
    @Transactional
    public TenantResponse updateTenantStatus(
            Long id,
            UpdateTenantStatusRequest request
    ) {
        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Tenant not found with id: " + id
                        )
                );

        tenant.setActive(request.active());

        Tenant updatedTenant = tenantRepository.saveAndFlush(tenant);

        return mapToResponse(updatedTenant);
    }

    private TenantResponse mapToResponse(Tenant tenant) {
        return new TenantResponse(
                tenant.getId(),
                tenant.getName(),
                tenant.getCode(),
                tenant.isActive(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }
}