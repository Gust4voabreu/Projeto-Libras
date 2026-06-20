package br.com.librassign.log.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Mesma topologia declarada nos serviços produtores (Auth, Chat).
 * O Log Service é o único CONSUMER desta fila — ver LogEventListener.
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
        return new Queue(LOG_EVENTS_QUEUE, true);
    }

    @Bean
    public Binding logEventsBinding(Queue logEventsQueue, DirectExchange logsExchange) {
        return BindingBuilder.bind(logEventsQueue)
                .to(logsExchange)
                .with(LOG_EVENTS_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
