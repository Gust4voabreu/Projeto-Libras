-- ─────────────────────────────────────────────────────────────
-- DDL do banco auth_db (Auth Service)
--
-- Gerado a partir da entidade JPA:
--   auth-service/src/main/java/br/com/librassign/auth/entity/User.java
--
-- O auth-service roda com ddl-auto: update, então normalmente o
-- Hibernate cria isso sozinho na primeira subida. Este script existe
-- para quem quer montar o banco manualmente, inspecionar o schema
-- sem rodar a aplicação, ou usar ddl-auto: validate em produção.
-- ─────────────────────────────────────────────────────────────

\connect auth_db

CREATE TABLE IF NOT EXISTS users (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,          -- hash bcrypt, nunca texto puro
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER',  -- USER | ADMIN
    created_at    TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at    TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS users_email_idx ON users (email);
