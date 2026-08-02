package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TemporaryReservationTest {

	@Test
	void detectsExpiredReservation() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-08-03T18:15:00-05:00");
		Reservation reservation = Reservation.restore(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(new SeatCode("A1")),
				expiresAt);

		assertThat(reservation.isExpiredAt(expiresAt)).isTrue();
		assertThat(reservation.isExpiredAt(expiresAt.plusSeconds(1))).isTrue();
		assertThat(reservation.isExpiredAt(expiresAt.minusSeconds(1))).isFalse();
	}
}
