package com.germarna.patterns.command.hexagonalddd.shared.bus.core.telemetry;


import java.time.Instant;

public interface CommandTelemetry {
    void success(String name, String id, String content, long durationMs, Instant occurredAt);
    void error(String name, String id, String content, long durationMs, Instant occurredAt, RuntimeException e);
}
