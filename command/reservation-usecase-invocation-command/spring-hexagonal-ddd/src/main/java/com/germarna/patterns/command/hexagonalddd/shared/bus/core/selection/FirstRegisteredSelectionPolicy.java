package com.germarna.patterns.command.hexagonalddd.shared.bus.core.selection;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;

public final class FirstRegisteredSelectionPolicy implements HandlerSelectionPolicy {
    @Override
    public UseCase<?, ?> select(List<UseCase<?, ?>> handlers) {
        if (handlers == null || handlers.isEmpty()) {
            throw new IllegalArgumentException("handlers is empty");
        }
        return handlers.get(0);
    }
}