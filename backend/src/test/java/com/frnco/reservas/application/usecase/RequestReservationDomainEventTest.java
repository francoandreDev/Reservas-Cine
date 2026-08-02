package com.frnco.reservas.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import com.frnco.reservas.application.event.DomainEventPublisher;
import com.frnco.reservas.domain.event.DomainEvent;
import com.frnco.reservas.domain.event.ReservationRequested;
import com.frnco.reservas.domain.model.Customer;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ReservationPolicies;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.SeatCode;
import com.frnco.reservas.domain.model.TestCinema;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class RequestReservationDomainEventTest {

	@Test
	void publishesReservationRequestedAfterReservationIsAccepted() {
		List<DomainEvent> events = new ArrayList<>();
		ReservationId reservationId = new ReservationId(UUID.fromString("00000000-0000-0000-0000-000000000901"));
		Screening screening = TestCinema.screeningWithSeats("A1");
		RequestReservationUseCase useCase = new RequestReservationUseCase(
				() -> reservationId,
				() -> OffsetDateTime.parse("2026-08-03T18:15:00-05:00"),
				ReservationPolicies.none(),
				new DomainEventPublisher(List.of(events::add)));

		useCase.execute(new RequestReservationCommand(
				screening,
				new Customer(CustomerId.newId(), "Franco"),
				List.of(new SeatCode("A1"))));

		assertThat(events).singleElement().isInstanceOfSatisfying(ReservationRequested.class, event -> {
			assertThat(event.reservationId()).isEqualTo(reservationId);
			assertThat(event.screeningId()).isEqualTo(screening.id());
			assertThat(event.seats()).containsExactly(new SeatCode("A1"));
		});
	}
}
