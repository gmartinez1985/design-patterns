package com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry;

import com.germarna.patterns.command.hexagonalddd.shared.commandbus.commandtype.CommandTypeResolver;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.decorator.BaseUseCaseDecorator;

import java.util.*;

public final class SimpleUseCaseRegistry implements UseCaseRegistry {

    private final Map<Class<?>, UseCase<?, ?>> useCasesRegistry = new LinkedHashMap<>();
    private final CommandTypeResolver commandTypeResolver;

    public SimpleUseCaseRegistry(List<UseCase<?, ?>> useCases, CommandTypeResolver resolver) {
        this.commandTypeResolver = Objects.requireNonNull(resolver, "resolver must not be null");
        registerAll(useCases);
    }

    @Override
    public Optional<UseCase<?, ?>> findHandler(Class<?> commandType) {
        return Optional.ofNullable(useCasesRegistry.get(commandType));
    }

    @Override
    public void registerAll(List<UseCase<?, ?>> useCases) {
        Objects.requireNonNull(useCases, "useCases must not be null");
        final List<UseCase<?, ?>> outermost = selectOutermostUseCases(useCases);
        for (UseCase<?, ?> uc : outermost) {
            final Class<?> cmdType = commandTypeResolver.resolveFor(uc);
            final UseCase<?, ?> prev = useCasesRegistry.putIfAbsent(cmdType, uc);
            if (prev != null && prev != uc) {
                throw new IllegalStateException(
                        "Duplicate handler for command " + cmdType.getName()
                                + ": " + prev.getClass().getName() + " vs " + uc.getClass().getName()
                );
            }
        }
    }

    @Override
    public Class<?> commandTypeOf(UseCase<?, ?> useCase) {
        return commandTypeResolver.resolveFor(useCase);
    }

    @Override public String effectiveNameOf(UseCase<?, ?> uc) {
        return simpleName(uc.getClass());
    }

    @Override public String baseNameOf(UseCase<?, ?> uc) {
        return simpleName(unwrapBase(uc).getClass());
    }

    /* ===== helpers ===== */

    private List<UseCase<?, ?>> selectOutermostUseCases(List<UseCase<?, ?>> useCases) {
        Set<UseCase<?, ?>> delegates = useCases.stream()
                .collect(() -> Collections.newSetFromMap(new IdentityHashMap<UseCase<?, ?>, Boolean>()),
                        (set, uc) -> addDelegatesRecursively(uc, set),
                        Set::addAll);
        return useCases.stream()
                .filter(java.util.function.Predicate.not(delegates::contains))
                .toList();
    }

    private void addDelegatesRecursively(UseCase<?, ?> uc, Set<UseCase<?, ?>> dst) {
        UseCase<?, ?> current = uc;
        while (current instanceof BaseUseCaseDecorator<?, ?> deco) {
            UseCase<?, ?> next = deco.getDelegate();
            if (next == null) break;
            dst.add(next);
            current = next;
        }
    }

    private UseCase<?, ?> unwrapBase(UseCase<?, ?> uc) {
        UseCase<?, ?> current = uc;
        while (current instanceof BaseUseCaseDecorator<?, ?> deco) {
            UseCase<?, ?> next = deco.getDelegate();
            if (next == null) break;
            current = next;
        }
        return current;
    }

    private String simpleName(Class<?> c) {
        return effectiveClass(c).getSimpleName();
    }

    private Class<?> effectiveClass(Class<?> k) {
        return (k.getName().contains("$$") && k.getSuperclass() != null) ? k.getSuperclass() : k;
    }
}
