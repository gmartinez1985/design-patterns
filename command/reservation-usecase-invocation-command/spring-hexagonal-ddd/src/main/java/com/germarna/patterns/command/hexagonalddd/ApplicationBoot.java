package com.germarna.patterns.command.hexagonalddd;

import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.cancelreservation.CancelReservationUseCase;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationCommand;
import com.germarna.patterns.command.hexagonalddd.application.port.in.usecase.createreservation.CreateReservationUseCase;
import com.germarna.patterns.command.hexagonalddd.shared.bus.api.CommandBus;
import com.germarna.patterns.command.hexagonalddd.shared.bus.audit.service.CommandHistoryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.UUID;

@SpringBootApplication
public class ApplicationBoot {

	public static void main(String[] args) {
		SpringApplication.run(ApplicationBoot.class, args);
	}

	@Bean
	@ConditionalOnProperty(name = "app.startup-runner.enabled", havingValue = "true", matchIfMissing = false)
	CommandLineRunner startupRunner(CommandBus commandBus, CreateReservationUseCase createReservationUseCase, CancelReservationUseCase cancelReservationUseCase, CommandHistoryService commandHistoryService) {
		return args -> {
			final UUID roomId = UUID.randomUUID();
			final UUID guestId = UUID.randomUUID();
			final Date checkIn = new Date();
			final Date checkOut = new Date(checkIn.getTime() + 2 * 24 * 60 * 60 * 1000);

            UUID reservationId = commandBus.dispatch(new CreateReservationCommand(roomId, guestId, checkIn, checkOut));
            commandBus.dispatch(new CancelReservationCommand(reservationId));

            System.out.println("\n=== HISTORY ===");
            commandHistoryService.snapshot().forEach(System.out::println);
		};
	}
}
