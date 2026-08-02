package com.frnco.reservas.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import com.frnco.reservas.domain.model.CustomerId;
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

class CancelReservationUseCaseTest {

	@Test
	void cancelsReservationAndReleasesSeats() {
		FakeStore store = new FakeStore();
		CancelReservationUseCase useCase = new CancelReservationUseCase(store);

		Reservation reservation = useCase.execute(store.reservation.id());

		assertThat(reservation.status()).isEqualTo(ReservationStatus.CANCELLED);
		assertThat(store.released).isTrue();
	}

	private static final class FakeStore implements ScreeningReservationStore {

		private final Reservation reservation = Reservation.restore(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(new SeatCode("A1")),
				OffsetDateTime.parse("2026-08-03T18:15:00-05:00"));
		private boolean released;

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
		}

		@Override
		public void markPaymentFailedAndReleaseSeats(Reservation reservation) {
		}

		@Override
		public void markReservationCancelledAndReleaseSeats(Reservation reservation) {
			released = true;
		}
	}
}
