package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.Screening;
import java.util.Objects;
import java.util.function.Supplier;

public final class PersistentRequestReservationUseCase {

	private final ScreeningReservationStore store;
	private final Supplier<ReservationId> reservationIds;

	public PersistentRequestReservationUseCase(ScreeningReservationStore store, Supplier<ReservationId> reservationIds) {
		this.store = Objects.requireNonNull(store, "Screening reservation store is required");
		this.reservationIds = Objects.requireNonNull(reservationIds, "Reservation id supplier is required");
	}

	public Reservation execute(RequestReservationByIdCommand command) {
		Objects.requireNonNull(command, "Reservation command is required");
		Screening screening = store.findScreening(command.screeningId())
				.orElseThrow(() -> new DomainRuleViolation("Screening was not found"));
		Reservation reservation = screening.reserveSeats(reservationIds.get(), command.customer(), command.seats());
		store.appendReservation(reservation);
		return reservation;
	}
}
