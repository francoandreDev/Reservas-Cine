package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class InitialCinemaModelTest {

	@Test
	void createsBasicCinemaConcepts() {
		Seat seat = new Seat(new SeatCode("a1"));
		Auditorium auditorium = new Auditorium(
				new AuditoriumId(UUID.fromString("00000000-0000-0000-0000-000000000001")),
				"Sala 1",
				List.of(seat));
		Screening screening = new Screening(
				new ScreeningId(UUID.fromString("00000000-0000-0000-0000-000000000002")),
				new MovieTitle("The Matrix"),
				auditorium,
				new ScreeningSchedule(
						OffsetDateTime.parse("2026-08-03T18:00:00-05:00"),
						OffsetDateTime.parse("2026-08-03T20:15:00-05:00")));
		Customer customer = new Customer(
				new CustomerId(UUID.fromString("00000000-0000-0000-0000-000000000003")),
				"Franco");
		Reservation reservation = new Reservation(
				new ReservationId(UUID.fromString("00000000-0000-0000-0000-000000000004")),
				screening.id(),
				customer.id(),
				List.of(seat.code()));

		assertThat(auditorium.hasSeat(new SeatCode("A1"))).isTrue();
		assertThat(screening.isShownIn(auditorium.id())).isTrue();
		assertThat(reservation.includesSeat(new SeatCode("a1"))).isTrue();
		assertThat(reservation.seatCount()).isEqualTo(1);
	}

	@Test
	void rejectsMissingOrUnnamedBasicConcepts() {
		assertThatThrownBy(() -> new MovieTitle(" ")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new SeatCode(null)).isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> new Customer(CustomerId.newId(), "")).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void documentsRulesThatAreNotImplementedYet() {
		SeatCode seat = new SeatCode("B4");
		ScreeningId screeningId = ScreeningId.newId();
		CustomerId customerId = CustomerId.newId();

		Reservation first = new Reservation(ReservationId.newId(), screeningId, customerId, List.of(seat));
		Reservation second = new Reservation(ReservationId.newId(), screeningId, CustomerId.newId(), List.of(seat));

		assertThat(first.includesSeat(seat)).isTrue();
		assertThat(second.includesSeat(seat)).isTrue();
	}
}
