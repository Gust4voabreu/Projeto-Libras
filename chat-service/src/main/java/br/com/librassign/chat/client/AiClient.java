package br.com.librassign.chat.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.Duration;
import java.util.*;

/**
 * Cliente de IA que suporta múltiplos provedores compatíveis com o
 * padrão de API da OpenAI (chat completions): Gemini, OpenAI e Groq.
 *
 * O provedor ativo é escolhido via propriedade "ai.provider" no
 * application.yml / variável de ambiente AI_PROVIDER.
 *
 * Equivalente Java do lib/openai.ts do protótipo Next.js original —
 * mesma lógica de resolução de provedor e extração robusta de JSON.
 */
@Component
@Slf4j
public class AiClient {

    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private final String provider;
    private final String model;
    private final boolean supportsVision;
    private final boolean supportsJsonMode;

    public AiClient(
            WebClient.Builder builder,
            @Value("${ai.provider:gemini}") String provider,
            @Value("${ai.gemini.api-key:}") String geminiKey,
            @Value("${ai.gemini.base-url}") String geminiBaseUrl,
            @Value("${ai.gemini.model}") String geminiModel,
            @Value("${ai.openai.api-key:}") String openaiKey,
            @Value("${ai.openai.base-url}") String openaiBaseUrl,
            @Value("${ai.openai.model}") String openaiModel,
            @Value("${ai.groq.api-key:}") String groqKey,
            @Value("${ai.groq.base-url}") String groqBaseUrl,
            @Value("${ai.groq.model}") String groqModel
    ) {
        this.provider = resolveProvider(provider, geminiKey, openaiKey, groqKey);

        String apiKey;
        String baseUrl;

        switch (this.provider) {
            case "openai" -> {
                apiKey = openaiKey;
                baseUrl = openaiBaseUrl;
                this.model = openaiModel;
                this.supportsVision = true;
            }
            case "groq" -> {
                apiKey = groqKey;
                baseUrl = groqBaseUrl;
                this.model = groqModel;
                this.supportsVision = false;
            }
            default -> { // gemini
                apiKey = geminiKey;
                baseUrl = geminiBaseUrl;
                this.model = geminiModel;
                this.supportsVision = true;
            }
        }
        this.supportsJsonMode = true;

        this.webClient = builder
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();

        log.info("[AiClient] Provedor ativo: {} | modelo: {} | visão: {}", this.provider, this.model, this.supportsVision);
    }

    private String resolveProvider(String configured, String geminiKey, String openaiKey, String groqKey) {
        if (configured != null && Set.of("gemini", "openai", "groq").contains(configured.toLowerCase())) {
            return configured.toLowerCase();
        }
        if (geminiKey != null && !geminiKey.isBlank()) return "gemini";
        if (openaiKey != null && !openaiKey.isBlank()) return "openai";
        if (groqKey != null && !groqKey.isBlank()) return "groq";
        return "gemini";
    }

    public String getProvider() { return provider; }
    public boolean supportsVision() { return supportsVision; }

    /**
     * Envia mensagens ao provedor de IA e retorna o JSON bruto (string)
     * da resposta do modelo (já extraído do envelope da API).
     */
    public AiCallResult chat(List<Map<String, Object>> messages) {
        long start = System.currentTimeMillis();

        Map<String, Object> body = new HashMap<>();
        body.put("model", model);
        body.put("messages", messages);
        body.put("max_tokens", 2048);
        body.put("temperature", 0.3);
        if (supportsJsonMode) {
            body.put("response_format", Map.of("type", "json_object"));
        }

        try {
            JsonNode response = webClient.post()
                    .uri("/chat/completions")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .timeout(Duration.ofSeconds(30))
                    .block();

            long latency = System.currentTimeMillis() - start;

            String rawContent = response
                    .path("choices").get(0)
                    .path("message").path("content").asText("");

            int tokensUsed = response.path("usage").path("total_tokens").asInt(0);

            return new AiCallResult(rawContent, tokensUsed, latency, provider, true, null);
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - start;
            log.error("[AiClient] Erro ao chamar provedor {}: {}", provider, e.getMessage());
            return new AiCallResult(null, 0, latency, provider, false, e.getMessage());
        }
    }

    /**
     * Extrai JSON de uma resposta de texto livre, com 3 estratégias em
     * cascata — mesma lógica do extractJson() do protótipo Next.js.
     */
    public Map<String, String> extractJson(String raw) {
        if (raw == null || raw.isBlank()) return null;

        // Estratégia 1 — parse direto
        try {
            return objectMapper.readValue(raw.trim(), Map.class);
        } catch (Exception ignored) {}

        // Estratégia 2 — remove cerca de markdown ```json ... ```
        var fenceMatch = java.util.regex.Pattern
                .compile("```(?:json)?\\s*([\\s\\S]*?)\\s*```")
                .matcher(raw);
        if (fenceMatch.find()) {
            try {
                return objectMapper.readValue(fenceMatch.group(1).trim(), Map.class);
            } catch (Exception ignored) {}
        }

        // Estratégia 3 — primeiro { até último }
        int first = raw.indexOf('{');
        int last = raw.lastIndexOf('}');
        if (first != -1 && last > first) {
            try {
                return objectMapper.readValue(raw.substring(first, last + 1), Map.class);
            } catch (Exception ignored) {}
        }

        return null;
    }

    public record AiCallResult(
            String rawContent,
            int tokensUsed,
            long latencyMs,
            String provider,
            boolean success,
            String errorMessage
    ) {}
}
