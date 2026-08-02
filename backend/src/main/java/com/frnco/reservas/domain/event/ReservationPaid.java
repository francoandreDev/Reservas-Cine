package com.frnco.reservas.domain.event;

import com.frnco.reservas.domain.model.ReservationId;
import java.time.OffsetDateTime;
import java.util.Objects;

public record ReservationPaid(ReservationId reservationId, OffsetDateTime occurredAt) implements DomainEvent {

	public ReservationPaid {
		Objects.requireNonNull(reservationId, "Reservation id is required");
		Objects.requireNonNull(occurredAt, "Occurrence time is required");
	}
}
