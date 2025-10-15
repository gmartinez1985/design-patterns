package com.germarna.patterns.command.hexagonalddd.shared.commandbus.commandtype;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;

public final class JdkCommandTypeResolver implements CommandTypeResolver {

    @Override
    public Class<?> resolveFor(UseCase<?, ?> useCase) {
        Objects.requireNonNull(useCase, "useCase must not be null");
        Class<?> rootClass = effectiveClass(useCase.getClass());

        Deque<Type> toVisit = new ArrayDeque<>();
        Set<Type> seen = java.util.Collections.newSetFromMap(new IdentityHashMap<>());
        toVisit.add(rootClass);

        while (!toVisit.isEmpty()) {
            Type t = toVisit.removeFirst();
            if (!seen.add(t)) continue;

            Class<?> resolved = tryResolveFromType(t, toVisit);
            if (resolved != null) return resolved;

            scheduleSupertypes(t, toVisit);
        }
        throw new IllegalStateException("Cannot resolve Command type for " + useCase.getClass().getName());
    }

    /* ===== helpers internos ===== */

    private Class<?> tryResolveFromType(Type t, Deque<Type> toVisit) {
        if (t instanceof ParameterizedType pt) {
            return tryResolveFromParameterized(pt, toVisit);
        }
        if (t instanceof Class<?> cls) {
            for (Type gi : cls.getGenericInterfaces()) {
                if (gi instanceof ParameterizedType giPt) {
                    Class<?> c = tryResolveFromParameterized(giPt, toVisit);
                    if (c != null) return c;
                }
            }
        }
        return null;
    }

    private Class<?> tryResolveFromParameterized(ParameterizedType pt, Deque<Type> toVisit) {
        Type raw = pt.getRawType();
        if (raw instanceof Class<?> rawClass && UseCase.class.equals(rawClass)) {
            return extractClassArg(pt.getActualTypeArguments()[0]);
        }
        if (raw instanceof Class<?> rawParam) {
            enqueue(rawParam, toVisit);
        }
        return null;
    }

    private Class<?> extractClassArg(Type cArg) {
        if (cArg instanceof Class<?> c) return c;
        if (cArg instanceof ParameterizedType p && p.getRawType() instanceof Class<?> rc) return rc;
        return null;
    }

    private void scheduleSupertypes(Type t, Deque<Type> toVisit) {
        if (t instanceof Class<?> cls) {
            Type gs = cls.getGenericSuperclass();
            if (gs != null) toVisit.addLast(gs);
            for (Type gi : cls.getGenericInterfaces()) toVisit.addLast(gi);
        }
    }

    private void enqueue(Class<?> cls, Deque<Type> q) {
        Type gs = cls.getGenericSuperclass();
        if (gs != null) q.addLast(gs);
        for (Type gi : cls.getGenericInterfaces()) q.addLast(gi);
    }

    private Class<?> effectiveClass(Class<?> k) {
        return (k.getName().contains("$$") && k.getSuperclass() != null) ? k.getSuperclass() : k;
    }
}
