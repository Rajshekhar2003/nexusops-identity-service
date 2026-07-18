package com.nexusops.identity.config;

import com.nexusops.identity.entity.Role;
import com.nexusops.identity.entity.enums.RoleName;
import com.nexusops.identity.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
@Order(1)
public class RoleInitializer implements ApplicationRunner {

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {

        List<Role> missingRoles = Arrays
                .stream(RoleName.values())
                .filter(roleName ->
                        !roleRepository.existsByName(roleName)
                )
                .map(roleName ->
                        Role.builder()
                                .name(roleName)
                                .build()
                )
                .toList();

        if (!missingRoles.isEmpty()) {

            roleRepository.saveAll(missingRoles);

            log.info(
                    "Initialized {} default roles",
                    missingRoles.size()
            );
        }
    }
}