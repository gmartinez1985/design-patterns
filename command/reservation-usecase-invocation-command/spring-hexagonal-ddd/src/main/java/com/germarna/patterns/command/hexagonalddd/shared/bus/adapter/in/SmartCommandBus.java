package com.germarna.patterns.command.hexagonalddd.shared.bus.adapter.in;

import com.germarna.patterns.command.hexagonalddd.shared.bus.api.CommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.service.CommandHistoryService;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.spi.CommandAuditRepositoryPort;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.UseCaseRegistry;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.describe.CommandDescription;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.describe.CommandIntrospector;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.describe.DefaultCommandIntrospector;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.internal.UseCaseResolver;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.telemetry.CommandTelemetry;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.telemetry.DefaultCommandTelemetry;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

@Slf4j
public class SmartCommandBus implements CommandBus {

    private final UseCaseResolver resolver;
    private final CommandTelemetry telemetry;
    private final CommandIntrospector introspector;
    private final Clock clock;

    // ===== Constructor preferido (DIP total) =====
    public SmartCommandBus(UseCaseResolver resolver,
                           CommandTelemetry telemetry,
                           CommandIntrospector introspector,
                           Clock clock) {
        this.resolver = Objects.requireNonNull(resolver, "resolver must not be null");
        this.telemetry = Objects.requireNonNull(telemetry, "telemetry");
        this.introspector = Objects.requireNonNull(introspector, "introspector");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    // ===== Constructor anterior (compat): monta registry + telemetry + introspector por defecto =====
    public SmartCommandBus(List<UseCase<?, ?>> useCases,
                           CommandHistoryService history,
                           Clock clock,
                           CommandAuditRepositoryPort repository) {
        this(
                new UseCaseRegistry(Objects.requireNonNull(useCases, "useCases")),
                new DefaultCommandTelemetry(history, repository, log),
                new DefaultCommandIntrospector(),
                clock
        );
    }

    @Override
    @SuppressWarnings("unchecked")
    public <C extends Command, R> R dispatch(C command) {
        Objects.requireNonNull(command, "command");

        final Stopwatch watch = Stopwatch.start(clock);
        final CommandDescription desc = introspector.describe(command);

        try {
            final UseCase<C, R> handler = resolver.resolve(command);
            final R result = handler.handle(command);

            telemetry.success(desc.name(), desc.id(), desc.content(), watch.ms(), watch.started);
            return result;

        } catch (RuntimeException e) {
            telemetry.error(desc.name(), desc.id(), desc.content(), watch.ms(), watch.started, e);
            throw e;
        }
    }

    /* ===== Cronómetro simple ===== */
    private static final class Stopwatch {
        final Instant started;
        final Clock clock;
        private Stopwatch(Instant started, Clock clock) { this.started = started; this.clock = clock; }
        static Stopwatch start(Clock clock) { return new Stopwatch(Instant.now(clock), clock); }
        long ms() { return java.time.Duration.between(started, Instant.now(clock)).toMillis(); }
    }
}
