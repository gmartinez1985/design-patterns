package com.germarna.patterns.command.hexagonalddd.shared.commandbus.usecaseresolver;

import com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry.UseCaseRegistry;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.*;

public final class SimpleUseCaseResolver implements UseCaseResolver {

    private final UseCaseRegistry registry;

    public SimpleUseCaseResolver(UseCaseRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    @Override
    @SuppressWarnings("unchecked")
    public <C extends Command, R> UseCase<C, R> resolve(C command) {
        final Class<?> commandClass = command.getClass();

        UseCase<?, ?> useCase = registry.findHandler(commandClass).orElse(null);
        if (useCase == null) useCase = resolveBySuperclasses(commandClass);
        if (useCase == null) useCase = resolveByInterfaces(commandClass);
        if (useCase == null) {
            throw new IllegalStateException("No handler registered for " + commandClass.getName());
        }
        return (UseCase<C, R>) useCase;
    }

    private UseCase<?, ?> resolveBySuperclasses(Class<?> commandClass) {
        Class<?> superClass = commandClass.getSuperclass();
        if (superClass == null) return null;
        return registry.findHandler(superClass).orElseGet(() -> resolveBySuperclasses(superClass));
    }

    private UseCase<?, ?> resolveByInterfaces(Class<?> commandClass) {
        Deque<Class<?>> queue = new ArrayDeque<>(List.of(commandClass.getInterfaces()));
        Set<Class<?>> seen = new HashSet<>();
        while (!queue.isEmpty()) {
            Class<?> itf = queue.removeFirst();
            if (!seen.add(itf)) continue;

            Optional<UseCase<?, ?>> found = registry.findHandler(itf);
            if (found.isPresent()) return found.get();

            queue.addAll(Arrays.asList(itf.getInterfaces()));
        }
        return null;
    }
}
