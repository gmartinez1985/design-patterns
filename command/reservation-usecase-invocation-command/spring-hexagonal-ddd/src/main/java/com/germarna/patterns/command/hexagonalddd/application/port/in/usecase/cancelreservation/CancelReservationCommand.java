package com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation;

import com.germarna.patterns.command.hexagonalddd.shared.kernel.api.Command;

import java.util.UUID;

public record CancelReservationCommand(UUID reservationId) implements Command { }
