package com.frnco.reservas.domain.model;

import java.util.Objects;

public final class Customer {

	private final CustomerId id;
	private final String name;

	public Customer(CustomerId id, String name) {
		this.id = Objects.requireNonNull(id, "Customer id is required");
		Objects.requireNonNull(name, "Customer name is required");
		if (name.isBlank()) {
			throw new IllegalArgumentException("Customer name cannot be blank");
		}
		this.name = name.trim();
	}

	public CustomerId id() {
		return id;
	}

	public String name() {
		return name;
	}
}
