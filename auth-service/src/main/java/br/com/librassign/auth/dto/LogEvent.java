package br.com.librassign.auth.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Payload publicado na fila "log.events" do RabbitMQ.
 * Mesma estrutura é usada por Auth, Chat e Dictionary Service.
 *
 * Exemplo de mensagem publicada pelo Auth Service no login:
 * {
 *   "type": "LOGIN",
 *   "service": "auth-service",
 *   "userId": "a1b2c3d4-...",
 *   "timestamp": "2026-06-18T14:30:00Z",
 *   "metadata": { "ip": "192.168.1.1" }
 * }
 */
public record LogEvent(
        String type,        // LOGIN | REGISTER | LOGOUT | CHAT_MESSAGE | AI_ERROR | DICT_SEARCH
        String service,      // nome do serviço que publicou (auth-service, chat-service, ...)
        UUID userId,         // pode ser null em eventos sem usuário autenticado
        Instant timestamp,
        Map<String, Object> metadata
) {
    public static LogEvent of(String type, String service, UUID userId, Map<String, Object> metadata) {
        return new LogEvent(type, service, userId, Instant.now(), metadata);
    }
}
