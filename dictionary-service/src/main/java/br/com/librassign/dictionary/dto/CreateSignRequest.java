package br.com.librassign.dictionary.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Corpo esperado em POST /dictionary/signs (rota administrativa)
 */
public record CreateSignRequest(

        @NotBlank(message = "Gloss é obrigatório")
        String gloss,

        @NotBlank(message = "Tradução em português é obrigatória")
        String portuguese,

        String description,

        String region,

        String videoUrl
) {}
