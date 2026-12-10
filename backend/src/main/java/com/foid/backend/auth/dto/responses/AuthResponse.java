package com.foid.backend.auth.dto.responses;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserInfo user
) {

public record UserInfo(
        Long id,
        String name,
        String email,
        String role
) {
}
public static AuthResponse of(String accessToken,
                                String refreshToken,
                                long expiresInSeconds,
                                UserInfo user) {
        return new AuthResponse(accessToken, refreshToken, "Bearer", expiresInSeconds, user);
}
}