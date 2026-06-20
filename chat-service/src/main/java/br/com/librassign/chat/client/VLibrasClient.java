package br.com.librassign.chat.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.Map;

/**
 * Integração com a API pública do VLibras (governo federal).
 * Recebe um gloss e retorna a URL de um vídeo com o avatar animado.
 *
 * Falha de forma silenciosa: se o VLibras estiver fora do ar, o chat
 * continua funcionando sem o avatar — apenas o campo vilibrasUrl
 * fica null na resposta.
 */
@Component
@Slf4j
public class VLibrasClient {

    private final WebClient webClient;

    public VLibrasClient(WebClient.Builder builder, @Value("${vlibras.api.base-url}") String baseUrl) {
        this.webClient = builder.baseUrl(baseUrl).build();
    }

    public String generateVideoUrl(String gloss) {
        if (gloss == null || gloss.isBlank()) return null;

        try {
            VideoResponse response = webClient.post()
                    .uri("/video")
                    .bodyValue(Map.of("gloss", gloss))
                    .retrieve()
                    .bodyToMono(VideoResponse.class)
                    .timeout(Duration.ofSeconds(15))
                    .block();

            return response != null ? response.url() : null;
        } catch (Exception e) {
            log.warn("[VLibras] Falha ao gerar vídeo para gloss '{}': {}", gloss, e.getMessage());
            return null;
        }
    }

    private record VideoResponse(String url) {}
}
