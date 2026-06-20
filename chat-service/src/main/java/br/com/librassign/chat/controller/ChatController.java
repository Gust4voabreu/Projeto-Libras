package br.com.librassign.chat.controller;

import br.com.librassign.chat.dto.*;
import br.com.librassign.chat.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints de conversas e mensagens de chat.
 * Base path: /chat
 *
 * O header X-User-Id é injetado pelo API Gateway após validar o JWT
 * (ver api-gateway/.../JwtAuthenticationFilter.java). Este serviço
 * NUNCA valida JWT diretamente — confia no Gateway como única porta
 * de entrada (rede interna).
 */
@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@Tag(name = "Chat", description = "Conversas e mensagens com tradução de Libras")
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/conversations")
    @Operation(summary = "Cria uma nova conversa")
    public ResponseEntity<ConversationDetail> createConversation(
            @RequestHeader("X-User-Id") UUID userId,
            @RequestBody(required = false) CreateConversationRequest request
    ) {
        String title = request != null ? request.title() : null;
        ConversationDetail detail = chatService.createConversation(userId, title);
        return ResponseEntity.status(HttpStatus.CREATED).body(detail);
    }

    @GetMapping("/conversations")
    @Operation(summary = "Lista as conversas do usuário autenticado")
    public ResponseEntity<List<ConversationSummary>> listConversations(
            @RequestHeader("X-User-Id") UUID userId
    ) {
        return ResponseEntity.ok(chatService.listConversations(userId));
    }

    @GetMapping("/conversations/{id}")
    @Operation(summary = "Retorna uma conversa com todas as mensagens")
    public ResponseEntity<ConversationDetail> getConversation(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable("id") UUID conversationId
    ) {
        return ResponseEntity.ok(chatService.getConversation(userId, conversationId));
    }

    @DeleteMapping("/conversations/{id}")
    @Operation(summary = "Remove uma conversa e todas as suas mensagens")
    public ResponseEntity<Void> deleteConversation(
            @RequestHeader("X-User-Id") UUID userId,
            @PathVariable("id") UUID conversationId
    ) {
        chatService.deleteConversation(userId, conversationId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/messages")
    @Operation(summary = "Envia uma mensagem e recebe a tradução processada pela IA")
    public ResponseEntity<MessageResponse> sendMessage(
            @RequestHeader("X-User-Id") UUID userId,
            @Valid @RequestBody SendMessageRequest request
    ) {
        return ResponseEntity.ok(chatService.sendMessage(userId, request));
    }
}
