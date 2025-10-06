package com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

public interface UseCaseRegistryLogger {
    void onRegister(Class<?> commandType, UseCase<?, ?> useCase, UseCase<?, ?> baseUseCase);
    void onDuplicateIgnored(Class<?> commandType, UseCase<?, ?> useCase);
}
