package com.germarna.patterns.command.hexagonalddd.shared.bus.core.ordering;

import java.util.List;
import java.util.Set;

public interface HandlerOrderingPolicy {
    /**
     * Devuelve las claves (tipos de Command) en el orden en que deben consultarse
     * para un comando concreto. Si existe match exacto, se devuelve solo ese.
     * Si no, se devuelven los supertypes/interfaces ordenados por cercanía.
     */
    List<Class<?>> orderKeysFor(Class<?> concreteCommand, Set<Class<?>> registeredKeys);
}
