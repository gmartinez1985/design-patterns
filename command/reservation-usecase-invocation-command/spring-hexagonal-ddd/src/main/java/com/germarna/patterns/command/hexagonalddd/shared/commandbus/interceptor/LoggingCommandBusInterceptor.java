package com.germarna.patterns.command.hexagonalddd.shared.commandbus.interceptor;

import com.germarna.patterns.command.hexagonalddd.shared.commandbus.api.CommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry.UseCaseRegistry;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.usecaseresolver.UseCaseResolver;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.Objects;

@Slf4j
public final class LoggingCommandBusInterceptor implements CommandBus {

    private static final String MDC_MS_KEY = "cbus.ms";

    private final CommandBus delegate;
    private final UseCaseResolver resolver;
    private final UseCaseRegistry registry;

    public LoggingCommandBusInterceptor(CommandBus delegate, UseCaseResolver resolver, UseCaseRegistry registry) {
        this.delegate = Objects.requireNonNull(delegate);
        this.resolver = Objects.requireNonNull(resolver);
        this.registry = Objects.requireNonNull(registry);
    }

    @Override
    public <C extends Command, R> R dispatch(C command) {
        Objects.requireNonNull(command, "command must not be null");
        final String name = command.getClass().getSimpleName();
        final String content = String.valueOf(command);
        final UseCase<C, R> handlerForLog = resolver.resolve(command);

        try {
            R result = delegate.dispatch(command);
            String ms = MDC.get(MDC_MS_KEY);
            log.info("Command SUCCESS commandName={} useCase={} base={} ms={} commandContent={}",
                    name,
                    registry.effectiveNameOf(handlerForLog),
                    registry.baseNameOf(handlerForLog),
                    ms != null ? ms : "NA",
                    content
            );
            return result;
        } catch (RuntimeException e) {
            String ms = MDC.get(MDC_MS_KEY);
            log.info("Command ERROR commandName={} useCase={} base={} ms={} commandContent={} error={}",
                    name,
                    registry.effectiveNameOf(handlerForLog),
                    registry.baseNameOf(handlerForLog),
                    ms != null ? ms : "NA",
                    content,
                    e.toString()
            );
            throw e;
        } finally {
            MDC.remove(MDC_MS_KEY);
        }
    }
}
