package com.nexusops.identity.service;

import com.nexusops.identity.dto.CreateUserRequest;
import com.nexusops.identity.dto.PageResponse;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.nexusops.identity.dto.UpdateUserStatusRequest;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import com.nexusops.identity.dto.UpdateUserRolesRequest;



@Service
@RequiredArgsConstructor
public class UserService {

    private static final Set<String> ALLOWED_USER_SORT_FIELDS =
            Set.of(
                    "id",
                    "firstName",
                    "lastName",
                    "email",
                    "active",
                    "emailVerified",
                    "createdAt",
                    "updatedAt"
            );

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
                                "Tenant not found with id: " +
                                        tenantId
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
    public PageResponse<UserResponse> getUsersForTenant(
            Long tenantId,
            int page,
            int size,
            String sortBy,
            String sortDir
    ) {

        validateUserPagination(page, size);
        validateUserSortField(sortBy);

        Sort.Direction direction =
                resolveUserSortDirection(sortDir);

        Sort sort = Sort.by(direction, sortBy);

        /*
         * Provides stable pagination when several users have
         * the same value in the selected sorting field.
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

        Page<UserResponse> userPage = userRepository
                .findAllByTenant_Id(tenantId, pageable)
                .map(this::mapToResponse);

        return PageResponse.from(userPage);
    }
    @Transactional
    public UserResponse updateUserRoles(
            Long tenantId,
            Long authenticatedUserId,
            Long targetUserId,
            UpdateUserRolesRequest request
    ) {

        User user = userRepository
                .findByIdAndTenant_Id(
                        targetUserId,
                        tenantId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " +
                                        targetUserId
                        )
                );

        Set<RoleName> requestedRoles =
                Set.copyOf(request.roles());

        if (authenticatedUserId.equals(targetUserId)
                && !requestedRoles.contains(
                RoleName.TENANT_ADMIN
        )) {
            throw new InvalidRequestException(
                    "You cannot remove the TENANT_ADMIN role " +
                            "from your own account"
            );
        }

        List<Role> roles = roleRepository
                .findAllByNameIn(requestedRoles);

        if (roles.size() != requestedRoles.size()) {
            throw new IllegalStateException(
                    "One or more requested roles are not initialized"
            );
        }

        user.getRoles().clear();
        user.getRoles().addAll(roles);

        User updatedUser =
                userRepository.saveAndFlush(user);

        return mapToResponse(updatedUser);
    }
    @Transactional
    public UserResponse updateUserStatus(
            Long tenantId,
            Long authenticatedUserId,
            Long targetUserId,
            UpdateUserStatusRequest request
    ) {

        if (authenticatedUserId.equals(targetUserId)
                && Boolean.FALSE.equals(request.active())) {
            throw new InvalidRequestException(
                    "You cannot deactivate your own account"
            );
        }

        User user = userRepository
                .findByIdAndTenant_Id(
                        targetUserId,
                        tenantId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with id: " +
                                        targetUserId
                        )
                );

        user.setActive(request.active());

        User updatedUser =
                userRepository.saveAndFlush(user);

        return mapToResponse(updatedUser);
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

    private void validateUserPagination(
            int page,
            int size
    ) {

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

    private void validateUserSortField(String sortBy) {

        if (!ALLOWED_USER_SORT_FIELDS.contains(sortBy)) {
            throw new InvalidRequestException(
                    "Invalid user sort field: " +
                            sortBy +
                            ". Allowed fields: " +
                            ALLOWED_USER_SORT_FIELDS
            );
        }
    }

    private Sort.Direction resolveUserSortDirection(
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