package com.frnco.reservas.application.usecase;

import java.time.OffsetDateTime;
import java.util.Objects;

public final class ReleaseExpiredReservationsUseCase {

	private final ScreeningReservationStore store;

	public ReleaseExpiredReservationsUseCase(ScreeningReservationStore store) {
		this.store = Objects.requireNonNull(store, "Screening reservation store is required");
	}

	public int execute(OffsetDateTime now) {
		Objects.requireNonNull(now, "Current time is required");
		return store.releaseExpiredReservations(now);
	}
}
