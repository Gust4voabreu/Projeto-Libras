package br.com.librassign.auth.dto;

import java.time.Instant;
import java.util.UUID;

/**
 * Resposta de POST /auth/register e POST /auth/login
 */
public record AuthResponse(
        UserResponse user,
        String accessToken,
        String refreshToken,
        String tokenType   // sempre "Bearer"
) {
    public static AuthResponse of(UserResponse user, String accessToken, String refreshToken) {
        return new AuthResponse(user, accessToken, refreshToken, "Bearer");
    }
}
