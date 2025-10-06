// src/main/java/com/germarna/patterns/command/hexagonalddd/shared/config/bus/CommandBusConfig.java
package com.germarna.patterns.command.hexagonalddd.shared.config.bus;

import com.germarna.patterns.command.hexagonalddd.shared.bus.adapter.in.SmartCommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.bus.api.CommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.service.CommandHistoryService;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.spi.CommandAuditRepositoryPort;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.UseCaseRegistry;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.describe.CommandIntrospector;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.describe.DefaultCommandIntrospector;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.duplicate.DuplicateRegistrationPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.duplicate.IgnoreDuplicateRegistrationPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.internal.UseCaseResolver;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging.DefaultUseCaseRegistryLogger;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.logging.UseCaseRegistryLogger;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.ordering.DefaultHandlerOrderingPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.ordering.HandlerOrderingPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.resolve.CommandTypeResolver;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.resolve.JdkCommandTypeResolver;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.selection.FirstRegisteredSelectionPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.selection.HandlerSelectionPolicy;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.telemetry.CommandTelemetry;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.telemetry.DefaultCommandTelemetry;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.unwrap.DefaultUseCaseUnwrapper;
import com.germarna.patterns.command.hexagonalddd.shared.bus.core.unwrap.UseCaseUnwrapper;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

@Configuration
public class CommandBusConfig {

    /* ==== Colaboradores del registry ==== */

    @Bean
    public CommandTypeResolver commandTypeResolver() {
        return new JdkCommandTypeResolver();
    }

    @Bean
    public HandlerOrderingPolicy handlerOrderingPolicy() {
        return new DefaultHandlerOrderingPolicy();
    }

    @Bean
    public UseCaseUnwrapper useCaseUnwrapper() {
        // Implementa unwrap(...) y retainOutermost(...) para registrar solo el decorador más externo
        return new DefaultUseCaseUnwrapper();
    }

    @Bean
    public UseCaseRegistryLogger useCaseRegistryLogger() {
        return new DefaultUseCaseRegistryLogger();
    }

    @Bean
    public HandlerSelectionPolicy handlerSelectionPolicy() {
        return new FirstRegisteredSelectionPolicy();
    }

    @Bean
    public DuplicateRegistrationPolicy duplicateRegistrationPolicy() {
        return new IgnoreDuplicateRegistrationPolicy();
    }

    /* ==== Registry (también actúa como UseCaseResolver) ==== */
    @Bean
    public UseCaseRegistry useCaseRegistry(CommandTypeResolver typeResolver,
                                           HandlerOrderingPolicy orderingPolicy,
                                           UseCaseUnwrapper unwrapper,
                                           UseCaseRegistryLogger registryLogger,
                                           HandlerSelectionPolicy selectionPolicy,
                                           DuplicateRegistrationPolicy duplicatePolicy,
                                           List<UseCase<?, ?>> useCases) {
        Objects.requireNonNull(useCases, "useCases");
        return new UseCaseRegistry(
                typeResolver,
                orderingPolicy,
                unwrapper,
                registryLogger,
                selectionPolicy,
                duplicatePolicy,
                useCases
        );
    }

    /* ==== Introspector & Telemetry ==== */

    @Bean
    public CommandIntrospector commandIntrospector() {
        return new DefaultCommandIntrospector();
    }

    @Bean
    public Logger smartCommandBusLogger() {
        // Conserva la categoría de SmartCommandBus para mantener el formato del log
        return LoggerFactory.getLogger(SmartCommandBus.class);
    }

    @Bean
    @ConditionalOnMissingBean
    public CommandHistoryService commandHistoryService() {
        return new CommandHistoryService();
    }

    @Bean
    public CommandTelemetry commandTelemetry(CommandHistoryService history,
                                             CommandAuditRepositoryPort repository,
                                             Logger smartCommandBusLogger) {
        return new DefaultCommandTelemetry(history, repository, smartCommandBusLogger);
    }

    /* ==== Reloj ==== */

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    /* ==== CommandBus ==== */

    @Bean
    public CommandBus commandBus(UseCaseResolver resolver,            // UseCaseRegistry se inyecta aquí
                                 CommandTelemetry telemetry,
                                 CommandIntrospector introspector,
                                 Clock clock) {
        return new SmartCommandBus(resolver, telemetry, introspector, clock);
    }
}
