package com.nexusops.identity.repository;

import com.nexusops.identity.entity.RefreshToken;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RefreshTokenRepository
        extends JpaRepository<RefreshToken, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select refreshToken
            from RefreshToken refreshToken
            where refreshToken.tokenHash = :tokenHash
            """)
    Optional<RefreshToken> findByTokenHashForUpdate(
            @Param("tokenHash") String tokenHash
    );

    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
            update RefreshToken refreshToken
            set refreshToken.revokedAt = :revokedAt
            where refreshToken.familyId = :familyId
              and refreshToken.revokedAt is null
            """)
    int revokeActiveTokensByFamilyId(
            @Param("familyId") String familyId,
            @Param("revokedAt") Instant revokedAt
    );
    @Modifying(
            clearAutomatically = true,
            flushAutomatically = true
    )
    @Query("""
        update RefreshToken refreshToken
        set refreshToken.revokedAt = :revokedAt
        where refreshToken.user.id = :userId
          and refreshToken.revokedAt is null
        """)
    int revokeActiveTokensByUserId(
            @Param("userId") Long userId,
            @Param("revokedAt") Instant revokedAt
    );
}