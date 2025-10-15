package com.germarna.patterns.command.hexagonalddd.shared.commandbus.usecaseresolver;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

public interface UseCaseResolver {
    <C extends Command, R> UseCase<C, R> resolve(C command);
}