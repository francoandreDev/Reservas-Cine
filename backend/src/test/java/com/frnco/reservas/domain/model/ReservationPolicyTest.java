package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;

class ReservationPolicyTest {

	@Test
	void rejectsReservationsAboveMaximumTicketPolicy() {
		MaximumTicketsPolicy policy = new MaximumTicketsPolicy(2);

		assertThatThrownBy(() -> policy.validate(
				new Customer(CustomerId.newId(), "Franco"),
				List.of(new SeatCode("A1"), new SeatCode("A2"), new SeatCode("A3"))))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Reservation exceeds maximum tickets policy");
	}

	@Test
	void allowsReservationsWithinMaximumTicketPolicy() {
		MaximumTicketsPolicy policy = new MaximumTicketsPolicy(2);

		assertThatCode(() -> policy.validate(
				new Customer(CustomerId.newId(), "Franco"),
				List.of(new SeatCode("A1"), new SeatCode("A2"))))
				.doesNotThrowAnyException();
	}

	@Test
	void combinesPoliciesWithoutChangingScreeningInvariant() {
		ReservationPolicies policies = new ReservationPolicies(List.of(new MaximumTicketsPolicy(1)));
		Screening screening = TestCinema.screeningWithSeats("A1", "A2");

		screening.reserveSeats(
				ReservationId.newId(),
				new Customer(CustomerId.newId(), "Ana"),
				List.of(new SeatCode("A1")),
				TestCinema.expiresAt(),
				policies);

		assertThatThrownBy(() -> screening.reserveSeats(
				ReservationId.newId(),
				new Customer(CustomerId.newId(), "Luis"),
				List.of(new SeatCode("A1")),
				TestCinema.expiresAt(),
				policies))
				.isInstanceOf(DomainRuleViolation.class)
				.hasMessage("Seat is already reserved for this screening");
	}
}
