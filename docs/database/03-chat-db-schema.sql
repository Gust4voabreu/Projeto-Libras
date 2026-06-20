-- ─────────────────────────────────────────────────────────────
-- DDL do banco chat_db (Chat Service)
--
-- Gerado a partir das entidades JPA:
--   chat-service/src/main/java/br/com/librassign/chat/entity/Conversation.java
--   chat-service/src/main/java/br/com/librassign/chat/entity/Message.java
--
-- IMPORTANTE: conversations.user_id referencia users.id do auth_db,
-- mas SEM foreign key física — são bancos Postgres fisicamente
-- separados (padrão "Database per Service"). A integridade é
-- garantida pela aplicação (Chat Service só aceita um userId que
-- veio validado pelo Gateway via JWT).
-- ─────────────────────────────────────────────────────────────

\connect chat_db

CREATE TABLE IF NOT EXISTS conversations (
    id         UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id    UUID NOT NULL,                      -- referência lógica a auth_db.users.id (sem FK física)
    title      VARCHAR(200) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS conversations_user_id_idx ON conversations (user_id);
CREATE INDEX IF NOT EXISTS conversations_updated_at_idx ON conversations (updated_at DESC);

CREATE TABLE IF NOT EXISTS messages (
    id                 UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    conversation_id    UUID NOT NULL REFERENCES conversations(id) ON DELETE CASCADE,
    role               VARCHAR(20) NOT NULL,        -- USER | ASSISTANT
    content            TEXT NOT NULL,
    input_mode         VARCHAR(20),                 -- TEXT | IMAGE | VIDEO | AUDIO (null em mensagens da IA)
    translation_pt     TEXT,                        -- preenchido quando role=ASSISTANT e entrada era gloss
    translation_gloss  TEXT,                        -- preenchido quando role=ASSISTANT e entrada era português
    vlibras_url        VARCHAR(500),                -- URL do vídeo do avatar, se gerado
    provider           VARCHAR(20),                 -- gemini | openai | groq (apenas em mensagens ASSISTANT)
    created_at         TIMESTAMP NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS messages_conversation_id_idx ON messages (conversation_id);
CREATE INDEX IF NOT EXISTS messages_created_at_idx ON messages (created_at ASC);
