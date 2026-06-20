package br.com.librassign.auth.dto;

import br.com.librassign.auth.entity.User;

import java.time.Instant;
import java.util.UUID;

/**
 * Resposta de GET /auth/me — nunca expõe passwordHash
 */
public record UserResponse(
        UUID id,
        String name,
        String email,
        String role,
        Instant createdAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt()
        );
    }
}
