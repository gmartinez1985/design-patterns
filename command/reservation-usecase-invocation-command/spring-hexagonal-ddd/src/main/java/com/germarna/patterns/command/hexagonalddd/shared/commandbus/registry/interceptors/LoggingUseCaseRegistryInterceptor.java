package com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry.interceptors;

import com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry.UseCaseRegistry;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
public final class LoggingUseCaseRegistryInterceptor implements UseCaseRegistry {

    private final UseCaseRegistry delegate;

    public LoggingUseCaseRegistryInterceptor(UseCaseRegistry delegate) {
        this.delegate = Objects.requireNonNull(delegate, "delegate must not be null");
    }

    @Override
    public void registerAll(List<UseCase<?, ?>> useCases) {
        // 1) registra en el delegate (hará su selección de outermost)
        delegate.registerAll(useCases);

        // 2) LOG solo si ESTE use case es el que quedó como handler para su command
        for (UseCase<?, ?> uc : useCases) {
            Class<?> cmdType = delegate.commandTypeOf(uc);
            delegate.findHandler(cmdType).ifPresent(registered -> {
                if (registered == uc) {
                    String cmd  = cmdType.getSimpleName();
                    String outer = delegate.effectiveNameOf(uc);
                    String base  = delegate.baseNameOf(uc);
                    log.debug("UseCase REGISTER commandType={} useCase={} base={}", cmd, outer, base);
                }
            });
        }
    }

    @Override public Optional<UseCase<?, ?>> findHandler(Class<?> commandType) { return delegate.findHandler(commandType); }
    @Override public Class<?> commandTypeOf(UseCase<?, ?> useCase) { return delegate.commandTypeOf(useCase); }
    @Override public String effectiveNameOf(UseCase<?, ?> uc) { return delegate.effectiveNameOf(uc); }
    @Override public String baseNameOf(UseCase<?, ?> uc) { return delegate.baseNameOf(uc); }
}

