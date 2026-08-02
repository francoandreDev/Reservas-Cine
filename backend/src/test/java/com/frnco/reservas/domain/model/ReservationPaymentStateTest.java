package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReservationPaymentStateTest {

	@Test
	void confirmsHeldReservationBeforeExpiration() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-08-03T18:15:00-05:00");
		Reservation reservation = reservation(expiresAt);

		reservation.confirmPaymentAt(expiresAt.minusMinutes(1));

		assertThat(reservation.status()).isEqualTo(ReservationStatus.PAID);
		assertThat(reservation.isPaid()).isTrue();
	}

	@Test
	void rejectsPaymentAfterExpiration() {
		OffsetDateTime expiresAt = OffsetDateTime.parse("2026-08-03T18:15:00-05:00");
		Reservation reservation = reservation(expiresAt);

		assertThatThrownBy(() -> reservation.confirmPaymentAt(expiresAt))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Expired reservations cannot be paid");
		assertThat(reservation.status()).isEqualTo(ReservationStatus.HELD);
	}

	@Test
	void marksHeldReservationAsPaymentFailed() {
		Reservation reservation = reservation(OffsetDateTime.parse("2026-08-03T18:15:00-05:00"));

		reservation.markPaymentFailed();

		assertThat(reservation.status()).isEqualTo(ReservationStatus.PAYMENT_FAILED);
	}

	@Test
	void rejectsPaymentTransitionsFromNonHeldReservation() {
		Reservation reservation = reservation(OffsetDateTime.parse("2026-08-03T18:15:00-05:00"));
		reservation.confirmPaymentAt(OffsetDateTime.parse("2026-08-03T18:10:00-05:00"));

		assertThatThrownBy(reservation::markPaymentFailed)
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Only held reservations can fail payment");
	}

	private Reservation reservation(OffsetDateTime expiresAt) {
		return Reservation.restore(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(new SeatCode("A1")),
				expiresAt);
	}
}
