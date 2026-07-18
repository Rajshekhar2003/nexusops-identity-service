package com.nexusops.identity.service;

import com.nexusops.identity.config.JwtProperties;
import com.nexusops.identity.entity.RefreshToken;
import com.nexusops.identity.entity.User;
import com.nexusops.identity.exception.InvalidRefreshTokenException;
import com.nexusops.identity.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private static final int TOKEN_BYTE_LENGTH = 64;

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;

    private final SecureRandom secureRandom =
            new SecureRandom();

    @Transactional
    public IssuedRefreshToken issue(User user) {

        Instant issuedAt = Instant.now();

        String familyId = UUID
                .randomUUID()
                .toString();

        TokenMaterial tokenMaterial =
                generateTokenMaterial();

        RefreshToken refreshToken = RefreshToken.builder()
                .user(user)
                .familyId(familyId)
                .tokenHash(tokenMaterial.hash())
                .expiresAt(
                        issuedAt.plus(
                                jwtProperties.refreshTokenTtl()
                        )
                )
                .createdAt(issuedAt)
                .build();

        refreshTokenRepository.saveAndFlush(
                refreshToken
        );

        return new IssuedRefreshToken(
                tokenMaterial.rawValue(),
                jwtProperties
                        .refreshTokenTtl()
                        .toSeconds()
        );
    }

    @Transactional(
            noRollbackFor =
                    InvalidRefreshTokenException.class
    )
    public RotatedRefreshToken rotate(
            String rawRefreshToken
    ) {

        String tokenHash = hashToken(
                rawRefreshToken
        );

        RefreshToken currentToken =
                refreshTokenRepository
                        .findByTokenHashForUpdate(
                                tokenHash
                        )
                        .orElseThrow(
                                InvalidRefreshTokenException::new
                        );

        Instant now = Instant.now();

        if (currentToken.isRevoked()) {

            revokeFamily(
                    currentToken.getFamilyId(),
                    now
            );

            throw new InvalidRefreshTokenException();
        }

        if (currentToken.isExpiredAt(now)) {

            revokeFamily(
                    currentToken.getFamilyId(),
                    now
            );

            throw new InvalidRefreshTokenException();
        }

        User user = currentToken.getUser();

        if (!user.isActive() ||
                !user.getTenant().isActive()) {

            revokeFamily(
                    currentToken.getFamilyId(),
                    now
            );

            throw new InvalidRefreshTokenException();
        }

        TokenMaterial replacementMaterial =
                generateTokenMaterial();

        currentToken.revoke(
                now,
                replacementMaterial.hash()
        );

        RefreshToken replacementToken =
                RefreshToken.builder()
                        .user(user)
                        .familyId(
                                currentToken.getFamilyId()
                        )
                        .tokenHash(
                                replacementMaterial.hash()
                        )
                        .expiresAt(
                                now.plus(
                                        jwtProperties
                                                .refreshTokenTtl()
                                )
                        )
                        .createdAt(now)
                        .build();

        refreshTokenRepository.saveAndFlush(
                replacementToken
        );

        return new RotatedRefreshToken(
                user,
                new IssuedRefreshToken(
                        replacementMaterial.rawValue(),
                        jwtProperties
                                .refreshTokenTtl()
                                .toSeconds()
                )
        );
    }

    @Transactional
    public void logout(String rawRefreshToken) {

        String tokenHash = hashToken(
                rawRefreshToken
        );

        refreshTokenRepository
                .findByTokenHashForUpdate(tokenHash)
                .ifPresent(refreshToken ->
                        revokeFamily(
                                refreshToken.getFamilyId(),
                                Instant.now()
                        )
                );
    }

    @Transactional
    public void revokeAllForUser(Long userId) {

        refreshTokenRepository
                .revokeActiveTokensByUserId(
                        userId,
                        Instant.now()
                );
    }

    private void revokeFamily(
            String familyId,
            Instant revokedAt
    ) {

        refreshTokenRepository
                .revokeActiveTokensByFamilyId(
                        familyId,
                        revokedAt
                );
    }

    private TokenMaterial generateTokenMaterial() {

        byte[] randomBytes =
                new byte[TOKEN_BYTE_LENGTH];

        secureRandom.nextBytes(randomBytes);

        String rawValue = Base64
                .getUrlEncoder()
                .withoutPadding()
                .encodeToString(randomBytes);

        return new TokenMaterial(
                rawValue,
                hashToken(rawValue)
        );
    }

    private String hashToken(String rawToken) {

        try {
            MessageDigest messageDigest =
                    MessageDigest.getInstance(
                            "SHA-256"
                    );

            byte[] hash = messageDigest.digest(
                    rawToken.getBytes(
                            StandardCharsets.UTF_8
                    )
            );

            return HexFormat
                    .of()
                    .formatHex(hash);

        } catch (NoSuchAlgorithmException exception) {

            throw new IllegalStateException(
                    "SHA-256 algorithm is unavailable",
                    exception
            );
        }
    }

    private record TokenMaterial(
            String rawValue,
            String hash
    ) {
    }

    public record IssuedRefreshToken(
            String value,
            long expiresInSeconds
    ) {
    }

    public record RotatedRefreshToken(
            User user,
            IssuedRefreshToken refreshToken
    ) {
    }
}