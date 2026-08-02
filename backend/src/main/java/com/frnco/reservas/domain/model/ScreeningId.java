package com.frnco.reservas.domain.model;

import java.util.Objects;
import java.util.UUID;

public record ScreeningId(UUID value) {

	public ScreeningId {
		Objects.requireNonNull(value, "Screening id is required");
	}

	public static ScreeningId newId() {
		return new ScreeningId(UUID.randomUUID());
	}
}
