package com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.decorator.cancelreservation;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationUseCase;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.decorator.BaseUseCaseDecorator;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

public abstract class BaseCancelReservationUseCaseDecorator extends BaseUseCaseDecorator<CancelReservationCommand, Void> implements CancelReservationUseCase {

    protected BaseCancelReservationUseCaseDecorator(UseCase<CancelReservationCommand, Void> delegate) {
        super(delegate);
    }
}
