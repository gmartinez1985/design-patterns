package com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

public interface CancelReservationUseCase extends UseCase<CancelReservationCommand, Void> {
    Void handle(CancelReservationCommand command);
}

