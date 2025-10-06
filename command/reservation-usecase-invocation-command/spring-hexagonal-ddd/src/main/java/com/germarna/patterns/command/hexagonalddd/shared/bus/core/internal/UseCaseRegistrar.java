package com.germarna.patterns.command.hexagonalddd.shared.bus.core.internal;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;

public interface UseCaseRegistrar {
    void registerAllUseCases(List<UseCase<?, ?>> useCases);
}
