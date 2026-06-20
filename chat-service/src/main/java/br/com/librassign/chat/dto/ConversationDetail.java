package br.com.librassign.chat.dto;

import br.com.librassign.chat.entity.Conversation;
import br.com.librassign.chat.entity.Message;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Resposta detalhada — usada em GET /chat/conversations/{id} e POST /chat/conversations
 */
public record ConversationDetail(
        UUID id,
        String title,
        List<MessageDetail> messages,
        Instant createdAt
) {
    public static ConversationDetail from(Conversation c) {
        List<MessageDetail> msgs = c.getMessages().stream()
                .map(MessageDetail::from)
                .toList();
        return new ConversationDetail(c.getId(), c.getTitle(), msgs, c.getCreatedAt());
    }

    public record MessageDetail(
            UUID id,
            String role,
            String content,
            String inputMode,
            String translationPt,
            String translationGloss,
            String vlibrasUrl,
            Instant createdAt
    ) {
        public static MessageDetail from(Message m) {
            return new MessageDetail(
                    m.getId(),
                    m.getRole().name(),
                    m.getContent(),
                    m.getInputMode() != null ? m.getInputMode().name() : null,
                    m.getTranslationPt(),
                    m.getTranslationGloss(),
                    m.getVlibrasUrl(),
                    m.getCreatedAt()
            );
        }
    }
}
