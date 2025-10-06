package com.germarna.patterns.command.hexagonalddd.shared.bus.core.duplicate;


import com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging.UseCaseRegistryLogger;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;

public final class IgnoreDuplicateRegistrationPolicy implements DuplicateRegistrationPolicy {
    @Override
    public void handleDuplicate(Class<?> commandType,
                                List<UseCase<?, ?>> currentHandlers,
                                UseCase<?, ?> duplicate,
                                UseCaseRegistryLogger logger) {
        logger.onDuplicateIgnored(commandType, duplicate);
    }
}
