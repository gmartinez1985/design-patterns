package com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.UseCase;

import java.util.UUID;

public interface CreateReservationUseCase extends UseCase<CreateReservationCommand, UUID> {
    UUID handle(CreateReservationCommand command);
}
