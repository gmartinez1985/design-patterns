package com.germarna.patterns.command.hexagonalddd.shared.commandbus.runtime;

import com.germarna.patterns.command.hexagonalddd.shared.commandbus.api.CommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.usecaseresolver.UseCaseResolver;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.Objects;

public final class SimpleCommandBus implements CommandBus {

    private final UseCaseResolver resolver;

    public SimpleCommandBus(UseCaseResolver resolver) {
        this.resolver = Objects.requireNonNull(resolver, "resolver must not be null");
    }

    @Override
    public <C extends Command, R> R dispatch(C command) {
        Objects.requireNonNull(command, "command must not be null");
        UseCase<C, R> useCase = resolver.resolve(command);
        return useCase.handle(command);
    }
}
