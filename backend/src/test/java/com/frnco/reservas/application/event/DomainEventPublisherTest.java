package com.frnco.reservas.application.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import com.frnco.reservas.domain.event.DomainEvent;
import com.frnco.reservas.domain.event.ReservationRequested;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ScreeningId;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class DomainEventPublisherTest {

	@Test
	void deliversEventToRegisteredHandlers() {
		List<DomainEvent> received = new ArrayList<>();
		DomainEventPublisher publisher = new DomainEventPublisher(List.of(received::add));
		ReservationRequested event = event();

		publisher.publish(event);

		assertThat(received).containsExactly(event);
	}

	@Test
	void secondaryHandlerFailureDoesNotBreakMainFlow() {
		List<DomainEvent> received = new ArrayList<>();
		DomainEventPublisher publisher = new DomainEventPublisher(List.of(
				event -> {
					throw new IllegalStateException("Email service unavailable");
				},
				received::add));

		assertThatCode(() -> publisher.publish(event())).doesNotThrowAnyException();
		assertThat(received).hasSize(1);
	}

	private ReservationRequested event() {
		return new ReservationRequested(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(),
				OffsetDateTime.parse("2026-08-03T18:00:00-05:00"));
	}
}
