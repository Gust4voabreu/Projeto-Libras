package br.com.librassign.log.repository;

import br.com.librassign.log.entity.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface LogEntryRepository extends JpaRepository<LogEntry, java.util.UUID> {

    @Query("""
            SELECT l FROM LogEntry l
            WHERE (:type IS NULL OR l.type = :type)
              AND (:from IS NULL OR l.eventTimestamp >= :from)
              AND (:to IS NULL OR l.eventTimestamp <= :to)
            ORDER BY l.eventTimestamp DESC
            """)
    List<LogEntry> findByFilters(
            @Param("type") String type,
            @Param("from") Instant from,
            @Param("to") Instant to
    );

    long countByType(String type);
}
