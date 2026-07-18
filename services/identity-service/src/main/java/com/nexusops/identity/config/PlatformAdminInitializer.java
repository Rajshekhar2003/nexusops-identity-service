package com.nexusops.identity.config;

import com.nexusops.identity.entity.Role;
import com.nexusops.identity.entity.Tenant;
import com.nexusops.identity.entity.User;
import com.nexusops.identity.entity.enums.RoleName;
import com.nexusops.identity.repository.RoleRepository;
import com.nexusops.identity.repository.TenantRepository;
import com.nexusops.identity.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(2)
public class PlatformAdminInitializer
        implements ApplicationRunner {

    private final PlatformAdminProperties properties;
    private final TenantRepository tenantRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        if (!properties.enabled()) {
            log.info(
                    "Platform administrator bootstrap is disabled"
            );
            return;
        }

        String tenantName = properties
                .tenantName()
                .trim();

        String tenantCode = properties
                .tenantCode()
                .trim()
                .toUpperCase(Locale.ROOT);

        String email = properties
                .email()
                .trim()
                .toLowerCase(Locale.ROOT);

        Tenant tenant = findOrCreatePlatformTenant(
                tenantName,
                tenantCode
        );

        Role platformAdminRole = roleRepository
                .findByName(RoleName.PLATFORM_ADMIN)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "PLATFORM_ADMIN role is not initialized"
                        )
                );

        Optional<User> existingUser = userRepository
                .findByTenant_IdAndEmailIgnoreCase(
                        tenant.getId(),
                        email
                );

        if (existingUser.isPresent()) {

            User user = existingUser.get();

            boolean hasPlatformAdminRole = user
                    .getRoles()
                    .stream()
                    .anyMatch(role ->
                            role.getName() ==
                                    RoleName.PLATFORM_ADMIN
                    );

            if (!hasPlatformAdminRole) {
                throw new IllegalStateException(
                        "Configured platform administrator email " +
                                "already belongs to a non-platform user"
                );
            }

            if (!user.isActive()) {
                throw new IllegalStateException(
                        "Configured platform administrator is inactive"
                );
            }

            log.info(
                    "Platform administrator already exists"
            );

            return;
        }

        User platformAdmin = User.builder()
                .tenant(tenant)
                .firstName(
                        properties.firstName().trim()
                )
                .lastName(
                        properties.lastName().trim()
                )
                .email(email)
                .passwordHash(
                        passwordEncoder.encode(
                                properties.password()
                        )
                )
                .roles(
                        new HashSet<>(
                                Set.of(platformAdminRole)
                        )
                )
                .build();

        userRepository.saveAndFlush(platformAdmin);

        log.info(
                "Initialized platform administrator for tenant {}",
                tenantCode
        );
    }

    private Tenant findOrCreatePlatformTenant(
            String tenantName,
            String tenantCode
    ) {

        Optional<Tenant> existingTenant =
                tenantRepository.findByCode(tenantCode);

        if (existingTenant.isPresent()) {

            Tenant tenant = existingTenant.get();

            if (!tenant.isActive()) {
                throw new IllegalStateException(
                        "Platform tenant is inactive"
                );
            }

            return tenant;
        }

        if (tenantRepository.existsByName(tenantName)) {
            throw new IllegalStateException(
                    "Platform tenant name already exists"
            );
        }

        Tenant tenant = Tenant.builder()
                .name(tenantName)
                .code(tenantCode)
                .build();

        return tenantRepository.saveAndFlush(tenant);
    }
}