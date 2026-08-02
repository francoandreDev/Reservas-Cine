package com.frnco.reservas.domain.model;

import java.util.Objects;
import java.util.UUID;

public record AuditoriumId(UUID value) {

	public AuditoriumId {
		Objects.requireNonNull(value, "Auditorium id is required");
	}

	public static AuditoriumId newId() {
		return new AuditoriumId(UUID.randomUUID());
	}
}
