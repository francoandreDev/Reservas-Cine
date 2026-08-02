package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import java.util.Objects;
import java.util.function.Supplier;

public final class RequestReservationUseCase {

	private final Supplier<ReservationId> reservationIds;

	public RequestReservationUseCase(Supplier<ReservationId> reservationIds) {
		this.reservationIds = Objects.requireNonNull(reservationIds, "Reservation id supplier is required");
	}

	public Reservation execute(RequestReservationCommand command) {
		Objects.requireNonNull(command, "Reservation command is required");
		return new Reservation(
				reservationIds.get(),
				command.screening().id(),
				command.customer().id(),
				command.seats());
	}
}
