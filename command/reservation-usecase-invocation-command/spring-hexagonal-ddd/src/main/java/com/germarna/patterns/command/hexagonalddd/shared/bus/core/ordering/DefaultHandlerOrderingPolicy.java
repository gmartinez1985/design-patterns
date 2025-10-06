package com.germarna.patterns.command.hexagonalddd.shared.bus.core.ordering;

import java.util.*;

public final class DefaultHandlerOrderingPolicy implements HandlerOrderingPolicy {

    @Override
    public List<Class<?>> orderKeysFor(Class<?> concreteCommand, Set<Class<?>> registeredKeys) {
        Objects.requireNonNull(concreteCommand, "concreteCommand");
        Objects.requireNonNull(registeredKeys, "registeredKeys");

        // 1) Exacto => solo ese
        if (registeredKeys.contains(concreteCommand)) {
            return List.of(concreteCommand);
        }

        // 2) Supertypes/interfaces asignables, ordenados por distancia mínima
        List<Class<?>> candidates = new ArrayList<>();
        for (Class<?> k : registeredKeys) {
            if (k.isAssignableFrom(concreteCommand) && !k.equals(concreteCommand)) {
                candidates.add(k);
            }
        }
        candidates.sort(Comparator.comparingInt(k -> distance(k, concreteCommand)));
        return candidates;
    }

    /** Distancia mínima en la jerarquía desde 'from' (supertipo) hasta 'to' (subtipo). Menor = más específico. */
    private int distance(Class<?> from, Class<?> to) {
        if (from.equals(to)) return 0;
        Queue<Class<?>> q = new ArrayDeque<>();
        Map<Class<?>, Integer> dist = new HashMap<>();
        q.add(to); dist.put(to, 0);
        while (!q.isEmpty()) {
            Class<?> cur = q.remove();
            int d = dist.get(cur);
            if (from.equals(cur)) return d;
            Class<?> sup = cur.getSuperclass();
            if (sup != null && dist.putIfAbsent(sup, d + 1) == null) q.add(sup);
            for (Class<?> itf : cur.getInterfaces()) {
                if (dist.putIfAbsent(itf, d + 1) == null) q.add(itf);
            }
        }
        return Integer.MAX_VALUE / 2;
    }
}
