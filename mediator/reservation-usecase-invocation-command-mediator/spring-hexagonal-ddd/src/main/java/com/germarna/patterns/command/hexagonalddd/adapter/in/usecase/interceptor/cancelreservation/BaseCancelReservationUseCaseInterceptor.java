package com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.interceptor.cancelreservation;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationUseCase;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.decorator.BaseUseCaseDecorator;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

public abstract class BaseCancelReservationUseCaseInterceptor extends BaseUseCaseDecorator<CancelReservationCommand, Void> implements CancelReservationUseCase {

    protected BaseCancelReservationUseCaseInterceptor(UseCase<CancelReservationCommand, Void> delegate) {
        super(delegate);
    }
}
