package com.frnco.reservas.domain.event;

import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.SeatCode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

public record ReservationRequested(
		ReservationId reservationId,
		ScreeningId screeningId,
		CustomerId customerId,
		List<SeatCode> seats,
		OffsetDateTime occurredAt) implements DomainEvent {

	public ReservationRequested {
		Objects.requireNonNull(reservationId, "Reservation id is required");
		Objects.requireNonNull(screeningId, "Screening id is required");
		Objects.requireNonNull(customerId, "Customer id is required");
		seats = List.copyOf(Objects.requireNonNull(seats, "Seats are required"));
		Objects.requireNonNull(occurredAt, "Occurrence time is required");
	}
}
