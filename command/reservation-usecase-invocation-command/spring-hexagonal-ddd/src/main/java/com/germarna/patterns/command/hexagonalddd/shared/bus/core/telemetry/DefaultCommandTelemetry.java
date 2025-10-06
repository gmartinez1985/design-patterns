// src/main/java/com/germarna/patterns/command/hexagonalddd/shared/bus/core/telemetry/DefaultCommandTelemetry.java
package com.germarna.patterns.command.hexagonalddd.shared.bus.core.telemetry;

import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.model.CommandRecord;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.service.CommandHistoryService;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.spi.CommandAuditRepositoryPort;
import org.slf4j.Logger;

import java.time.Instant;
import java.util.Objects;

public final class DefaultCommandTelemetry implements CommandTelemetry {

    private final CommandHistoryService history;
    private final CommandAuditRepositoryPort repository;
    private final Logger log;

    public DefaultCommandTelemetry(CommandHistoryService history,
                                   CommandAuditRepositoryPort repository,
                                   Logger smartBusLogger) {
        this.history = Objects.requireNonNull(history, "history");
        this.repository = Objects.requireNonNull(repository, "repository");
        this.log = Objects.requireNonNull(smartBusLogger, "smartBusLogger");
    }

    @Override
    public void success(String name, String id, String content, long durationMs, Instant occurredAt) {
        // Log en el formato que ya usabas
        log.info("Command SUCCESS name={} id={} ms={} content={}", name, id, durationMs, content);

        // Crear registro con factory correcto
        CommandRecord rec = CommandRecord.success(
                occurredAt,      // startTime
                durationMs,      // durationMs
                name,            // commandName
                id != null ? id : "", // commandId
                content          // content
        );
        append(rec);
    }

    @Override
    public void error(String name, String id, String content, long durationMs, Instant occurredAt, RuntimeException e) {
        log.info("Command ERROR name={} id={} ms={} content={} error={}",
                name, id, durationMs, content, e.toString());

        CommandRecord rec = CommandRecord.error(
                occurredAt,      // startTime
                durationMs,      // durationMs
                name,            // commandName
                id != null ? id : "", // commandId
                content,         // content
                e.getMessage()   // error
        );
        append(rec);
    }

    private void append(CommandRecord rec) {
        history.add(rec);
        try {
            repository.append(rec);
        } catch (Exception ex) {
            // La auditoría no debe romper el flujo del comando
            log.warn("Command AUDIT append failed: {}", ex.toString());
        }
    }
}
