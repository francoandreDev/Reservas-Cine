package com.frnco.reservas.infrastructure.event;

import static org.assertj.core.api.Assertions.assertThat;

import com.frnco.reservas.domain.event.ReservationPaid;
import com.frnco.reservas.domain.event.ReservationRequested;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ScreeningId;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReservationEventHandlerTest {

	@Test
	void emailHandlerOnlyHandlesReservationRequested() {
		List<ReservationRequested> sent = new java.util.ArrayList<>();
		ReservationEmailNotificationHandler handler = new ReservationEmailNotificationHandler(sent::add);
		ReservationRequested requested = reservationRequested();

		handler.handle(requested);
		handler.handle(new ReservationPaid(ReservationId.newId(), OffsetDateTime.parse("2026-08-03T18:10:00-05:00")));

		assertThat(sent).containsExactly(requested);
	}

	@Test
	void statisticsHandlerTracksRequestedAndPaidReservations() {
		ReservationStatisticsHandler handler = new ReservationStatisticsHandler();

		handler.handle(reservationRequested());
		handler.handle(new ReservationPaid(ReservationId.newId(), OffsetDateTime.parse("2026-08-03T18:10:00-05:00")));

		assertThat(handler.requestedReservations()).isEqualTo(1);
		assertThat(handler.paidReservations()).isEqualTo(1);
	}

	private ReservationRequested reservationRequested() {
		return new ReservationRequested(
				ReservationId.newId(),
				ScreeningId.newId(),
				CustomerId.newId(),
				List.of(),
				OffsetDateTime.parse("2026-08-03T18:00:00-05:00"));
	}
}
