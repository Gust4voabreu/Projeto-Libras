package br.com.librassign.dictionary.repository;

import br.com.librassign.dictionary.entity.Sign;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SignRepository extends JpaRepository<Sign, UUID> {

    Optional<Sign> findByGlossIgnoreCase(String gloss);

    List<Sign> findByRegion(String region);

    /**
     * Busca por similaridade vetorial usando o operador de distância de
     * cosseno do pgvector (<=>). Quanto MENOR a distância, mais similar.
     *
     * O parâmetro :embedding precisa ser passado como string no formato
     * "[0.1,0.2,0.3,...]" — é assim que o pgvector espera o literal.
     *
     * CAST(:embedding AS vector) converte a string para o tipo vector do Postgres.
     */
    @Query(value = """
            SELECT * FROM signs
            ORDER BY embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<Sign> findNearestBySimilarity(@Param("embedding") String embedding, @Param("limit") int limit);

    /**
     * Mesma busca, mas filtrando por região (regionalismo de Libras).
     */
    @Query(value = """
            SELECT * FROM signs
            WHERE region = :region OR region IS NULL
            ORDER BY embedding <=> CAST(:embedding AS vector)
            LIMIT :limit
            """, nativeQuery = true)
    List<Sign> findNearestBySimilarityAndRegion(
            @Param("embedding") String embedding,
            @Param("region") String region,
            @Param("limit") int limit
    );
}
