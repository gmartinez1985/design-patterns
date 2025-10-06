package com.germarna.patterns.command.hexagonalddd.shared.bus.core.duplicate;

import com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging.UseCaseRegistryLogger;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;

public interface DuplicateRegistrationPolicy {
    /**
     * Se invoca cuando ya existe al menos un handler registrado para 'commandType'
     * y se intenta registrar exactamente el mismo 'useCase' otra vez.
     */
    void handleDuplicate(Class<?> commandType,
                         List<UseCase<?, ?>> currentHandlers,
                         UseCase<?, ?> duplicate,
                         UseCaseRegistryLogger logger);
}
