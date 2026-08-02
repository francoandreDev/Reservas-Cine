package com.frnco.reservas.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ReservationStatus;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.SeatCode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RegisterPaymentResultUseCaseTest {

	@Test
	void successfulPaymentMarksReservationAsPaidAndKeepsSeats() {
		FakeStore store = new FakeStore(reservation(OffsetDateTime.parse("2026-08-03T18:15:00-05:00")));
		RegisterPaymentResultUseCase useCase = new RegisterPaymentResultUseCase(store);

		Reservation reservation = useCase.execute(new RegisterPaymentResultCommand(
				store.reservation.id(),
				PaymentResult.SUCCESS,
				OffsetDateTime.parse("2026-08-03T18:10:00-05:00")));

		assertThat(reservation.status()).isEqualTo(ReservationStatus.PAID);
		assertThat(store.paid).isTrue();
		assertThat(store.released).isFalse();
		assertThat(reservation.seats()).containsExactly(new SeatCode("A1"));
	}

	@Test
	void failedPaymentReleasesSeatHold() {
		FakeStore store = new FakeStore(reservation(OffsetDateTime.parse("2026-08-03T18:15:00-05:00")));
		RegisterPaymentResultUseCase useCase = new RegisterPaymentResultUseCase(store);

		Reservation reservation = useCase.execute(new RegisterPaymentResultCommand(
				store.reservation.id(),
				PaymentResult.FAILED,
				OffsetDateTime.parse("2026-08-03T18:10:00-05:00")));

		assertThat(reservation.status()).isEqualTo(ReservationStatus.PAYMENT_FAILED);
		assertThat(store.paid).isFalse();
		assertThat(store.released).isTrue();
	}

	@Test
	void expiredReservationCannotBePaid() {
		FakeStore store = new FakeStore(reservation(OffsetDateTime.parse("2026-08-03T18:15:00-05:00")));
		RegisterPaymentResultUseCase useCase = new RegisterPaymentResultUseCase(store);

		assertThatThrownBy(() -> useCase.execute(new RegisterPaymentResultCommand(
				store.reservation.id(),
				PaymentResult.SUCCESS,
				OffsetDateTime.parse("2026-08-03T18:15:00-05:00"))))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Expired reservations cannot be paid");
		assertThat(store.paid).isFalse();
	}

	private Reservation reservation(OffsetDateTime expiresAt) {
		return Reservation.restore(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(new SeatCode("A1")),
				expiresAt);
	}

	private static final class FakeStore implements ScreeningReservationStore {

		private final Reservation reservation;
		private boolean paid;
		private boolean released;

		private FakeStore(Reservation reservation) {
			this.reservation = reservation;
		}

		@Override
		public Optional<Screening> findScreening(ScreeningId screeningId) {
			return Optional.empty();
		}

		@Override
		public void appendReservation(Reservation reservation) {
		}

		@Override
		public int releaseExpiredReservations(OffsetDateTime now) {
			return 0;
		}

		@Override
		public Optional<Reservation> findReservation(ReservationId reservationId) {
			return Optional.of(reservation);
		}

		@Override
		public void markReservationPaid(Reservation reservation) {
			paid = true;
		}

		@Override
		public void markPaymentFailedAndReleaseSeats(Reservation reservation) {
			released = true;
		}

		@Override
		public void markReservationCancelledAndReleaseSeats(Reservation reservation) {
		}
	}
}
