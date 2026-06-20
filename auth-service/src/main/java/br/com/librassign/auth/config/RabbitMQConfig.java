package br.com.librassign.auth.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do RabbitMQ — usado SOMENTE para logs/eventos assíncronos.
 *
 * Topologia:
 *   Exchange "libras.logs" (tipo direct)
 *     └── Routing key "log.events" → Queue "log.events"
 *
 * Cada microsserviço (Auth, Chat, Dictionary) é PRODUCER: publica eventos
 * aqui quando algo relevante acontece (login, mensagem de chat, erro de IA).
 *
 * O Log Service é o único CONSUMER: lê a fila e persiste no banco de logs.
 *
 * Por que declarar a mesma topologia em cada serviço?
 * O RabbitMQ é idempotente para declarações — se o exchange/queue já existem
 * com a mesma config, a declaração é um no-op. Isso evita exigir que o
 * Log Service suba primeiro.
 */
@Configuration
public class RabbitMQConfig {

    public static final String LOGS_EXCHANGE = "libras.logs";
    public static final String LOG_EVENTS_QUEUE = "log.events";
    public static final String LOG_EVENTS_ROUTING_KEY = "log.events";

    @Bean
    public DirectExchange logsExchange() {
        return new DirectExchange(LOGS_EXCHANGE, true, false);
    }

    @Bean
    public Queue logEventsQueue() {
        return new Queue(LOG_EVENTS_QUEUE, true); // durable=true — sobrevive a restart do broker
    }

    @Bean
    public Binding logEventsBinding(Queue logEventsQueue, DirectExchange logsExchange) {
        return BindingBuilder.bind(logEventsQueue)
                .to(logsExchange)
                .with(LOG_EVENTS_ROUTING_KEY);
    }

    /** Serializa/desserializa mensagens como JSON (em vez do padrão Java Serializable) */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
