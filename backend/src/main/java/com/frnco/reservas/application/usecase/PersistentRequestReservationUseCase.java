package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.Screening;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.function.Supplier;

public final class PersistentRequestReservationUseCase {

	private final ScreeningReservationStore store;
	private final Supplier<ReservationId> reservationIds;
	private final Supplier<OffsetDateTime> expirationTimes;

	public PersistentRequestReservationUseCase(ScreeningReservationStore store, Supplier<ReservationId> reservationIds) {
		this(store, reservationIds, () -> OffsetDateTime.now().plusMinutes(15));
	}

	public PersistentRequestReservationUseCase(
			ScreeningReservationStore store,
			Supplier<ReservationId> reservationIds,
			Supplier<OffsetDateTime> expirationTimes) {
		this.store = Objects.requireNonNull(store, "Screening reservation store is required");
		this.reservationIds = Objects.requireNonNull(reservationIds, "Reservation id supplier is required");
		this.expirationTimes = Objects.requireNonNull(expirationTimes, "Expiration time supplier is required");
	}

	public Reservation execute(RequestReservationByIdCommand command) {
		Objects.requireNonNull(command, "Reservation command is required");
		Screening screening = store.findScreening(command.screeningId())
				.orElseThrow(() -> new DomainRuleViolation("Screening was not found"));
		Reservation reservation = screening.reserveSeats(
				reservationIds.get(),
				command.customer(),
				command.seats(),
				expirationTimes.get());
		store.appendReservation(reservation);
		return reservation;
	}
}
