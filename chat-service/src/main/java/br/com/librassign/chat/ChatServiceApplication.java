package br.com.librassign.chat;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * Microsserviço central de processamento de chat.
 * Orquestra: persistência de conversas, chamada ao provedor de IA
 * (Gemini/GPT/Groq), consulta ao Dictionary Service para contexto (RAG)
 * e chamada à API VLibras para gerar o avatar animado.
 *
 * Porta: 8082
 * Banco: chat_db (Postgres)
 */
@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class ChatServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatServiceApplication.class, args);
    }
}
