package br.com.librassign.dictionary.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

/**
 * Cliente HTTP que gera embeddings vetoriais a partir de texto.
 *
 * Usa a API de embeddings da OpenAI (text-embedding-3-small, 1536 dimensões)
 * por padrão. Se preferir usar Gemini, troque a URL e o parser de resposta
 * conforme o formato da API "embedContent" do Google.
 *
 * Este client é usado em dois momentos:
 *  1. Ao cadastrar um novo sinal (POST /dictionary/signs) — gera embedding do texto
 *  2. Ao buscar (GET /dictionary/search) — gera embedding da query do usuário
 */
@Component
@Slf4j
public class EmbeddingClient {

    private final WebClient webClient;
    private final String apiKey;
    private static final String MODEL = "text-embedding-3-small";

    public EmbeddingClient(
            WebClient.Builder webClientBuilder,
            @Value("${embedding.api.base-url:https://api.openai.com/v1}") String baseUrl,
            @Value("${embedding.api.key:}") String apiKey
    ) {
        this.webClient = webClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    /**
     * Gera o vetor de embedding para um texto.
     * Retorna um array de 1536 floats.
     */
    public float[] generateEmbedding(String text) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("EMBEDDING_API_KEY não configurada — retornando vetor zerado (busca vetorial não funcionará)");
            return new float[1536];
        }

        try {
            EmbeddingApiResponse response = webClient.post()
                    .uri("/embeddings")
                    .header("Authorization", "Bearer " + apiKey)
                    .bodyValue(Map.of("model", MODEL, "input", text))
                    .retrieve()
                    .bodyToMono(EmbeddingApiResponse.class)
                    .block();

            if (response == null || response.data() == null || response.data().isEmpty()) {
                throw new IllegalStateException("Resposta vazia da API de embeddings");
            }

            return response.data().get(0).embedding();
        } catch (Exception e) {
            log.error("Erro ao gerar embedding: {}", e.getMessage());
            return new float[1536];
        }
    }

    /**
     * Converte um array de floats para o formato literal esperado pelo
     * pgvector em queries nativas: "[0.1,0.2,0.3,...]"
     */
    public static String toVectorLiteral(float[] embedding) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < embedding.length; i++) {
            sb.append(embedding[i]);
            if (i < embedding.length - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    // ── DTOs internos para desserializar a resposta da API de embeddings ──
    private record EmbeddingApiResponse(List<EmbeddingData> data) {}
    private record EmbeddingData(float[] embedding) {}
}
