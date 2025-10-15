package com.germarna.patterns.command.hexagonalddd.shared.commandbus.commandtype;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

public interface CommandTypeResolver {
    Class<?> resolveFor(UseCase<?, ?> useCase);
}
