package com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.decorator.savereservation;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationUseCase;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class TransactionalCreateReservationUseCaseDecorator extends BaseCreateReservationUseCaseDecorator {

    public TransactionalCreateReservationUseCaseDecorator(CreateReservationUseCase delegate) {
        super(delegate);
    }

    @Override
    @Transactional
    public UUID handle(CreateReservationCommand command) {
        return super.delegate.handle(command);
    }
}
