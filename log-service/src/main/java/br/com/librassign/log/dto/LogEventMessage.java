package br.com.librassign.log.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Estrutura da mensagem recebida da fila "log.events".
 * Deve espelhar exatamente o record LogEvent publicado pelos
 * serviços produtores (Auth, Chat, Dictionary).
 */
public record LogEventMessage(
        String type,
        String service,
        UUID userId,
        Instant timestamp,
        Map<String, Object> metadata
) {}
