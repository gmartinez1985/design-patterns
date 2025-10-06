package com.germarna.patterns.command.hexagonalddd.shared.bus.audit.adapter.jpa;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@Table(name = "audit_command")
public class AuditCommandEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;


    @Column(name = "duration_ms", nullable = false)
    private long durationMs;


    @Column(name = "outcome", nullable = false, length = 16)
    private String outcome;


    @Column(name = "command_name", nullable = false, length = 200)
    private String commandName;


    @Column(name = "command_id", nullable = false, length = 64)
    private String commandId;


    @Lob
    @Column(name = "content")
    private String content;


    @Lob
    @Column(name = "error_message")
    private String errorMessage;
}
