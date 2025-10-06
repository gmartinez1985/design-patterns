package com.germarna.patterns.command.hexagonalddd.shared.bus.core;

import com.germarna.patterns.command.hexagonalddd.shared.bus.core.duplicate.DuplicateRegistrationPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.duplicate.IgnoreDuplicateRegistrationPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.internal.UseCaseRegistrar;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.internal.UseCaseResolver;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging.DefaultUseCaseRegistryLogger;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging.UseCaseRegistryLogger;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.ordering.DefaultHandlerOrderingPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.ordering.HandlerOrderingPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.resolve.CommandTypeResolver;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.resolve.JdkCommandTypeResolver;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.selection.FirstRegisteredSelectionPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.selection.HandlerSelectionPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.unwrap.DefaultUseCaseUnwrapper;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.unwrap.UseCaseUnwrapper;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

@Slf4j
public final class UseCaseRegistry implements UseCaseResolver, UseCaseRegistrar {

    private final Map<Class<?>, List<UseCase<?, ?>>> useCaseRegistry = new ConcurrentHashMap<>();

    private final CommandTypeResolver typeResolver;
    private final HandlerOrderingPolicy orderingPolicy;
    private final UseCaseUnwrapper unwrapper;
    private final UseCaseRegistryLogger registryLogger;
    private final HandlerSelectionPolicy selectionPolicy;
    private final DuplicateRegistrationPolicy duplicatePolicy; // << NUEVO

    /** Ctor por defecto. */
    public UseCaseRegistry(List<UseCase<?, ?>> useCases) {
        this(new JdkCommandTypeResolver(),
                new DefaultHandlerOrderingPolicy(),
                new DefaultUseCaseUnwrapper(),
                new DefaultUseCaseRegistryLogger(),
                new FirstRegisteredSelectionPolicy(),
                new IgnoreDuplicateRegistrationPolicy(),   // << NUEVO
                useCases);
    }

    /** Ctor inyectable (tests/estrategias). */
    public UseCaseRegistry(CommandTypeResolver typeResolver,
                           HandlerOrderingPolicy orderingPolicy,
                           UseCaseUnwrapper unwrapper,
                           UseCaseRegistryLogger registryLogger,
                           HandlerSelectionPolicy selectionPolicy,
                           DuplicateRegistrationPolicy duplicatePolicy,   // << NUEVO
                           List<UseCase<?, ?>> useCases) {
        this.typeResolver    = Objects.requireNonNull(typeResolver, "typeResolver");
        this.orderingPolicy  = Objects.requireNonNull(orderingPolicy, "orderingPolicy");
        this.unwrapper       = Objects.requireNonNull(unwrapper, "unwrapper");
        this.registryLogger  = Objects.requireNonNull(registryLogger, "registryLogger");
        this.selectionPolicy = Objects.requireNonNull(selectionPolicy, "selectionPolicy");
        this.duplicatePolicy = Objects.requireNonNull(duplicatePolicy, "duplicatePolicy");
        registerAllUseCases(useCases);
    }

    @Override
    public void registerAllUseCases(List<UseCase<?, ?>> useCases) {
        Objects.requireNonNull(useCases, "useCases");
        // Registrar únicamente los outermost (un decorador por cadena, o el service si no hay decoradores)
        for (UseCase<?, ?> uc : unwrapper.retainOutermost(useCases)) {
            registerOneUseCase(uc);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <C extends Command, R> UseCase<C, R> resolve(C command) {
        Objects.requireNonNull(command, "command");
        final Class<?> cmdClass = command.getClass();

        for (Class<?> key : orderingPolicy.orderKeysFor(cmdClass, useCaseRegistry.keySet())) {
            List<UseCase<?, ?>> handlers = useCaseRegistry.get(key);
            if (handlers != null && !handlers.isEmpty()) {
                return (UseCase<C, R>) selectionPolicy.select(handlers);
            }
        }
        throw new IllegalStateException("No handler registered for command type " + cmdClass.getName());
    }

    @Override
    @SuppressWarnings("unchecked")
    public <C extends Command, R> List<UseCase<C, R>> resolveAll(C command) {
        Objects.requireNonNull(command, "command");
        final Class<?> cmdClass = command.getClass();

        List<UseCase<C, R>> out = new ArrayList<>();
        for (Class<?> key : orderingPolicy.orderKeysFor(cmdClass, useCaseRegistry.keySet())) {
            List<UseCase<?, ?>> handlers = useCaseRegistry.get(key);
            if (handlers != null && !handlers.isEmpty()) {
                for (UseCase<?, ?> uc : handlers) out.add((UseCase<C, R>) uc);
                if (key.equals(cmdClass)) break; // exactos primero: compat
            }
        }
        if (out.isEmpty()) throw new IllegalStateException("No handler registered for command type " + cmdClass.getName());
        return List.copyOf(out);
    }

    /* ---------------- internals ---------------- */

    private void registerOneUseCase(UseCase<?, ?> useCase) {
        final Class<?> cmdType = this.typeResolver.resolveFor(useCase);

        final List<UseCase<?, ?>> list = useCaseRegistry.computeIfAbsent(cmdType, k -> new CopyOnWriteArrayList<>());
        if (!list.contains(useCase)) {
            list.add(useCase);
            registryLogger.onRegister(cmdType, useCase, unwrapper.unwrap(useCase));
        } else {
            // << delegamos el comportamiento ante duplicado
            duplicatePolicy.handleDuplicate(cmdType, list, useCase, registryLogger);
        }
    }
}
