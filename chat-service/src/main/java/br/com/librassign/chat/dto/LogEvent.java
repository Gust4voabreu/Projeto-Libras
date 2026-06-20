package br.com.librassign.chat.dto;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public record LogEvent(
        String type,        // CHAT_MESSAGE | AI_ERROR | DICT_SEARCH
        String service,
        UUID userId,
        Instant timestamp,
        Map<String, Object> metadata
) {
    public static LogEvent of(String type, String service, UUID userId, Map<String, Object> metadata) {
        return new LogEvent(type, service, userId, Instant.now(), metadata);
    }
}
