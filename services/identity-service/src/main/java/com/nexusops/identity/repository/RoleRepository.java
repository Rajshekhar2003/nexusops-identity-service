package com.nexusops.identity.repository;

import com.nexusops.identity.entity.Role;
import com.nexusops.identity.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface RoleRepository
        extends JpaRepository<Role, Long> {

    Optional<Role> findByName(RoleName name);

    List<Role> findAllByNameIn(Set<RoleName> names);

    boolean existsByName(RoleName name);
}