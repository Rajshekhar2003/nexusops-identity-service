package com.nexusops.identity.repository;

import com.nexusops.identity.entity.Tenant;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TenantRepository
        extends JpaRepository<Tenant, Long>,
        JpaSpecificationExecutor<Tenant> {

    Optional<Tenant> findByCode(String code);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT tenant
            FROM Tenant tenant
            WHERE tenant.code = :code
            """)
    Optional<Tenant> findByCodeForUpdate(
            @Param("code") String code
    );

    boolean existsByName(String name);

    boolean existsByCode(String code);

    boolean existsByNameAndIdNot(
            String name,
            Long id
    );

    boolean existsByCodeAndIdNot(
            String code,
            Long id
    );
}