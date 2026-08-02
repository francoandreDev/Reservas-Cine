package com.frnco.reservas.application.usecase;

import com.frnco.reservas.application.event.DomainEventPublisher;
import com.frnco.reservas.domain.event.ReservationPaid;
import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import java.util.Objects;

public final class RegisterPaymentResultUseCase {

	private final ScreeningReservationStore store;
	private final DomainEventPublisher events;

	public RegisterPaymentResultUseCase(ScreeningReservationStore store) {
		this(store, new DomainEventPublisher(java.util.List.of()));
	}

	public RegisterPaymentResultUseCase(ScreeningReservationStore store, DomainEventPublisher events) {
		this.store = Objects.requireNonNull(store, "Screening reservation store is required");
		this.events = Objects.requireNonNull(events, "Domain event publisher is required");
	}

	public Reservation execute(RegisterPaymentResultCommand command) {
		Objects.requireNonNull(command, "Payment command is required");
		Reservation reservation = store.findReservation(command.reservationId())
				.orElseThrow(() -> new DomainRuleViolation("Reservation was not found"));
		if (command.result() == PaymentResult.SUCCESS) {
			reservation.confirmPaymentAt(command.occurredAt());
			store.markReservationPaid(reservation);
			events.publish(new ReservationPaid(reservation.id(), command.occurredAt()));
			return reservation;
		}
		reservation.markPaymentFailed();
		store.markPaymentFailedAndReleaseSeats(reservation);
		return reservation;
	}
}
