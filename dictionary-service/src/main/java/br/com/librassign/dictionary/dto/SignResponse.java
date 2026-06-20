package br.com.librassign.dictionary.dto;

import br.com.librassign.dictionary.entity.Sign;

import java.util.UUID;

/**
 * Resposta de GET /dictionary/search e GET /dictionary/signs/{gloss}
 */
public record SignResponse(
        UUID id,
        String gloss,
        String portuguese,
        String description,
        String region,
        String videoUrl
) {
    public static SignResponse from(Sign sign) {
        return new SignResponse(
                sign.getId(),
                sign.getGloss(),
                sign.getPortuguese(),
                sign.getDescription(),
                sign.getRegion(),
                sign.getVideoUrl()
        );
    }
}
