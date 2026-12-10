package com.foid.backend.auth.token;

import com.foid.backend.users.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    /**
     * Looks up a token by the SHA-256 hash of the raw value sent by the client.
     * The user is fetched together with the token to avoid a lazy-loading error
     * when the service reads the owner after the query.
     */
    @Query("select rt from RefreshToken rt join fetch rt.user where rt.tokenHash = :tokenHash")
    Optional<RefreshToken> findByTokenHash(@Param("tokenHash") String tokenHash);

    /**
     * Revokes every active token of a user (logout from all devices,
     * password change, or reuse of an already-revoked token).
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update RefreshToken rt set rt.revoked = true where rt.user = :user and rt.revoked = false")
    int revokeAllActiveByUser(@Param("user") User user);

    /**
     * Removes tokens that can no longer be used. Meant to be called by a scheduled cleanup.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("delete from RefreshToken rt where rt.expiresAt < :now or rt.revoked = true")
    int deleteExpiredOrRevoked(@Param("now") Instant now);

    long countByUserAndRevokedFalseAndExpiresAtAfter(User user, Instant now);
}
// {

// }
