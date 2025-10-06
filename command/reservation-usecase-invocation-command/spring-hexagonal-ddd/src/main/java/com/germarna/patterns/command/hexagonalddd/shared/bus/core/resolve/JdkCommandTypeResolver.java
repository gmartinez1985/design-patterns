package com.germarna.patterns.command.hexagonalddd.shared.bus.core.resolve;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import lombok.extern.slf4j.Slf4j;

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Proxy;
import java.lang.reflect.Type;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public final class JdkCommandTypeResolver implements CommandTypeResolver {

    private final Map<Class<?>, Class<?>> cache = new ConcurrentHashMap<>();

    @Override
    public Class<?> resolveFor(UseCase<?, ?> useCase) {
        final Class<?> beanClass = useCase.getClass();
        final Class<?> effective = isCglib(beanClass) && beanClass.getSuperclass() != null
                ? beanClass.getSuperclass()
                : beanClass;
        return cache.computeIfAbsent(effective, this::resolveFromHierarchy);
    }

    /* ====== implementación refactorizada (baja complejidad) ====== */

    private Class<?> resolveFromHierarchy(Class<?> root) {
        final Deque<Type> queue = new ArrayDeque<>();
        final Set<Type> seen = Collections.newSetFromMap(new ConcurrentHashMap<>());

        if (Proxy.isProxyClass(root)) {
            Collections.addAll(queue, root.getGenericInterfaces());
        } else {
            queue.add(root);
        }

        while (!queue.isEmpty()) {
            final Type t = queue.removeFirst();
            if (!seen.add(t)) continue;

            final Optional<Class<?>> hit = tryResolveFrom(t);
            if (hit.isPresent()) return hit.get();

            enqueueNextTypes(t, queue);
        }

        throw new IllegalStateException("Cannot resolve UseCase<C,R> command type for " + root.getName());
    }

    private Optional<Class<?>> tryResolveFrom(Type t) {
        if (t instanceof ParameterizedType pt) {
            if (isUseCase(pt)) {
                return extractCommandType(pt.getActualTypeArguments()[0]);
            }
            return Optional.empty();
        }
        if (t instanceof Class<?> cls) {
            for (Type gi : cls.getGenericInterfaces()) {
                if (gi instanceof ParameterizedType p && isUseCase(p)) {
                    return extractCommandType(p.getActualTypeArguments()[0]);
                }
            }
        }
        return Optional.empty();
    }

    private void enqueueNextTypes(Type t, Deque<Type> q) {
        if (t instanceof ParameterizedType pt && pt.getRawType() instanceof Class<?> raw) {
            enqueueClassHierarchy(raw, q);
            return;
        }
        if (t instanceof Class<?> cls) {
            enqueueClassHierarchy(cls, q);
        }
    }

    private boolean isUseCase(ParameterizedType pt) {
        final Type raw = pt.getRawType();
        return (raw instanceof Class<?>) && UseCase.class.equals((Class<?>) raw);
    }

    private Optional<Class<?>> extractCommandType(Type typeArg) {
        if (typeArg instanceof Class<?> c) return Optional.of(c);
        if (typeArg instanceof ParameterizedType p && p.getRawType() instanceof Class<?> raw) return Optional.of(raw);
        return Optional.empty();
    }

    private void enqueueClassHierarchy(Class<?> cls, Deque<Type> q) {
        for (Type gi : cls.getGenericInterfaces()) q.addLast(gi);
        final Type superType = cls.getGenericSuperclass();
        if (superType != null) q.addLast(superType);
    }

    private boolean isCglib(Class<?> cls) {
        return cls.getName().contains("$$");
    }
}
