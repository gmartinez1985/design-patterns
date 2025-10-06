package com.germarna.patterns.command.hexagonalddd.shared.bus.core.unwrap;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;

public interface UseCaseUnwrapper {
    /** Devuelve el handler base (sin decoradores). */
    UseCase<?, ?> unwrap(UseCase<?, ?> useCase);

    /**
     * Devuelve solo los handlers “outermost” (los que no son delegado de ningún otro).
     * Implementación por defecto: no filtra.
     */
    default List<UseCase<?, ?>> retainOutermost(List<UseCase<?, ?>> all) {
        return all;
    }
}
