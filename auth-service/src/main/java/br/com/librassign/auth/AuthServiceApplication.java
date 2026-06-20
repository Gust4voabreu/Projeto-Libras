package br.com.librassign.auth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Microsserviço de autenticação e autorização.
 * Responsável por: registro, login, emissão e validação de JWT,
 * refresh token e dados do usuário autenticado.
 *
 * Porta: 8081
 * Banco: auth_db (Postgres)
 */
@SpringBootApplication
@EnableDiscoveryClient
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }
}
