package br.com.librassign.auth.dto;

/**
 * Resposta de POST /auth/refresh
 */
public record TokenResponse(
        String accessToken,
        String tokenType
) {
    public static TokenResponse of(String accessToken) {
        return new TokenResponse(accessToken, "Bearer");
    }
}
