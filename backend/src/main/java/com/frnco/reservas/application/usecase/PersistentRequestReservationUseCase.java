package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ReservationPolicies;
import com.frnco.reservas.domain.model.ReservationPolicy;
import com.frnco.reservas.domain.model.Screening;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.function.Supplier;

public final class PersistentRequestReservationUseCase {

	private final ScreeningReservationStore store;
	private final Supplier<ReservationId> reservationIds;
	private final Supplier<OffsetDateTime> expirationTimes;
	private final ReservationPolicy reservationPolicy;

	public PersistentRequestReservationUseCase(ScreeningReservationStore store, Supplier<ReservationId> reservationIds) {
		this(store, reservationIds, () -> OffsetDateTime.now().plusMinutes(15), ReservationPolicies.none());
	}

	public PersistentRequestReservationUseCase(
			ScreeningReservationStore store,
			Supplier<ReservationId> reservationIds,
			Supplier<OffsetDateTime> expirationTimes) {
		this(store, reservationIds, expirationTimes, ReservationPolicies.none());
	}

	public PersistentRequestReservationUseCase(
			ScreeningReservationStore store,
			Supplier<ReservationId> reservationIds,
			Supplier<OffsetDateTime> expirationTimes,
			ReservationPolicy reservationPolicy) {
		this.store = Objects.requireNonNull(store, "Screening reservation store is required");
		this.reservationIds = Objects.requireNonNull(reservationIds, "Reservation id supplier is required");
		this.expirationTimes = Objects.requireNonNull(expirationTimes, "Expiration time supplier is required");
		this.reservationPolicy = Objects.requireNonNull(reservationPolicy, "Reservation policy is required");
	}

	public Reservation execute(RequestReservationByIdCommand command) {
		Objects.requireNonNull(command, "Reservation command is required");
		Screening screening = store.findScreening(command.screeningId())
				.orElseThrow(() -> new DomainRuleViolation("Screening was not found"));
		Reservation reservation = screening.reserveSeats(
				reservationIds.get(),
				command.customer(),
				command.seats(),
				expirationTimes.get(),
				reservationPolicy);
		store.appendReservation(reservation);
		return reservation;
	}
}
