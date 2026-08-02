package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReservationCancellationTest {

	@Test
	void cancelsHeldReservation() {
		Reservation reservation = heldReservation();

		reservation.cancel();

		assertThat(reservation.status()).isEqualTo(ReservationStatus.CANCELLED);
	}

	@Test
	void cancelsPaidReservation() {
		Reservation reservation = heldReservation();
		reservation.confirmPaymentAt(OffsetDateTime.parse("2026-08-03T18:10:00-05:00"));

		reservation.cancel();

		assertThat(reservation.status()).isEqualTo(ReservationStatus.CANCELLED);
	}

	@Test
	void rejectsCancellationForFailedPayment() {
		Reservation reservation = heldReservation();
		reservation.markPaymentFailed();

		assertThatThrownBy(reservation::cancel)
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Only held or paid reservations can be cancelled");
	}

	private Reservation heldReservation() {
		return Reservation.restore(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(new SeatCode("A1")),
				OffsetDateTime.parse("2026-08-03T18:15:00-05:00"));
	}
}
