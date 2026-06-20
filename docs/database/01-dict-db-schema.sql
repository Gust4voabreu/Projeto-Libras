-- ─────────────────────────────────────────────────────────────
-- DDL do banco dict_db (Dictionary Service)
-- Execute manualmente OU deixe o Hibernate criar via ddl-auto=update
-- — EXCETO a coluna "embedding", que precisa ser criada via SQL puro
-- porque o tipo "vector" não é mapeável automaticamente pelo Hibernate
-- sem o driver pgvector configurado corretamente.
--
-- Por isso, no dictionary-service/application.yml usamos
-- ddl-auto: validate — a tabela é responsabilidade deste script.
-- ─────────────────────────────────────────────────────────────

\connect dict_db

CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE IF NOT EXISTS signs (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    gloss       VARCHAR(120)  NOT NULL,
    portuguese  VARCHAR(255)  NOT NULL,
    description TEXT,
    region      VARCHAR(40),
    video_url   VARCHAR(500),
    embedding   VECTOR(1536),              -- compatível com text-embedding-3-small (OpenAI)
    created_at  TIMESTAMP NOT NULL DEFAULT now()
);

-- Índice IVFFlat para busca aproximada por similaridade de cosseno.
-- "lists = 100" é um valor inicial razoável para até ~100k registros;
-- ajuste conforme o dicionário crescer (regra geral: sqrt(n_rows)).
CREATE INDEX IF NOT EXISTS signs_embedding_idx
    ON signs USING ivfflat (embedding vector_cosine_ops)
    WITH (lists = 100);

CREATE INDEX IF NOT EXISTS signs_gloss_idx ON signs (gloss);
CREATE INDEX IF NOT EXISTS signs_region_idx ON signs (region);

-- ── Dados de exemplo (seed) ─────────────────────────────────────
-- Embedding zerado [0,0,...] apenas para permitir teste estrutural;
-- embeddings reais devem ser gerados via POST /dictionary/signs,
-- que chama a API de embeddings automaticamente.
INSERT INTO signs (gloss, portuguese, description, region, embedding)
VALUES
    ('BOM-DIA', 'Bom dia', 'Mão em formato de "B", toca o queixo e move para frente', NULL, array_fill(0, ARRAY[1536])::vector),
    ('OBRIGADO', 'Obrigado', 'Mão aberta toca o queixo e move para frente, como um beijo', NULL, array_fill(0, ARRAY[1536])::vector),
    ('IGREJA', 'Igreja', 'Mãos em formato de telhado, uma sobre a outra', NULL, array_fill(0, ARRAY[1536])::vector)
ON CONFLICT DO NOTHING;
