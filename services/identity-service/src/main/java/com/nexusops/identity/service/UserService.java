package com.nexusops.identity.service;

import com.nexusops.identity.dto.RegisterUserRequest;
import com.nexusops.identity.dto.UserResponse;
import com.nexusops.identity.entity.Role;
import com.nexusops.identity.entity.Tenant;
import com.nexusops.identity.entity.User;
import com.nexusops.identity.entity.enums.RoleName;
import com.nexusops.identity.exception.DuplicateResourceException;
import com.nexusops.identity.exception.InvalidRequestException;
import com.nexusops.identity.exception.ResourceNotFoundException;
import com.nexusops.identity.repository.RoleRepository;
import com.nexusops.identity.repository.TenantRepository;
import com.nexusops.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nexusops.identity.dto.CreateUserRequest;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public UserResponse registerFirstTenantAdmin(
            RegisterUserRequest request
    ) {

        String normalizedTenantCode = request
                .tenantCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        String normalizedFirstName = request
                .firstName()
                .trim();

        String normalizedLastName = request
                .lastName()
                .trim();

        String normalizedEmail = request
                .email()
                .trim()
                .toLowerCase(Locale.ROOT);

        Tenant tenant = tenantRepository
                .findByCodeForUpdate(normalizedTenantCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Tenant not found with code: " +
                                        normalizedTenantCode
                        )
                );

        if (!tenant.isActive()) {
            throw new InvalidRequestException(
                    "Cannot register a user for inactive tenant: " +
                            normalizedTenantCode
            );
        }

        if (userRepository.existsByTenant_Id(tenant.getId())) {
            throw new DuplicateResourceException(
                    "Tenant registration is already completed for: " +
                            normalizedTenantCode
            );
        }

        if (userRepository
                .existsByTenant_IdAndEmailIgnoreCase(
                        tenant.getId(),
                        normalizedEmail
                )) {
            throw new DuplicateResourceException(
                    "Email already exists for this tenant: " +
                            normalizedEmail
            );
        }

        Role tenantAdminRole = roleRepository
                .findByName(RoleName.TENANT_ADMIN)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "Required role is not initialized: " +
                                        RoleName.TENANT_ADMIN
                        )
                );

        User user = User.builder()
                .tenant(tenant)
                .firstName(normalizedFirstName)
                .lastName(normalizedLastName)
                .email(normalizedEmail)
                .passwordHash(
                        passwordEncoder.encode(
                                request.password()
                        )
                )
                .roles(
                        new HashSet<>(
                                Set.of(tenantAdminRole)
                        )
                )
                .build();

        User savedUser = userRepository.saveAndFlush(user);

        return mapToResponse(savedUser);
    }
    @Transactional
    public UserResponse createUserForTenant(
            Long tenantId,
            CreateUserRequest request
    ) {

        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Tenant not found with id: " + tenantId
                        )
                );

        if (!tenant.isActive()) {
            throw new InvalidRequestException(
                    "Cannot create a user for an inactive tenant"
            );
        }

        String normalizedFirstName = request
                .firstName()
                .trim();

        String normalizedLastName = request
                .lastName()
                .trim();

        String normalizedEmail = request
                .email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository
                .existsByTenant_IdAndEmailIgnoreCase(
                        tenantId,
                        normalizedEmail
                )) {
            throw new DuplicateResourceException(
                    "Email already exists for this tenant: " +
                            normalizedEmail
            );
        }

        Set<RoleName> requestedRoles =
                Set.copyOf(request.roles());

        List<Role> roles = roleRepository
                .findAllByNameIn(requestedRoles);

        if (roles.size() != requestedRoles.size()) {
            throw new IllegalStateException(
                    "One or more requested roles are not initialized"
            );
        }

        User user = User.builder()
                .tenant(tenant)
                .firstName(normalizedFirstName)
                .lastName(normalizedLastName)
                .email(normalizedEmail)
                .passwordHash(
                        passwordEncoder.encode(
                                request.password()
                        )
                )
                .roles(new HashSet<>(roles))
                .build();

        User savedUser = userRepository.saveAndFlush(user);

        return mapToResponse(savedUser);
    }
    @Transactional(readOnly = true)
    public UserResponse getCurrentUser(
            Long userId,
            Long tenantId
    ) {

        User user = userRepository
                .findByIdAndTenant_Id(userId, tenantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Authenticated user not found"
                        )
                );

        return mapToResponse(user);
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