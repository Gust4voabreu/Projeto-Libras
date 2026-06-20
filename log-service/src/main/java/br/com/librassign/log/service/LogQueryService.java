package br.com.librassign.log.service;

import br.com.librassign.log.dto.LogEntryResponse;
import br.com.librassign.log.dto.MetricsResponse;
import br.com.librassign.log.repository.LogEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LogQueryService {

    private final LogEntryRepository logEntryRepository;

    public List<LogEntryResponse> findEvents(String type, Instant from, Instant to) {
        return logEntryRepository.findByFilters(type, from, to).stream()
                .map(LogEntryResponse::from)
                .toList();
    }

    public MetricsResponse getMetrics() {
        return new MetricsResponse(
                logEntryRepository.countByType("LOGIN"),
                logEntryRepository.countByType("REGISTER"),
                logEntryRepository.countByType("CHAT_MESSAGE"),
                logEntryRepository.countByType("AI_ERROR"),
                logEntryRepository.countByType("DICT_SEARCH")
        );
    }
}
