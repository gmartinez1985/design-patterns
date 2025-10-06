package com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;

import java.util.Date;
import java.util.UUID;

public record CreateReservationCommand(
        UUID roomId,
        UUID guestId,
        Date checkIn,
        Date checkOut
) implements Command { }
