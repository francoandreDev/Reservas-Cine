package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScreeningAggregateTest {

	@Test
	void rejectsSameSeatReservedTwiceForSameScreening() {
		Screening screening = screening();
		SeatCode seat = new SeatCode("A1");

		screening.reserveSeats(
				ReservationId.newId(),
				new Customer(CustomerId.newId(), "Ana"),
				List.of(seat));

		assertThatThrownBy(() -> screening.reserveSeats(
				ReservationId.newId(),
				new Customer(CustomerId.newId(), "Luis"),
				List.of(seat)))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Seat is already reserved for this screening");
	}

	@Test
	void allowsSameSeatForDifferentScreenings() {
		Auditorium auditorium = auditorium();
		SeatCode seat = new SeatCode("A1");
		Screening morning = screening(auditorium, "2026-08-03T10:00:00-05:00", "2026-08-03T12:00:00-05:00");
		Screening evening = screening(auditorium, "2026-08-03T18:00:00-05:00", "2026-08-03T20:00:00-05:00");

		Reservation first = morning.reserveSeats(ReservationId.newId(), new Customer(CustomerId.newId(), "Ana"), List.of(seat));
		Reservation second = evening.reserveSeats(ReservationId.newId(), new Customer(CustomerId.newId(), "Luis"), List.of(seat));

		assertThat(first.includesSeat(seat)).isTrue();
		assertThat(second.includesSeat(seat)).isTrue();
	}

	@Test
	void recordsAcceptedReservationsInsideScreeningBoundary() {
		Screening screening = screening();
		SeatCode seat = new SeatCode("A1");

		Reservation reservation = screening.reserveSeats(
				ReservationId.newId(),
				new Customer(CustomerId.newId(), "Ana"),
				List.of(seat));

		assertThat(screening.reservations()).containsExactly(reservation);
		assertThat(screening.hasReservedSeat(seat)).isTrue();
	}

	private Screening screening() {
		return screening(auditorium(), "2026-08-03T18:00:00-05:00", "2026-08-03T20:15:00-05:00");
	}

	private Screening screening(Auditorium auditorium, String startsAt, String endsAt) {
		return new Screening(
				ScreeningId.newId(),
				new MovieTitle("The Matrix"),
				auditorium,
				new ScreeningSchedule(OffsetDateTime.parse(startsAt), OffsetDateTime.parse(endsAt)));
	}

	private Auditorium auditorium() {
		return new Auditorium(
				AuditoriumId.newId(),
				"Sala 1",
				List.of(new Seat(new SeatCode("A1")), new Seat(new SeatCode("A2"))));
	}
}
