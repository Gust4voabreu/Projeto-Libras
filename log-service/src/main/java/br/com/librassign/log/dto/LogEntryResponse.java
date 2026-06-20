package br.com.librassign.log.dto;

import br.com.librassign.log.entity.LogEntry;

import java.time.Instant;
import java.util.UUID;

public record LogEntryResponse(
        UUID id,
        String type,
        String service,
        UUID userId,
        String metadata,
        Instant eventTimestamp
) {
    public static LogEntryResponse from(LogEntry entry) {
        return new LogEntryResponse(
                entry.getId(), entry.getType(), entry.getService(),
                entry.getUserId(), entry.getMetadata(), entry.getEventTimestamp()
        );
    }
}
