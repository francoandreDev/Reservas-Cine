package com.frnco.reservas.domain.model;

import java.util.Locale;
import java.util.Objects;

public record SeatCode(String value) {

	public SeatCode {
		Objects.requireNonNull(value, "Seat code is required");
		if (value.isBlank()) {
			throw new IllegalArgumentException("Seat code cannot be blank");
		}
		value = value.trim().toUpperCase(Locale.ROOT);
	}
}
