-- ─────────────────────────────────────────────────────────────
-- DDL do banco log_db (Log Service)
--
-- Gerado a partir da entidade JPA:
--   log-service/src/main/java/br/com/librassign/log/entity/LogEntry.java
--
-- Esta tabela é alimentada exclusivamente pelo consumer RabbitMQ
-- (LogEventListener) — não há endpoint de escrita direta via REST.
-- O campo "metadata" guarda o payload variável de cada tipo de
-- evento serializado como JSON (texto), não como JSONB nativo,
-- para manter compatibilidade simples com o Hibernate sem exigir
-- um conversor de tipo customizado.
-- ─────────────────────────────────────────────────────────────

\connect log_db

CREATE TABLE IF NOT EXISTS log_entries (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    type            VARCHAR(40) NOT NULL,   -- LOGIN | REGISTER | LOGOUT | CHAT_MESSAGE | AI_ERROR | DICT_SEARCH
    service         VARCHAR(40) NOT NULL,   -- auth-service | chat-service | dictionary-service
    user_id         UUID,                   -- referência lógica a auth_db.users.id (sem FK física); pode ser NULL
    metadata        TEXT,                   -- payload JSON serializado como string, ex: {"provider":"gemini","tokensUsed":342}
    event_timestamp TIMESTAMP NOT NULL,      -- momento em que o evento ocorreu no serviço de origem
    received_at     TIMESTAMP NOT NULL DEFAULT now()  -- momento em que o Log Service consumiu da fila
);

CREATE INDEX IF NOT EXISTS log_entries_type_idx ON log_entries (type);
CREATE INDEX IF NOT EXISTS log_entries_user_id_idx ON log_entries (user_id);
CREATE INDEX IF NOT EXISTS log_entries_event_timestamp_idx ON log_entries (event_timestamp DESC);
