package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.ReservationId;
import java.time.OffsetDateTime;
import java.util.Objects;

public record RegisterPaymentResultCommand(
		ReservationId reservationId,
		PaymentResult result,
		OffsetDateTime occurredAt) {

	public RegisterPaymentResultCommand {
		Objects.requireNonNull(reservationId, "Reservation id is required");
		Objects.requireNonNull(result, "Payment result is required");
		Objects.requireNonNull(occurredAt, "Payment time is required");
	}
}
