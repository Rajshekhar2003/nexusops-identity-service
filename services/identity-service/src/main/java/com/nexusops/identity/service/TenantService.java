package com.nexusops.identity.service;

import com.nexusops.identity.dto.CreateTenantRequest;
import com.nexusops.identity.dto.PageResponse;
import com.nexusops.identity.dto.TenantResponse;
import com.nexusops.identity.dto.UpdateTenantRequest;
import com.nexusops.identity.dto.UpdateTenantStatusRequest;
import com.nexusops.identity.entity.Tenant;
import com.nexusops.identity.exception.DuplicateResourceException;
import com.nexusops.identity.exception.InvalidRequestException;
import com.nexusops.identity.exception.ResourceNotFoundException;
import com.nexusops.identity.repository.TenantRepository;
import com.nexusops.identity.specification.TenantSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class TenantService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id",
            "name",
            "code",
            "active",
            "createdAt",
            "updatedAt"
    );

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
    public PageResponse<TenantResponse> getAllTenants(
            int page,
            int size,
            String sortBy,
            String sortDir,
            String search,
            Boolean active
    ) {

        validatePagination(page, size);
        validateSortField(sortBy);

        Sort.Direction direction = resolveSortDirection(sortDir);

        Sort sort = Sort.by(direction, sortBy);

        /*
         * Adds ID as a secondary sorting field.
         * This provides stable pagination when multiple tenants
         * have the same value in the selected sorting field.
         */
        if (!sortBy.equals("id")) {
            sort = sort.and(
                    Sort.by(Sort.Direction.ASC, "id")
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );

        Specification<Tenant> specification =
                TenantSpecification.withFilters(
                        search,
                        active
                );

        Page<TenantResponse> tenantPage = tenantRepository
                .findAll(specification, pageable)
                .map(this::mapToResponse);

        return PageResponse.from(tenantPage);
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
    public TenantResponse updateTenant(
            Long id,
            UpdateTenantRequest request
    ) {

        Tenant tenant = tenantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Tenant not found with id: " + id
                        )
                );

        String normalizedName = request.name().trim();
        String normalizedCode = request.code().trim().toUpperCase();

        if (tenantRepository.existsByNameAndIdNot(
                normalizedName,
                id
        )) {
            throw new DuplicateResourceException(
                    "Tenant name already exists: " + normalizedName
            );
        }

        if (tenantRepository.existsByCodeAndIdNot(
                normalizedCode,
                id
        )) {
            throw new DuplicateResourceException(
                    "Tenant code already exists: " + normalizedCode
            );
        }

        tenant.setName(normalizedName);
        tenant.setCode(normalizedCode);

        Tenant updatedTenant =
                tenantRepository.saveAndFlush(tenant);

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

        Tenant updatedTenant =
                tenantRepository.saveAndFlush(tenant);

        return mapToResponse(updatedTenant);
    }

    private void validatePagination(int page, int size) {

        if (page < 0) {
            throw new InvalidRequestException(
                    "Page number must be zero or greater"
            );
        }

        if (size < 1 || size > 100) {
            throw new InvalidRequestException(
                    "Page size must be between 1 and 100"
            );
        }
    }

    private void validateSortField(String sortBy) {

        if (!ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidRequestException(
                    "Invalid sort field: " + sortBy +
                            ". Allowed fields: " + ALLOWED_SORT_FIELDS
            );
        }
    }

    private Sort.Direction resolveSortDirection(
            String sortDir
    ) {

        if ("asc".equalsIgnoreCase(sortDir)) {
            return Sort.Direction.ASC;
        }

        if ("desc".equalsIgnoreCase(sortDir)) {
            return Sort.Direction.DESC;
        }

        throw new InvalidRequestException(
                "Sort direction must be asc or desc"
        );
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