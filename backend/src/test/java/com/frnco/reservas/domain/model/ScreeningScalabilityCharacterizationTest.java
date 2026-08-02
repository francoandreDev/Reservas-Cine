package com.frnco.reservas.domain.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScreeningScalabilityCharacterizationTest {

	@Test
	void characterizesAggregateReservationCostWithoutIntroducingReadModelYet() {
		Screening screening = TestCinema.screeningWithSeats(seatCodes(120));
		OffsetDateTime expiresAt = TestCinema.expiresAt();
		long started = System.nanoTime();

		for (int index = 1; index <= 120; index++) {
			screening.reserveSeats(
					ReservationId.newId(),
					new Customer(CustomerId.newId(), "Customer " + index),
					List.of(new SeatCode("A" + index)),
					expiresAt);
		}

		Duration elapsed = Duration.ofNanos(System.nanoTime() - started);
		assertThat(screening.reservations()).hasSize(120);
		assertThat(elapsed).isLessThan(Duration.ofSeconds(1));
	}

	private String[] seatCodes(int count) {
		String[] codes = new String[count];
		for (int index = 0; index < count; index++) {
			codes[index] = "A" + (index + 1);
		}
		return codes;
	}
}
