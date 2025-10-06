package com.germarna.patterns.command.hexagonalddd.shared.kernel.decorator;


import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import lombok.Getter;


@Getter
public abstract class BaseUseCaseDecorator<C extends Command, R> implements UseCase<C, R> {

    protected final UseCase<C, R> delegate;

    protected BaseUseCaseDecorator(UseCase<C, R> delegate) {
        this.delegate = delegate;
    }

    @Override
    public R handle(C command) {
        return delegate.handle(command);
    }
}
