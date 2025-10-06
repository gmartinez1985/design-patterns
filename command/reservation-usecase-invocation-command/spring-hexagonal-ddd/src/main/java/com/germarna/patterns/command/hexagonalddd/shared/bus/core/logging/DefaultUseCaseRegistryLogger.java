package com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class DefaultUseCaseRegistryLogger implements UseCaseRegistryLogger {

    @Override
    public void onRegister(Class<?> commandType, UseCase<?, ?> useCase, UseCase<?, ?> baseUseCase) {
        log.debug("UseCase REGISTER commandType={} useCase={} base={}",
                commandType.getSimpleName(),
                simple(useCase.getClass()),
                simple(baseUseCase.getClass()));
    }

    @Override
    public void onDuplicateIgnored(Class<?> commandType, UseCase<?, ?> useCase) {
        log.debug("UseCase REGISTER (duplicate ignored) commandType={} useCase={}",
                commandType.getSimpleName(),
                simple(useCase.getClass()));
    }

    /* ===== Helpers ===== */

    private String simple(Class<?> cls) {
        return effectiveClass(cls).getSimpleName();
    }

    private Class<?> effectiveClass(Class<?> cls) {
        return (cls.getName().contains("$$") && cls.getSuperclass() != null && cls.getSuperclass() != Object.class)
                ? cls.getSuperclass()
                : cls;
    }
}
