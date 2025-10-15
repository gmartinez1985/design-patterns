package com.germarna.patterns.command.hexagonalddd.shared.commandbus.interceptor;

import com.germarna.patterns.command.hexagonalddd.shared.commandbus.api.CommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import org.slf4j.MDC;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public final class TimingCommandBusInterceptor implements CommandBus {

    private static final String MDC_MS_KEY = "cbus.ms";

    private final CommandBus delegate;
    private final Clock clock;

    public TimingCommandBusInterceptor(CommandBus delegate, Clock clock) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
        this.clock    = Objects.requireNonNull(clock,    "clock must not be null");
    }

    @Override
    public <C extends Command, R> R dispatch(C command) {
        Objects.requireNonNull(command, "command must not be null");
        Instant start = Instant.now(clock);
        try {
            return delegate.dispatch(command);
        } finally {
            long ms = Duration.between(start, Instant.now(clock)).toMillis();
            MDC.put(MDC_MS_KEY, Long.toString(ms));
        }
    }
}
