package com.foid.backend.auth.token;

import com.foid.backend.shared.error.BadRequestException;
import com.foid.backend.users.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class RefreshTokenService {

    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);
    private static final String INVALID_TOKEN_MESSAGE = "Invalid or expired refresh token";
    private static final int TOKEN_BYTES = 32;

    private final RefreshTokenRepository refreshTokenRepository;
    private final Duration refreshTokenExpiration;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository,
                                @Value("${app.jwt.refresh-token-expiration:7d}") Duration refreshTokenExpiration) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    /**
     * Creates a new refresh token for the user and returns the RAW value.
     * Only its SHA-256 hash is stored, so the raw value cannot be recovered later.
     */
    @Transactional
    public String create(User user) {
        String rawToken = generateRawToken();
        Instant expiresAt = Instant.now().plus(refreshTokenExpiration);
        refreshTokenRepository.save(new RefreshToken(hash(rawToken), user, expiresAt));
        return rawToken;
    }

    /**
     * Validates the presented token, revokes it, and issues a replacement (rotation).
     * If an already-revoked token is presented again, it is treated as possible theft
     * and every active token of that user is revoked.
     * noRollbackFor keeps that revoke-all from being rolled back by the exception.
     */
    @Transactional(noRollbackFor = BadRequestException.class)
    public RotationResult rotate(String rawToken) {
        RefreshToken stored = refreshTokenRepository.findByTokenHash(hash(rawToken))
                .orElseThrow(() -> new BadRequestException(INVALID_TOKEN_MESSAGE));

        if (stored.isRevoked()) {
            int revoked = refreshTokenRepository.revokeAllActiveByUser(stored.getUser());
            log.warn("Revoked refresh token reused for user id {}; revoked {} active tokens",
                    stored.getUser().getId(), revoked);
            throw new BadRequestException(INVALID_TOKEN_MESSAGE);
        }

        if (stored.isExpired()) {
            throw new BadRequestException(INVALID_TOKEN_MESSAGE);
        }

        stored.revoke();
        refreshTokenRepository.save(stored);

        User user = stored.getUser();
        return new RotationResult(user, create(user));
    }

    /**
     * Logout for one session. Unknown tokens are ignored so logout never leaks
     * whether a token existed.
     */
    @Transactional
    public void revoke(String rawToken) {
        refreshTokenRepository.findByTokenHash(hash(rawToken)).ifPresent(token -> {
            token.revoke();
            refreshTokenRepository.save(token);
        });
    }

    /** Logout everywhere, or after a password change. */
    @Transactional
    public void revokeAllForUser(User user) {
        refreshTokenRepository.revokeAllActiveByUser(user);
    }

    /** Daily cleanup at 03:00 server time. Needs @EnableScheduling on the application class. */
    @Scheduled(cron = "${app.jwt.cleanup-cron:0 0 3 * * *}")
    @Transactional
    public void deleteDeadTokens() {
        int deleted = refreshTokenRepository.deleteExpiredOrRevoked(Instant.now());
        if (deleted > 0) {
            log.info("Deleted {} expired or revoked refresh tokens", deleted);
        }
    }

    public Duration getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }

    private String generateRawToken() {
        byte[] bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String rawToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(rawToken.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    public record RotationResult(User user, String refreshToken) {
    }
}