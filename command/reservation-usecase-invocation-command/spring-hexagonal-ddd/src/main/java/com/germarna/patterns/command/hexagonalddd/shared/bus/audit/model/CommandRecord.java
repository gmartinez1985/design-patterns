package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.model;

import java.time.Instant;

public final class CommandRecord {

    public enum Outcome { SUCCESS, ERROR }

    public final Instant startTime;
    public final long durationMs;
    public final Outcome outcome;
    public final String commandName;
    public final String commandId;
    public final String content;
    public final String error;

    private CommandRecord(
            Instant startTime,
            long durationMs,
            Outcome outcome,
            String commandName,
            String commandId,
            String content,
            String error
    ) {
        this.startTime = startTime;
        this.durationMs = durationMs;
        this.outcome = outcome;
        this.commandName = commandName;
        this.commandId = commandId;
        this.content = content;
        this.error = error;
    }

    public static CommandRecord success(
            Instant startTime,
            long durationMs,
            String name,
            String id,
            String content
    ) {
        return new CommandRecord(startTime, durationMs, Outcome.SUCCESS, name, id, content, null);
    }

    public static CommandRecord error(
            Instant startTime,
            long durationMs,
            String name,
            String id,
            String content,
            String error
    ) {
        return new CommandRecord(startTime, durationMs, Outcome.ERROR, name, id, content, error);
    }

    @Override
    public String toString() {
        return "CommandRecord{" +
                "startTime=" + startTime +
                ", durationMs=" + durationMs +
                ", outcome=" + outcome +
                ", commandName='" + commandName + '\'' +
                ", commandId='" + commandId + '\'' +
                ", content=" + content +
                (error != null ? ", error='" + error + '\'' : "") +
                '}';
    }
}
