package br.com.librassign.log;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Microsserviço consumidor de eventos de log.
 * Único CONSUMER da fila "log.events" do RabbitMQ — recebe eventos
 * publicados por Auth, Chat e Dictionary Service e persiste no banco
 * para consulta administrativa posterior.
 *
 * Porta: 8084
 * Banco: log_db (Postgres)
 */
@SpringBootApplication
@EnableDiscoveryClient
public class LogServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(LogServiceApplication.class, args);
    }
}
