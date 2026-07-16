package com.nexusops.identity.repository;

import com.nexusops.identity.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository
        extends JpaRepository<User, Long> {

    boolean existsByTenant_Id(Long tenantId);

    boolean existsByTenant_IdAndEmailIgnoreCase(
            Long tenantId,
            String email
    );

    Optional<User> findByTenant_IdAndEmailIgnoreCase(
            Long tenantId,
            String email
    );

    Optional<User> findByIdAndTenant_Id(
            Long userId,
            Long tenantId
    );

    Page<User> findAllByTenant_Id(
            Long tenantId,
            Pageable pageable
    );

    @EntityGraph(
            attributePaths = {
                    "tenant",
                    "roles"
            }
    )
    Optional<User> findByTenant_CodeIgnoreCaseAndEmailIgnoreCase(
            String tenantCode,
            String email
    );
}