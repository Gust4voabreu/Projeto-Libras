package br.com.librassign.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

/**
 * Validador de JWT do Gateway.
 *
 * IMPORTANTE: o valor de jwt.secret precisa ser IDÊNTICO ao configurado
 * no Auth Service — é a mesma chave simétrica HMAC usada para assinar
 * e validar os tokens em ambos os serviços.
 *
 * O Gateway só VALIDA tokens (nunca emite) — apenas o Auth Service
 * tem essa responsabilidade.
 */
@Component
@Slf4j
public class JwtValidator {

    private final SecretKey signingKey;

    public JwtValidator(@Value("${jwt.secret}") String secret) {
        this.signingKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * Valida o token e retorna as claims relevantes, ou Optional.empty()
     * se o token for inválido, expirado, ou for um refresh token
     * (refresh tokens não podem ser usados para autenticar requisições).
     */
    public Optional<ValidatedToken> validate(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            if (claims.getExpiration().before(new Date())) {
                return Optional.empty();
            }

            String type = claims.get("type", String.class);
            if (!"access".equals(type)) {
                // Refresh tokens não autenticam requisições normais
                return Optional.empty();
            }

            return Optional.of(new ValidatedToken(
                    claims.getSubject(),                  // userId
                    claims.get("email", String.class),
                    claims.get("role", String.class)
            ));
        } catch (JwtException | IllegalArgumentException e) {
            log.debug("Token JWT inválido: {}", e.getMessage());
            return Optional.empty();
        }
    }

    public record ValidatedToken(String userId, String email, String role) {}
}
