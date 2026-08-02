package com.frnco.reservas.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.frnco.reservas.domain.model.Auditorium;
import com.frnco.reservas.domain.model.AuditoriumId;
import com.frnco.reservas.domain.model.Customer;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.MovieTitle;
import com.frnco.reservas.domain.model.MaximumTicketsPolicy;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.ScreeningSchedule;
import com.frnco.reservas.domain.model.Seat;
import com.frnco.reservas.domain.model.SeatCode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RequestReservationUseCaseTest {

	@Test
	void requestsBasicReservation() {
		ReservationId reservationId = new ReservationId(UUID.fromString("00000000-0000-0000-0000-000000000010"));
		RequestReservationUseCase useCase = new RequestReservationUseCase(() -> reservationId);
		Screening screening = screening();
		Customer customer = new Customer(
				new CustomerId(UUID.fromString("00000000-0000-0000-0000-000000000011")),
				"Franco");

		Reservation reservation = useCase.execute(new RequestReservationCommand(
				screening,
				customer,
				List.of(new SeatCode("A1"), new SeatCode("A2"))));

		assertThat(reservation.id()).isEqualTo(reservationId);
		assertThat(reservation.screeningId()).isEqualTo(screening.id());
		assertThat(reservation.customerId()).isEqualTo(customer.id());
		assertThat(reservation.seats()).containsExactly(new SeatCode("A1"), new SeatCode("A2"));
	}

	@Test
	void routesReservationThroughScreeningAggregate() {
		RequestReservationUseCase useCase = new RequestReservationUseCase(ReservationId::newId);
		Screening screening = screening();
		SeatCode seat = new SeatCode("A1");

		Reservation first = useCase.execute(new RequestReservationCommand(
				screening,
				new Customer(CustomerId.newId(), "Ana"),
				List.of(seat)));
		assertThatThrownBy(() -> useCase.execute(new RequestReservationCommand(
				screening,
				new Customer(CustomerId.newId(), "Luis"),
				List.of(seat))))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Seat is already reserved for this screening");

		assertThat(first.includesSeat(seat)).isTrue();
	}

	@Test
	void delegatesSeatMembershipRuleToDomain() {
		RequestReservationUseCase useCase = new RequestReservationUseCase(ReservationId::newId);

		assertThatThrownBy(() -> useCase.execute(new RequestReservationCommand(
				screening(),
				new Customer(CustomerId.newId(), "Franco"),
				List.of(new SeatCode("Z9")))))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Reserved seat must belong to the screening auditorium");
	}

	@Test
	void appliesReservationPolicySelectedByApplication() {
		RequestReservationUseCase useCase = new RequestReservationUseCase(
				ReservationId::newId,
				() -> OffsetDateTime.parse("2026-08-03T18:15:00-05:00"),
				new MaximumTicketsPolicy(1));

		assertThatThrownBy(() -> useCase.execute(new RequestReservationCommand(
				screening(),
				new Customer(CustomerId.newId(), "Franco"),
				List.of(new SeatCode("A1"), new SeatCode("A2")))))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Reservation exceeds maximum tickets policy");
	}

	private Screening screening() {
		Auditorium auditorium = new Auditorium(
				new AuditoriumId(UUID.fromString("00000000-0000-0000-0000-000000000012")),
				"Sala 1",
				List.of(new Seat(new SeatCode("A1")), new Seat(new SeatCode("A2"))));
		return new Screening(
				new ScreeningId(UUID.fromString("00000000-0000-0000-0000-000000000013")),
				new MovieTitle("The Matrix"),
				auditorium,
				new ScreeningSchedule(
						OffsetDateTime.parse("2026-08-03T18:00:00-05:00"),
						OffsetDateTime.parse("2026-08-03T20:15:00-05:00")));
	}
}
