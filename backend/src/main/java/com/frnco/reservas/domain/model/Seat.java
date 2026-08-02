package com.frnco.reservas.domain.model;

import java.util.Objects;

public final class Seat {

	private final SeatCode code;

	public Seat(SeatCode code) {
		this.code = Objects.requireNonNull(code, "Seat code is required");
	}

	public SeatCode code() {
		return code;
	}

	public boolean hasCode(SeatCode expectedCode) {
		return code.equals(expectedCode);
	}
}
