package com.germarna.patterns.command.hexagonalddd.config.usecase;

import com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.interceptor.cancelreservation.TransactionalCancelReservationUseCaseInterceptor;
import com.germarna.patterns.command.hexagonalddd.application.domain.service.CancelReservationService;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@RequiredArgsConstructor
public class CancelReservationUseCaseConfig {
    @Bean
    public CancelReservationUseCase coreCancelReservationUseCase() {
        return new CancelReservationService();
    }

    @Bean
    @Primary
    public CancelReservationUseCase transactionalCancelReservationUseCase(
            @Qualifier("coreCancelReservationUseCase") CancelReservationUseCase core) {
        return new TransactionalCancelReservationUseCaseInterceptor(core);
    }
}
