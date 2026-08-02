package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ReservationPolicies;
import com.frnco.reservas.domain.model.ReservationPolicy;
import java.time.OffsetDateTime;
import java.util.Objects;
import java.util.function.Supplier;

public final class RequestReservationUseCase {

	private final Supplier<ReservationId> reservationIds;
	private final Supplier<OffsetDateTime> expirationTimes;
	private final ReservationPolicy reservationPolicy;

	public RequestReservationUseCase(Supplier<ReservationId> reservationIds) {
		this(reservationIds, () -> OffsetDateTime.now().plusMinutes(15), ReservationPolicies.none());
	}

	public RequestReservationUseCase(Supplier<ReservationId> reservationIds, Supplier<OffsetDateTime> expirationTimes) {
		this(reservationIds, expirationTimes, ReservationPolicies.none());
	}

	public RequestReservationUseCase(
			Supplier<ReservationId> reservationIds,
			Supplier<OffsetDateTime> expirationTimes,
			ReservationPolicy reservationPolicy) {
		this.reservationIds = Objects.requireNonNull(reservationIds, "Reservation id supplier is required");
		this.expirationTimes = Objects.requireNonNull(expirationTimes, "Expiration time supplier is required");
		this.reservationPolicy = Objects.requireNonNull(reservationPolicy, "Reservation policy is required");
	}

	public Reservation execute(RequestReservationCommand command) {
		Objects.requireNonNull(command, "Reservation command is required");
		return command.screening().reserveSeats(
				reservationIds.get(),
				command.customer(),
				command.seats(),
				expirationTimes.get(),
				reservationPolicy);
	}
}
