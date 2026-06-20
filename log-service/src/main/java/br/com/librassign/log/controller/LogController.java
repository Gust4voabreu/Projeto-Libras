package br.com.librassign.log.controller;

import br.com.librassign.log.dto.LogEntryResponse;
import br.com.librassign.log.dto.MetricsResponse;
import br.com.librassign.log.service.LogQueryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

/**
 * Endpoints administrativos de consulta de logs.
 * Base path: /logs
 *
 * Protegido por ROLE_ADMIN — validado pelo API Gateway com base na
 * claim "role" do JWT (ver api-gateway/.../JwtAuthenticationFilter.java).
 */
@RestController
@RequestMapping("/logs")
@RequiredArgsConstructor
@Tag(name = "Logs", description = "Consulta administrativa de eventos e métricas (requer ADMIN)")
public class LogController {

    private final LogQueryService logQueryService;

    @GetMapping("/events")
    @Operation(summary = "Lista eventos de log com filtros opcionais")
    public ResponseEntity<List<LogEntryResponse>> getEvents(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to
    ) {
        return ResponseEntity.ok(logQueryService.findEvents(type, from, to));
    }

    @GetMapping("/metrics")
    @Operation(summary = "Retorna métricas agregadas de uso do sistema")
    public ResponseEntity<MetricsResponse> getMetrics() {
        return ResponseEntity.ok(logQueryService.getMetrics());
    }
}
