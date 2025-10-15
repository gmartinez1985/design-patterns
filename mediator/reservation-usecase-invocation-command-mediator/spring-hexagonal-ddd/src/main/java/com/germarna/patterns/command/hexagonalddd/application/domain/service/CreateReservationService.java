package com.germarna.patterns.command.hexagonalddd.application.domain.service;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationUseCase;
import com.germarna.patterns.command.hexagonalddd.application.domain.model.Reservation;

import java.util.UUID;

public class CreateReservationService implements CreateReservationUseCase {

    @Override
    public UUID handle(CreateReservationCommand command) {
        final Reservation reservation = new Reservation(
                UUID.randomUUID(),
                command.roomId(),
                command.guestId(),
                command.checkIn(),
                command.checkOut()
        );

        System.out.println("\t✅ Reservation created with ID: " + reservation.getReservationId());

        return reservation.getReservationId();
    }
}
