package br.com.librassign.chat.dto;

import br.com.librassign.chat.entity.Conversation;

import java.time.Instant;
import java.util.UUID;

/**
 * Resposta resumida — usada em GET /chat/conversations (lista)
 */
public record ConversationSummary(
        UUID id,
        String title,
        String lastMessage,
        Instant updatedAt
) {
    public static ConversationSummary from(Conversation c) {
        String last = c.getMessages().isEmpty()
                ? ""
                : c.getMessages().get(c.getMessages().size() - 1).getContent();
        return new ConversationSummary(c.getId(), c.getTitle(), last, c.getUpdatedAt());
    }
}
