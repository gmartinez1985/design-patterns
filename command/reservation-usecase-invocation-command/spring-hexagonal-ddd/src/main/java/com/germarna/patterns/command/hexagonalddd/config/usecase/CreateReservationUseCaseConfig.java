package com.germarna.patterns.command.hexagonalddd.config.usecase;

import com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.interceptor.savereservation.TransactionalCreateReservationUseCaseInterceptor;
import com.germarna.patterns.command.hexagonalddd.application.domain.service.CreateReservationService;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@RequiredArgsConstructor
public class CreateReservationUseCaseConfig {
    @Bean
    public CreateReservationUseCase coreSaveReservationUseCase() {
        return new CreateReservationService();
    }

    @Bean
    @Primary
    public CreateReservationUseCase transactionalSaveReservationUseCase(
            @Qualifier("coreSaveReservationUseCase") CreateReservationUseCase core) {
        return new TransactionalCreateReservationUseCaseInterceptor(core);
    }
}
