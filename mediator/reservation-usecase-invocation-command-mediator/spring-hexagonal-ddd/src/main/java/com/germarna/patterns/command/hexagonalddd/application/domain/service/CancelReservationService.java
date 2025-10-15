package com.germarna.patterns.command.hexagonalddd.application.domain.service;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationUseCase;

import java.util.UUID;

public class CancelReservationService implements CancelReservationUseCase {

    @Override
    public Void handle(CancelReservationCommand command) {
        UUID reservationId = command.reservationId();
        System.out.println("↩️  Reservation CANCELLED: " + reservationId);
        return null;
    }

    @Override
    public String toString() {
        return "{reservationId=" + "handled by CancelReservationService" + "}";
    }
}
