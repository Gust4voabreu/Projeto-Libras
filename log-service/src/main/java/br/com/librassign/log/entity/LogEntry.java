package br.com.librassign.log.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Representa um evento de log consumido da fila RabbitMQ.
 * Tabela: log_entries (banco log_db)
 */
@Entity
@Table(name = "log_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LogEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Tipo do evento: LOGIN, REGISTER, LOGOUT, CHAT_MESSAGE, AI_ERROR, DICT_SEARCH */
    @Column(nullable = false, length = 40)
    private String type;

    /** Serviço que originou o evento: auth-service, chat-service, dictionary-service */
    @Column(nullable = false, length = 40)
    private String service;

    @Column(name = "user_id")
    private UUID userId;

    /** Payload adicional serializado como JSON (ex: {"provider":"gemini","tokensUsed":342}) */
    @Column(columnDefinition = "TEXT")
    private String metadata;

    @Column(name = "event_timestamp", nullable = false)
    private Instant eventTimestamp;

    @Column(name = "received_at", nullable = false, updatable = false)
    private Instant receivedAt;

    @PrePersist
    void onCreate() {
        this.receivedAt = Instant.now();
    }
}
