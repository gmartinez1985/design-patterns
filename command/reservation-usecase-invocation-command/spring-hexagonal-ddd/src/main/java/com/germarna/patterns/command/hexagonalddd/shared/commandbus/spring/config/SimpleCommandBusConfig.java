package com.germarna.patterns.command.hexagonalddd.shared.commandbus.spring.config;

import com.germarna.patterns.command.hexagonalddd.shared.commandbus.runtime.SimpleCommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.interceptor.LoggingCommandBusInterceptor;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.interceptor.TimingCommandBusInterceptor;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.api.CommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.commandtype.CommandTypeResolver;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.commandtype.JdkCommandTypeResolver;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry.SimpleUseCaseRegistry;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry.UseCaseRegistry;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.registry.interceptors.LoggingUseCaseRegistryInterceptor;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.usecaseresolver.SimpleUseCaseResolver;
import com.germarna.patterns.command.hexagonalddd.shared.commandbus.usecaseresolver.UseCaseResolver;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import java.time.Clock;
import java.util.List;

@Configuration
public class SimpleCommandBusConfig {

    @Bean
    public Clock clock() { return Clock.systemDefaultZone(); }

    // --- Estrategia de resolución del tipo de Command ---
    @Bean
    public CommandTypeResolver commandTypeResolver() {
        return new JdkCommandTypeResolver();
    }

    // --- Registry (core + logging por delegación) ---
    @Bean
    public UseCaseRegistry useCaseRegistry(CommandTypeResolver resolver,
                                           List<UseCase<?, ?>> useCases) {
        UseCaseRegistry core = new SimpleUseCaseRegistry(List.of(), resolver); // vacío
        UseCaseRegistry logging = new LoggingUseCaseRegistryInterceptor(core);
        logging.registerAll(useCases); // ahora sí: registra y loguea
        return logging;
    }

    // --- Resolver basado en el Registry ---
    @Bean
    public UseCaseResolver useCaseResolver(UseCaseRegistry registry) {
        return new SimpleUseCaseResolver(registry);
    }

    // --- Cadena de CommandBus: core -> timing -> logging ---
    @Bean(name = "coreCommandBus")
    public CommandBus coreCommandBus(UseCaseResolver resolver) {
        return new SimpleCommandBus(resolver);
    }

    @Bean(name = "timedCommandBus")
    public CommandBus timedCommandBus(@Qualifier("coreCommandBus") CommandBus core, Clock clock) {
        return new TimingCommandBusInterceptor(core, clock);
    }

    @Bean
    @Primary
    public CommandBus commandBus(@Qualifier("timedCommandBus") CommandBus timed,
                                 UseCaseResolver resolver,
                                 UseCaseRegistry registry) {
        return new LoggingCommandBusInterceptor(timed, resolver, registry);
    }
}
