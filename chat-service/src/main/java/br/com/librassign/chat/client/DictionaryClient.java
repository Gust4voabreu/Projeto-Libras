package br.com.librassign.chat.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Cliente Feign para o Dictionary Service.
 *
 * O valor "dictionary-service" é o NOME LÓGICO registrado no Eureka
 * (spring.application.name do Dictionary Service) — não é host:porta.
 * O Eureka resolve isso dinamicamente, permitindo múltiplas instâncias
 * com balanceamento de carga automático.
 */
@FeignClient(name = "dictionary-service")
public interface DictionaryClient {

    @GetMapping("/dictionary/search")
    List<SignDto> search(
            @RequestParam("q") String query,
            @RequestParam("limit") int limit,
            @RequestParam(value = "region", required = false) String region
    );

    record SignDto(
            String id,
            String gloss,
            String portuguese,
            String description,
            String region,
            String videoUrl
    ) {}
}
