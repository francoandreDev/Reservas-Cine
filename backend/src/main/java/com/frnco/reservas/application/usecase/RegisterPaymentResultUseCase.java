package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import java.util.Objects;

public final class RegisterPaymentResultUseCase {

	private final ScreeningReservationStore store;

	public RegisterPaymentResultUseCase(ScreeningReservationStore store) {
		this.store = Objects.requireNonNull(store, "Screening reservation store is required");
	}

	public Reservation execute(RegisterPaymentResultCommand command) {
		Objects.requireNonNull(command, "Payment command is required");
		Reservation reservation = store.findReservation(command.reservationId())
				.orElseThrow(() -> new DomainRuleViolation("Reservation was not found"));
		if (command.result() == PaymentResult.SUCCESS) {
			reservation.confirmPaymentAt(command.occurredAt());
			store.markReservationPaid(reservation);
			return reservation;
		}
		reservation.markPaymentFailed();
		store.markPaymentFailedAndReleaseSeats(reservation);
		return reservation;
	}
}
