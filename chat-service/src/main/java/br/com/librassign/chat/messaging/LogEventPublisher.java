package br.com.librassign.chat.messaging;

import br.com.librassign.chat.config.RabbitMQConfig;
import br.com.librassign.chat.dto.LogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class LogEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private static final String SERVICE_NAME = "chat-service";

    public void publishChatMessage(UUID userId, String provider, int tokensUsed, long latencyMs, String inputMode) {
        publish(LogEvent.of("CHAT_MESSAGE", SERVICE_NAME, userId, Map.of(
                "provider", provider,
                "tokensUsed", tokensUsed,
                "latencyMs", latencyMs,
                "inputMode", inputMode
        )));
    }

    public void publishAiError(UUID userId, String provider, String errorMessage) {
        publish(LogEvent.of("AI_ERROR", SERVICE_NAME, userId, Map.of(
                "provider", provider,
                "message", errorMessage
        )));
    }

    private void publish(LogEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.LOGS_EXCHANGE,
                    RabbitMQConfig.LOG_EVENTS_ROUTING_KEY,
                    event
            );
        } catch (Exception e) {
            log.warn("Falha ao publicar evento de log no RabbitMQ: {}", e.getMessage());
        }
    }
}
