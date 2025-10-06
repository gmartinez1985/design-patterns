package com.germarna.patterns.command.hexagonalddd.shared.bus.core.selection;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.List;

public interface HandlerSelectionPolicy {
    /** Selecciona un único handler de la lista aplicable (misma clave de Command). */
    UseCase<?, ?> select(List<UseCase<?, ?>> handlers);
}
