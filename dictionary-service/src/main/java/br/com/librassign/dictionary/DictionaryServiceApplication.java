package br.com.librassign.dictionary;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * Microsserviço de dicionário de sinais Libras.
 * Armazena sinais com embeddings vetoriais (pgvector) para permitir
 * busca semântica (RAG) — o Chat Service consulta este serviço antes
 * de chamar a IA, para fornecer contexto sobre sinais específicos.
 *
 * Porta: 8083
 * Banco: dict_db (Postgres + extensão pgvector)
 */
@SpringBootApplication
@EnableDiscoveryClient
public class DictionaryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(DictionaryServiceApplication.class, args);
    }
}
