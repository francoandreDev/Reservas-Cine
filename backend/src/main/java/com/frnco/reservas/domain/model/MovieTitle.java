package com.frnco.reservas.domain.model;

import java.util.Objects;

public record MovieTitle(String value) {

	public MovieTitle {
		Objects.requireNonNull(value, "Movie title is required");
		if (value.isBlank()) {
			throw new DomainRuleViolation("Movie title cannot be blank");
		}
		value = value.trim();
	}
}
