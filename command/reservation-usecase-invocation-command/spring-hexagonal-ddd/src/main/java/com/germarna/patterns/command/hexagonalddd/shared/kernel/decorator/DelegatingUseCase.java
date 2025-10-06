package com.germarna.patterns.command.hexagonalddd.shared.kernel.decorator;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

public interface DelegatingUseCase<C extends Command, R> extends UseCase<C, R> {
    UseCase<C, R> getDelegate();
}
