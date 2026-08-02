package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import java.util.Objects;

public final class CancelReservationUseCase {

	private final ScreeningReservationStore store;

	public CancelReservationUseCase(ScreeningReservationStore store) {
		this.store = Objects.requireNonNull(store, "Screening reservation store is required");
	}

	public Reservation execute(ReservationId reservationId) {
		Objects.requireNonNull(reservationId, "Reservation id is required");
		Reservation reservation = store.findReservation(reservationId)
				.orElseThrow(() -> new DomainRuleViolation("Reservation was not found"));
		reservation.cancel();
		store.markReservationCancelledAndReleaseSeats(reservation);
		return reservation;
	}
}
