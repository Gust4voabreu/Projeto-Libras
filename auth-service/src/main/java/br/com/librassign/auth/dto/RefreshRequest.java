package br.com.librassign.auth.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpo esperado em POST /auth/refresh
 */
public record RefreshRequest(

        @NotBlank(message = "Refresh token é obrigatório")
        String refreshToken
) {}
