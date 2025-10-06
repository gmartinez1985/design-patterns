package com.germarna.patterns.command.hexagonalddd.shared.kernel.api;

public interface UseCase<C extends Command, R> {
    R handle(C command);
}
