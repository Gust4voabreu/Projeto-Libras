-- ─────────────────────────────────────────────────────────────
-- Script executado automaticamente pelo container Postgres na
-- primeira inicialização (via docker-entrypoint-initdb.d).
--
-- Cria os 4 bancos de dados — um por microsserviço — seguindo o
-- padrão "Database per Service" de arquitetura de microsserviços:
-- cada serviço é dono exclusivo do seu banco, sem acesso direto
-- de outros serviços (comunicação só via API/eventos).
--
-- Os scripts seguintes (01 a 04), neste mesmo diretório, rodam
-- em ordem alfabética logo depois deste e criam o schema (tabelas)
-- de cada banco. Esse arquivo SÓ cria os bancos vazios.
-- ─────────────────────────────────────────────────────────────

CREATE DATABASE auth_db;
CREATE DATABASE chat_db;
CREATE DATABASE dict_db;
CREATE DATABASE log_db;
