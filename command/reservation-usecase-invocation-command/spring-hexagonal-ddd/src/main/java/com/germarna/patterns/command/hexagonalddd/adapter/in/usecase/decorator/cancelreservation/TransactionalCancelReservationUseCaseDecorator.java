package com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.decorator.cancelreservation;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationUseCase;
import org.springframework.transaction.annotation.Transactional;

public class TransactionalCancelReservationUseCaseDecorator extends BaseCancelReservationUseCaseDecorator {

    public TransactionalCancelReservationUseCaseDecorator(CancelReservationUseCase delegate) {
        super(delegate);
    }

    @Override
    @Transactional
    public Void handle(CancelReservationCommand command) {
        return super.delegate.handle(command);
    }
}
