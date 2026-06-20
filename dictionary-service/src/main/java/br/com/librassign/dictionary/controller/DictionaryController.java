package br.com.librassign.dictionary.controller;

import br.com.librassign.dictionary.dto.CreateSignRequest;
import br.com.librassign.dictionary.dto.SignResponse;
import br.com.librassign.dictionary.service.DictionaryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Endpoints do dicionário de sinais.
 * Base path: /dictionary
 *
 * /dictionary/signs (POST) é restrito a ADMIN — validado pelo
 * API Gateway com base na claim "role" do JWT.
 */
@RestController
@RequestMapping("/dictionary")
@RequiredArgsConstructor
@Tag(name = "Dicionário", description = "Busca semântica de sinais de Libras (RAG)")
public class DictionaryController {

    private final DictionaryService dictionaryService;

    @GetMapping("/search")
    @Operation(summary = "Busca semântica de sinais por similaridade vetorial")
    public ResponseEntity<List<SignResponse>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "5") int limit,
            @RequestParam(required = false) String region
    ) {
        return ResponseEntity.ok(dictionaryService.search(q, limit, region));
    }

    @GetMapping("/signs/{gloss}")
    @Operation(summary = "Busca um sinal específico pelo gloss exato")
    public ResponseEntity<SignResponse> findByGloss(@PathVariable String gloss) {
        return ResponseEntity.ok(dictionaryService.findByGloss(gloss));
    }

    @PostMapping("/signs")
    @Operation(summary = "Cadastra um novo sinal no dicionário (requer ADMIN)")
    public ResponseEntity<SignResponse> create(@Valid @RequestBody CreateSignRequest request) {
        SignResponse response = dictionaryService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
