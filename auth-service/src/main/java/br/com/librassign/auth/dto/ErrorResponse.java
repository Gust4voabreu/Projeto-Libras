package br.com.librassign.auth.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Formato padronizado de erro retornado por toda a API.
 * Usado por todos os microsserviços para manter consistência.
 *
 * Exemplo:
 * {
 *   "timestamp": "2026-06-18T14:30:00Z",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Email já cadastrado",
 *   "path": "/auth/register",
 *   "fieldErrors": null
 * }
 */
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
    public static ErrorResponse of(int status, String error, String message, String path) {
        return new ErrorResponse(Instant.now(), status, error, message, path, null);
    }

    public static ErrorResponse withFieldErrors(int status, String error, String message, String path, Map<String, String> fieldErrors) {
        return new ErrorResponse(Instant.now(), status, error, message, path, fieldErrors);
    }
}
