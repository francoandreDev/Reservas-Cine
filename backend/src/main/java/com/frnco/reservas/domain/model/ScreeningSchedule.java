package com.frnco.reservas.domain.model;

import java.time.OffsetDateTime;
import java.util.Objects;

public record ScreeningSchedule(OffsetDateTime startsAt, OffsetDateTime endsAt) {

	public ScreeningSchedule {
		Objects.requireNonNull(startsAt, "Screening start is required");
		Objects.requireNonNull(endsAt, "Screening end is required");
		if (!endsAt.isAfter(startsAt)) {
			throw new DomainRuleViolation("Screening end must be after start");
		}
	}
}
