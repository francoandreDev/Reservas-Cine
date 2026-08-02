package com.frnco.reservas.domain.model;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;

public final class TestCinema {

	private TestCinema() {
	}

	public static OffsetDateTime expiresAt() {
		return OffsetDateTime.parse("2026-08-03T18:15:00-05:00");
	}

	public static Screening screeningWithSeats(String... seatCodes) {
		List<Seat> seats = Arrays.stream(seatCodes)
				.map(SeatCode::new)
				.map(Seat::new)
				.toList();
		return new Screening(
				ScreeningId.newId(),
				new MovieTitle("The Matrix"),
				new Auditorium(AuditoriumId.newId(), "Sala 1", seats),
				new ScreeningSchedule(
						OffsetDateTime.parse("2026-08-03T18:00:00-05:00"),
						OffsetDateTime.parse("2026-08-03T20:15:00-05:00")));
	}
}
