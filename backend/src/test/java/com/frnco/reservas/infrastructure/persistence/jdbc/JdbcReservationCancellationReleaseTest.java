package com.frnco.reservas.infrastructure.persistence.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import com.frnco.reservas.application.usecase.CancelReservationUseCase;
import com.frnco.reservas.domain.model.Customer;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.SeatCode;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class JdbcReservationCancellationReleaseTest {

	private static final ScreeningId SCREENING_ID =
			new ScreeningId(UUID.fromString("00000000-0000-0000-0000-000000000701"));

	@Container
	static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:18-alpine")
			.withDatabaseName("reservas")
			.withUsername("reservas_app")
			.withPassword("reservas_dev_password");

	@Autowired
	private JdbcClient jdbc;

	@Autowired
	private JdbcScreeningReservationStore store;

	@DynamicPropertySource
	static void databaseProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
	}

	@BeforeEach
	void setUp() {
		jdbc.sql("delete from cinema_reserved_seats").update();
		jdbc.sql("delete from cinema_reservations").update();
		jdbc.sql("delete from cinema_screenings").update();
		jdbc.sql("delete from cinema_seats").update();
		jdbc.sql("delete from cinema_auditoriums").update();
		jdbc.sql("insert into cinema_auditoriums (id, name) values (:id, :name)")
				.param("id", UUID.fromString("00000000-0000-0000-0000-000000000702"))
				.param("name", "Sala 1")
				.update();
		jdbc.sql("insert into cinema_seats (auditorium_id, code) values (:auditorium_id, :code)")
				.param("auditorium_id", UUID.fromString("00000000-0000-0000-0000-000000000702"))
				.param("code", "A1")
				.update();
		jdbc.sql("""
						insert into cinema_screenings (id, movie_title, auditorium_id, starts_at, ends_at)
						values (:id, :movie_title, :auditorium_id, :starts_at, :ends_at)
						""")
				.param("id", SCREENING_ID.value())
				.param("movie_title", "The Matrix")
				.param("auditorium_id", UUID.fromString("00000000-0000-0000-0000-000000000702"))
				.param("starts_at", OffsetDateTime.parse("2026-08-03T18:00:00-05:00"))
				.param("ends_at", OffsetDateTime.parse("2026-08-03T20:15:00-05:00"))
				.update();
	}

	@Test
	void cancelledSeatCanBeReservedAgain() {
		Reservation reservation = appendReservation("Ana");
		CancelReservationUseCase useCase = new CancelReservationUseCase(store);

		useCase.execute(reservation.id());
		Reservation nextReservation = appendReservation("Luis");

		assertThat(nextReservation.includesSeat(new SeatCode("A1"))).isTrue();
		assertThat(countReservedSeats()).isEqualTo(1);
	}

	private Reservation appendReservation(String customerName) {
		Screening screening = store.findScreening(SCREENING_ID).orElseThrow();
		Reservation reservation = screening.reserveSeats(
				ReservationId.newId(),
				new Customer(CustomerId.newId(), customerName),
				List.of(new SeatCode("A1")),
				OffsetDateTime.parse("2026-08-03T18:15:00-05:00"));
		store.appendReservation(reservation);
		return reservation;
	}

	private int countReservedSeats() {
		return jdbc.sql("select count(*) from cinema_reserved_seats where screening_id = :screening_id")
				.param("screening_id", SCREENING_ID.value())
				.query(Integer.class)
				.single();
	}
}
