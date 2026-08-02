package com.frnco.reservas.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import com.frnco.reservas.application.event.DomainEventPublisher;
import com.frnco.reservas.domain.event.DomainEvent;
import com.frnco.reservas.domain.event.ReservationPaid;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.SeatCode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RegisterPaymentDomainEventTest {

	@Test
	void publishesReservationPaidAfterSuccessfulPayment() {
		List<DomainEvent> events = new ArrayList<>();
		FakeStore store = new FakeStore(reservation());
		RegisterPaymentResultUseCase useCase = new RegisterPaymentResultUseCase(
				store,
				new DomainEventPublisher(List.of(events::add)));

		useCase.execute(new RegisterPaymentResultCommand(
				store.reservation.id(),
				PaymentResult.SUCCESS,
				OffsetDateTime.parse("2026-08-03T18:10:00-05:00")));

		assertThat(events).singleElement().isInstanceOfSatisfying(ReservationPaid.class, event ->
				assertThat(event.reservationId()).isEqualTo(store.reservation.id()));
	}

	private Reservation reservation() {
		return Reservation.restore(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(new SeatCode("A1")),
				OffsetDateTime.parse("2026-08-03T18:15:00-05:00"));
	}

	private static final class FakeStore implements ScreeningReservationStore {

		private final Reservation reservation;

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
		}

		@Override
		public void markPaymentFailedAndReleaseSeats(Reservation reservation) {
		}

		@Override
		public void markReservationCancelledAndReleaseSeats(Reservation reservation) {
		}
	}
}
