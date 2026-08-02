package com.frnco.reservas.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ReservationId(UUID value) {

	public ReservationId {
		Objects.requireNonNull(value, "Reservation id is required");
	}

	public static ReservationId newId() {
		return new ReservationId(UUID.randomUUID());
	}
}
