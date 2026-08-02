package com.frnco.reservas.application.usecase;

import com.frnco.reservas.application.event.DomainEventPublisher;
import com.frnco.reservas.domain.event.ReservationRequested;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ReservationPolicies;
import com.frnco.reservas.domain.model.ReservationPolicy;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class RequestReservationUseCase {

	private final Supplier<ReservationId> reservationIds;
	private final Supplier<OffsetDateTime> expirationTimes;
	private final ReservationPolicy reservationPolicy;
	private final DomainEventPublisher events;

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
		this(reservationIds, expirationTimes, reservationPolicy, new DomainEventPublisher(List.of()));
	}

	public RequestReservationUseCase(
			Supplier<ReservationId> reservationIds,
			Supplier<OffsetDateTime> expirationTimes,
			ReservationPolicy reservationPolicy,
			DomainEventPublisher events) {
		this.reservationIds = Objects.requireNonNull(reservationIds, "Reservation id supplier is required");
		this.expirationTimes = Objects.requireNonNull(expirationTimes, "Expiration time supplier is required");
		this.reservationPolicy = Objects.requireNonNull(reservationPolicy, "Reservation policy is required");
		this.events = Objects.requireNonNull(events, "Domain event publisher is required");
	}

	public Reservation execute(RequestReservationCommand command) {
		Objects.requireNonNull(command, "Reservation command is required");
		Reservation reservation = command.screening().reserveSeats(
				reservationIds.get(),
				command.customer(),
				command.seats(),
				expirationTimes.get(),
				reservationPolicy);
		events.publish(new ReservationRequested(
				reservation.id(),
				reservation.screeningId(),
				reservation.customerId(),
				reservation.seats(),
				OffsetDateTime.now()));
		return reservation;
	}
}
