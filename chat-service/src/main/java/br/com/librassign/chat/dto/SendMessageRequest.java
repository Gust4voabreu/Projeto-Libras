package br.com.librassign.chat.dto;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

/**
 * Corpo esperado em POST /chat/messages
 */
public record SendMessageRequest(

        @NotNull(message = "conversationId é obrigatório")
        UUID conversationId,

        String content,

        @NotNull(message = "inputMode é obrigatório")
        String inputMode,   // TEXT | IMAGE | VIDEO | AUDIO

        String mediaBase64,  // opcional — presente quando inputMode != TEXT

        String mediaType     // opcional — ex: "image/jpeg"
) {}
