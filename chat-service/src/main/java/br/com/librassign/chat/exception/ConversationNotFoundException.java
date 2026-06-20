package br.com.librassign.chat.exception;

import java.util.UUID;

public class ConversationNotFoundException extends RuntimeException {
    public ConversationNotFoundException(UUID id) {
        super("Conversa não encontrada: " + id);
    }
}
