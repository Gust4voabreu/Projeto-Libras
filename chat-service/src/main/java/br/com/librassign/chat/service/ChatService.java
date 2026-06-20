package br.com.librassign.chat.service;

import br.com.librassign.chat.client.AiClient;
import br.com.librassign.chat.client.DictionaryClient;
import br.com.librassign.chat.client.VLibrasClient;
import br.com.librassign.chat.config.LibrasPrompts;
import br.com.librassign.chat.dto.*;
import br.com.librassign.chat.entity.Conversation;
import br.com.librassign.chat.entity.Message;
import br.com.librassign.chat.exception.ConversationNotFoundException;
import br.com.librassign.chat.messaging.LogEventPublisher;
import br.com.librassign.chat.repository.ConversationRepository;
import br.com.librassign.chat.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Serviço central que orquestra todo o fluxo de uma mensagem de chat:
 *
 *  1. Carrega a conversa e o histórico de mensagens
 *  2. (RAG) Consulta o Dictionary Service por sinais relacionados ao texto
 *  3. Monta as mensagens no formato esperado pelo provedor de IA
 *  4. Chama a IA (Gemini/OpenAI/Groq via AiClient)
 *  5. Extrai o JSON estruturado da resposta
 *  6. Se houver gloss de saída, chama o VLibras para gerar o avatar
 *  7. Persiste a mensagem do usuário e a resposta da IA
 *  8. Publica evento assíncrono de log no RabbitMQ
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final AiClient aiClient;
    private final DictionaryClient dictionaryClient;
    private final VLibrasClient vlibrasClient;
    private final LogEventPublisher logEventPublisher;

    // ── Conversas ────────────────────────────────────────────────

    @Transactional
    public ConversationDetail createConversation(UUID userId, String title) {
        Conversation conversation = Conversation.builder()
                .userId(userId)
                .title(title != null && !title.isBlank() ? title : "Nova conversa")
                .build();
        conversation = conversationRepository.save(conversation);
        return ConversationDetail.from(conversation);
    }

    public List<ConversationSummary> listConversations(UUID userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(ConversationSummary::from)
                .toList();
    }

    public ConversationDetail getConversation(UUID userId, UUID conversationId) {
        Conversation conversation = conversationRepository.findByIdAndUserId(conversationId, userId)
                .orElseThrow(() -> new ConversationNotFoundException(conversationId));
        return ConversationDetail.from(conversation);
    }

    @Transactional
    public void deleteConversation(UUID userId, UUID conversationId) {
        conversationRepository.deleteByIdAndUserId(conversationId, userId);
    }

    // ── Mensagens ────────────────────────────────────────────────

    @Transactional
    public MessageResponse sendMessage(UUID userId, SendMessageRequest request) {
        Conversation conversation = conversationRepository.findByIdAndUserId(request.conversationId(), userId)
                .orElseThrow(() -> new ConversationNotFoundException(request.conversationId()));

        // 1. Salva a mensagem do usuário
        Message userMessage = Message.builder()
                .conversation(conversation)
                .role(Message.Role.USER)
                .content(request.content() != null ? request.content() : "")
                .inputMode(Message.InputMode.valueOf(request.inputMode().toUpperCase()))
                .build();
        messageRepository.save(userMessage);

        // 2. RAG — busca contexto no dicionário (best-effort, não quebra o fluxo se falhar)
        String dictionaryContext = fetchDictionaryContext(request.content());

        // 3. Monta mensagens para a IA
        List<Map<String, Object>> aiMessages = buildAiMessages(conversation, request, dictionaryContext);

        // 4. Chama a IA
        AiClient.AiCallResult result = aiClient.chat(aiMessages);

        if (!result.success()) {
            logEventPublisher.publishAiError(userId, aiClient.getProvider(), result.errorMessage());
            return new MessageResponse(
                    "Desculpe, ocorreu um erro ao processar sua mensagem. Tente novamente.",
                    null, null, null, aiClient.getProvider()
            );
        }

        // 5. Extrai JSON estruturado
        Map<String, String> parsed = aiClient.extractJson(result.rawContent());

        String responseText = parsed != null
                ? parsed.getOrDefault("resposta_conversa", parsed.getOrDefault("portugues", "Resposta processada."))
                : (result.rawContent() != null ? result.rawContent() : "Não foi possível processar a resposta.");

        String translationPt = parsed != null ? parsed.get("portugues") : null;
        String gloss = parsed != null
                ? (parsed.containsKey("gloss") ? parsed.get("gloss") : parsed.get("gloss_corrigido"))
                : null;

        // 6. Gera vídeo VLibras se houver gloss de saída
        String vlibrasUrl = (gloss != null && !gloss.isBlank()) ? vlibrasClient.generateVideoUrl(gloss) : null;

        // 7. Salva a resposta da IA
        Message assistantMessage = Message.builder()
                .conversation(conversation)
                .role(Message.Role.ASSISTANT)
                .content(responseText)
                .translationPt(translationPt)
                .translationGloss(gloss)
                .vlibrasUrl(vlibrasUrl)
                .provider(aiClient.getProvider())
                .build();
        messageRepository.save(assistantMessage);

        // 8. Publica evento assíncrono de log (não bloqueia a resposta)
        logEventPublisher.publishChatMessage(
                userId, aiClient.getProvider(), result.tokensUsed(), result.latencyMs(), request.inputMode()
        );

        return new MessageResponse(responseText, translationPt, gloss, vlibrasUrl, aiClient.getProvider());
    }

    // ── Métodos auxiliares ───────────────────────────────────────

    private String fetchDictionaryContext(String userText) {
        if (userText == null || userText.isBlank()) return "";
        try {
            List<DictionaryClient.SignDto> signs = dictionaryClient.search(userText, 3, null);
            List<String> descriptions = signs.stream()
                    .map(s -> s.gloss() + " = " + s.portuguese() +
                            (s.description() != null ? " (" + s.description() + ")" : ""))
                    .toList();
            return LibrasPrompts.buildDictionaryContext(descriptions);
        } catch (Exception e) {
            log.warn("[ChatService] Dictionary Service indisponível, seguindo sem contexto RAG: {}", e.getMessage());
            return "";
        }
    }

    private List<Map<String, Object>> buildAiMessages(
            Conversation conversation, SendMessageRequest request, String dictionaryContext
    ) {
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", LibrasPrompts.SYSTEM_PROMPT));

        // Histórico (limitado às últimas 10 mensagens para controlar custo/latência)
        List<Message> history = conversation.getMessages();
        int start = Math.max(0, history.size() - 10);
        for (Message m : history.subList(start, history.size())) {
            messages.add(Map.of(
                    "role", m.getRole() == Message.Role.USER ? "user" : "assistant",
                    "content", m.getContent()
            ));
        }

        // Mensagem atual — com contexto RAG prefixado, se houver
        boolean hasImage = request.mediaBase64() != null && request.mediaType() != null
                && request.mediaType().startsWith("image/") && aiClient.supportsVision();

        String userText = (dictionaryContext.isEmpty() ? "" : dictionaryContext + "\n") + request.content();

        if (hasImage) {
            messages.add(Map.of(
                    "role", "user",
                    "content", List.of(
                            Map.of("type", "image_url", "image_url", Map.of(
                                    "url", "data:" + request.mediaType() + ";base64," + request.mediaBase64()
                            )),
                            Map.of("type", "text", "text",
                                    userText.isBlank() ? "Que sinal de Libras está sendo feito nessa imagem?" : userText)
                    )
            ));
        } else {
            messages.add(Map.of("role", "user", "content", userText));
        }

        return messages;
    }
}
