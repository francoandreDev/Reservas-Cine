package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class CinemaBusinessRulesTest {

	@Test
	void rejectsScreeningWithoutChronologicalSchedule() {
		OffsetDateTime startsAt = OffsetDateTime.parse("2026-08-03T18:00:00-05:00");

		assertThatThrownBy(() -> new ScreeningSchedule(startsAt, startsAt))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Screening end must be after start");
	}

	@Test
	void rejectsAuditoriumWithoutSeats() {
		assertThatThrownBy(() -> new Auditorium(AuditoriumId.newId(), "Sala 1", List.of()))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Auditorium must have at least one seat");
	}

	@Test
	void rejectsDuplicatedSeatsInsideAuditorium() {
		assertThatThrownBy(() -> new Auditorium(
				AuditoriumId.newId(),
				"Sala 1",
				List.of(new Seat(new SeatCode("A1")), new Seat(new SeatCode("a1")))))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Auditorium cannot have duplicated seats");
	}

	@Test
	void rejectsReservationWithoutSeats() {
		assertThatThrownBy(() -> new Reservation(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(),
				OffsetDateTime.parse("2026-08-03T18:15:00-05:00")))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Reservation must include at least one seat");
	}

	@Test
	void rejectsDuplicatedSeatsInsideSameReservation() {
		assertThatThrownBy(() -> new Reservation(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(new SeatCode("A1"), new SeatCode("a1")),
				OffsetDateTime.parse("2026-08-03T18:15:00-05:00")))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Reservation cannot include duplicated seats");
	}

	@Test
	void rejectsReservationForSeatOutsideScreeningAuditorium() {
		Screening screening = screeningWithSeats("A1");
		Customer customer = new Customer(CustomerId.newId(), "Franco");

		assertThatThrownBy(() -> screening.reserveSeats(
				ReservationId.newId(),
				customer,
				List.of(new SeatCode("B2"))))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Reserved seat must belong to the screening auditorium");
	}

	private Screening screeningWithSeats(String... seatCodes) {
		List<Seat> seats = java.util.Arrays.stream(seatCodes)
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
