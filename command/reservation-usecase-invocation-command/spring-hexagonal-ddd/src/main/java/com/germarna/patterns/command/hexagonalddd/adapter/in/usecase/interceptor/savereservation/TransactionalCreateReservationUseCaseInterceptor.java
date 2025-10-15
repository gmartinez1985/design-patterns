package com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.interceptor.savereservation;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationUseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class TransactionalCreateReservationUseCaseInterceptor extends BaseCreateReservationUseCaseInterceptor {

    public TransactionalCreateReservationUseCaseInterceptor(CreateReservationUseCase delegate) {
        super(delegate);
    }

    @Override
    @Transactional
    public UUID handle(CreateReservationCommand command) {
        return super.delegate.handle(command);
    }
}
