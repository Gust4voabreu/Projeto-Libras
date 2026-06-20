package br.com.librassign.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Ponto único de entrada do sistema (porta 8080).
 * Roteia requisições para os microsserviços corretos via Eureka,
 * valida JWT centralmente e injeta o header X-User-Id nas requisições
 * autenticadas — assim os serviços downstream (Chat, Dictionary) não
 * precisam revalidar o token.
 *
 * Porta: 8080
 */
@SpringBootApplication
@EnableDiscoveryClient
public class ApiGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
}
