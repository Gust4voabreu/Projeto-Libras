package br.com.librassign.dictionary.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

/**
 * Representa um sinal de Libras no dicionário.
 * Tabela: signs (banco dict_db, requer extensão "vector" do pgvector)
 *
 * O campo "embedding" guarda um vetor de 1536 dimensões (compatível com
 * embeddings da OpenAI text-embedding-3-small) usado para busca por
 * similaridade semântica.
 *
 * DDL de referência (ver docs/database/dict_db.sql):
 *   CREATE EXTENSION IF NOT EXISTS vector;
 *   CREATE TABLE signs (
 *     id UUID PRIMARY KEY,
 *     gloss VARCHAR(120) NOT NULL,
 *     portuguese VARCHAR(255) NOT NULL,
 *     description TEXT,
 *     region VARCHAR(40),
 *     video_url VARCHAR(500),
 *     embedding VECTOR(1536),
 *     created_at TIMESTAMP NOT NULL
 *   );
 *   CREATE INDEX ON signs USING ivfflat (embedding vector_cosine_ops);
 */
@Entity
@Table(name = "signs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Sign {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /** Representação em gloss, ex: "IGREJA", "BOM-DIA" */
    @Column(nullable = false, length = 120)
    private String gloss;

    /** Significado em português natural */
    @Column(nullable = false, length = 255)
    private String portuguese;

    /** Descrição de como executar o sinal (movimento das mãos, expressão) */
    @Column(columnDefinition = "TEXT")
    private String description;

    /** Variação regional, ex: "PB", "SP", "RJ" — null = uso nacional */
    @Column(length = 40)
    private String region;

    /** URL de vídeo de referência do sinal (opcional) */
    @Column(name = "video_url", length = 500)
    private String videoUrl;

    /**
     * Vetor de embedding gerado a partir do texto "gloss + portuguese + description".
     * Tipo customizado mapeado via pgvector-java para a coluna VECTOR(1536) do Postgres.
     */
    @Column(columnDefinition = "vector(1536)")
    private float[] embedding;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }
}
