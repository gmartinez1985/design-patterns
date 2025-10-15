package com.germarna.patterns.command.hexagonalddd.adapter.in.usecase.interceptor.savereservation;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationUseCase;
import com.germarna.patterns.command.hexagonalddd.shared.kernel.decorator.BaseUseCaseDecorator;

import java.util.UUID;

public abstract class BaseCreateReservationUseCaseInterceptor extends BaseUseCaseDecorator<CreateReservationCommand, UUID> implements CreateReservationUseCase {

    protected BaseCreateReservationUseCaseInterceptor(CreateReservationUseCase delegate) {
        super(delegate);
    }
}
