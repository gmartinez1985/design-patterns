package com.germarna.patterns.command.hexagonalddd.shared.bus.core.internal;


import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;

public interface UseCaseResolver {
    <C extends Command, R> UseCase<C, R> resolve(C command);
    <C extends Command, R> List<UseCase<C, R>> resolveAll(C command);
}
