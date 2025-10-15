package com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;
import java.util.Optional;

public interface UseCaseRegistry {
    Optional<UseCase<?, ?>> findHandler(Class<?> commandType);
    void registerAll(List<UseCase<?, ?>> useCases);
    Class<?> commandTypeOf(UseCase<?, ?> useCase);
    String effectiveNameOf(UseCase<?, ?> uc);
    String baseNameOf(UseCase<?, ?> uc);
}