package br.com.librassign.log.dto;

public record MetricsResponse(
        long totalLogins,
        long totalRegistrations,
        long totalChatMessages,
        long totalAiErrors,
        long totalDictSearches
) {}
