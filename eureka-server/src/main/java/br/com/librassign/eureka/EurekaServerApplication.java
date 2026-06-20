package br.com.librassign.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Servidor de Service Discovery.
 * Todos os outros microsserviços (Auth, Chat, Dictionary, Log, Gateway)
 * se registram aqui ao subir, e se descobrem mutuamente por nome lógico
 * em vez de IP/porta fixos.
 *
 * Dashboard disponível em: http://localhost:8761
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
