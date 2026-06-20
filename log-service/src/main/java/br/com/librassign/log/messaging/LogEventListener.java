package br.com.librassign.log.messaging;

import br.com.librassign.log.config.RabbitMQConfig;
import br.com.librassign.log.dto.LogEventMessage;
import br.com.librassign.log.entity.LogEntry;
import br.com.librassign.log.repository.LogEntryRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumidor da fila "log.events".
 *
 * @RabbitListener registra automaticamente este método como um consumer
 * vinculado à queue indicada. O Spring AMQP faz o ACK automático da
 * mensagem após o método retornar sem exceção — se lançar exceção,
 * a mensagem volta para a fila (requeue) para nova tentativa.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class LogEventListener {

    private final LogEntryRepository logEntryRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @RabbitListener(queues = RabbitMQConfig.LOG_EVENTS_QUEUE)
    public void handleLogEvent(LogEventMessage event) {
        try {
            String metadataJson = objectMapper.writeValueAsString(event.metadata());

            LogEntry entry = LogEntry.builder()
                    .type(event.type())
                    .service(event.service())
                    .userId(event.userId())
                    .metadata(metadataJson)
                    .eventTimestamp(event.timestamp())
                    .build();

            logEntryRepository.save(entry);
            log.debug("[LogService] Evento persistido: {} de {}", event.type(), event.service());
        } catch (Exception e) {
            log.error("[LogService] Erro ao processar evento de log: {}", e.getMessage());
            // Não relança a exceção para evitar requeue infinito em caso de payload malformado
        }
    }
}
