package com.frnco.reservas.domain.model;

import java.util.Objects;
import java.util.UUID;

public record CustomerId(UUID value) {

	public CustomerId {
		Objects.requireNonNull(value, "Customer id is required");
	}

	public static CustomerId newId() {
		return new CustomerId(UUID.randomUUID());
	}
}
