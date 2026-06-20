package br.com.librassign.auth.service;

import br.com.librassign.auth.config.RabbitMQConfig;
import br.com.librassign.auth.dto.LogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.UUID;

/**
 * Publica eventos assíncronos de log no RabbitMQ.
 * Falhas de publicação NUNCA devem quebrar o fluxo principal —
 * login/registro deve funcionar mesmo se o RabbitMQ estiver fora do ar.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class LogEventPublisher {

    private final RabbitTemplate rabbitTemplate;
    private static final String SERVICE_NAME = "auth-service";

    public void publishLogin(UUID userId, String ip) {
        publish(LogEvent.of("LOGIN", SERVICE_NAME, userId, Map.of("ip", ip != null ? ip : "unknown")));
    }

    public void publishRegister(UUID userId) {
        publish(LogEvent.of("REGISTER", SERVICE_NAME, userId, Map.of()));
    }

    public void publishLogout(UUID userId) {
        publish(LogEvent.of("LOGOUT", SERVICE_NAME, userId, Map.of()));
    }

    private void publish(LogEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                    RabbitMQConfig.LOGS_EXCHANGE,
                    RabbitMQConfig.LOG_EVENTS_ROUTING_KEY,
                    event
            );
        } catch (Exception e) {
            // Log local apenas — não propaga exceção para não quebrar o fluxo principal
            log.warn("Falha ao publicar evento de log no RabbitMQ: {}", e.getMessage());
        }
    }
}
