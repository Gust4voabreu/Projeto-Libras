package br.com.librassign.chat.dto;

/**
 * Resposta de POST /chat/messages
 */
public record MessageResponse(
        String message,
        String translationPT,
        String translationGloss,
        String vilibrasUrl,
        String provider
) {}
