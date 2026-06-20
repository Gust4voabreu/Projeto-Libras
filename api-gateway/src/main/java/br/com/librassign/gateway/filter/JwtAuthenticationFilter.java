package br.com.librassign.gateway.filter;

import br.com.librassign.gateway.config.JwtValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Filtro global executado em TODA requisição que passa pelo Gateway.
 *
 * Responsabilidades:
 *  1. Permite passagem livre para rotas públicas (login, register, swagger, etc.)
 *  2. Para rotas protegidas, exige header "Authorization: Bearer <token>"
 *  3. Valida o JWT usando a mesma chave secreta do Auth Service
 *  4. Se válido, injeta os headers X-User-Id e X-User-Role na requisição
 *     antes de encaminhar ao microsserviço de destino
 *  5. Se inválido/ausente, retorna 401 imediatamente sem rotear
 *
 * Isso centraliza a autenticação em um único ponto — Chat Service e
 * Dictionary Service confiam cegamente no X-User-Id porque só o
 * Gateway pode definir esse header (rede interna, não exposta).
 */
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    private final JwtValidator jwtValidator;

    /** Rotas que NÃO exigem JWT — login, registro, docs, health checks */
    private static final List<String> PUBLIC_PATHS = List.of(
            "/auth/register",
            "/auth/login",
            "/auth/refresh",
            "/actuator/health",
            "/swagger-ui",
            "/v3/api-docs",
            "/eureka"
    );

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String path = exchange.getRequest().getURI().getPath();

        if (isPublicPath(path)) {
            return chain.filter(exchange);
        }

        String authHeader = exchange.getRequest().getHeaders().getFirst("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange, "Token de autenticação ausente");
        }

        String token = authHeader.substring(7);
        Optional<JwtValidator.ValidatedToken> validated = jwtValidator.validate(token);

        if (validated.isEmpty()) {
            return unauthorized(exchange, "Token inválido ou expirado");
        }

        JwtValidator.ValidatedToken claims = validated.get();

        ServerHttpRequest mutatedRequest = exchange.getRequest().mutate()
                .header("X-User-Id", claims.userId())
                .header("X-User-Email", claims.email())
                .header("X-User-Role", claims.role())
                .build();

        return chain.filter(exchange.mutate().request(mutatedRequest).build());
    }

    private boolean isPublicPath(String path) {
        return PUBLIC_PATHS.stream().anyMatch(path::startsWith);
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        response.getHeaders().add("Content-Type", "application/json");

        String body = String.format(
                "{\"status\":401,\"error\":\"Unauthorized\",\"message\":\"%s\"}", message
        );
        DataBuffer buffer = response.bufferFactory().wrap(body.getBytes(StandardCharsets.UTF_8));
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -1; // executa antes dos filtros de roteamento padrão
    }
}
