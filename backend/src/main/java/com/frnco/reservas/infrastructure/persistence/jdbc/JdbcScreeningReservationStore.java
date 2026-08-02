package com.frnco.reservas.infrastructure.persistence.jdbc;

import com.frnco.reservas.application.usecase.ScreeningReservationStore;
import com.frnco.reservas.domain.model.Auditorium;
import com.frnco.reservas.domain.model.AuditoriumId;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.MovieTitle;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ReservationStatus;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.ScreeningSchedule;
import com.frnco.reservas.domain.model.Seat;
import com.frnco.reservas.domain.model.SeatCode;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcScreeningReservationStore implements ScreeningReservationStore {

	private final JdbcClient jdbc;

	public JdbcScreeningReservationStore(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	public Optional<Screening> findScreening(ScreeningId screeningId) {
		return jdbc.sql("""
						select s.id as screening_id, s.movie_title, s.starts_at, s.ends_at,
						       a.id as auditorium_id, a.name as auditorium_name
						from cinema_screenings s
						join cinema_auditoriums a on a.id = s.auditorium_id
						where s.id = :screening_id
						""")
				.param("screening_id", screeningId.value())
				.query(this::mapScreening)
				.optional();
	}

	@Override
	@Transactional
	public void appendReservation(Reservation reservation) {
		try {
			jdbc.sql("""
							insert into cinema_reservations (id, screening_id, customer_id, expires_at, status)
							values (:id, :screening_id, :customer_id, :expires_at, :status)
							""")
					.param("id", reservation.id().value())
					.param("screening_id", reservation.screeningId().value())
					.param("customer_id", reservation.customerId().value())
					.param("expires_at", reservation.expiresAt())
					.param("status", reservation.status().name())
					.update();
			for (SeatCode seat : reservation.seats()) {
				jdbc.sql("""
								insert into cinema_reserved_seats (screening_id, seat_code, reservation_id)
								values (:screening_id, :seat_code, :reservation_id)
								""")
						.param("screening_id", reservation.screeningId().value())
						.param("seat_code", seat.value())
						.param("reservation_id", reservation.id().value())
						.update();
			}
		}
		catch (DuplicateKeyException exception) {
			throw new DomainRuleViolation("Seat is already reserved for this screening");
		}
	}

	@Override
	@Transactional
	public int releaseExpiredReservations(OffsetDateTime now) {
		int releasedSeats = jdbc.sql("""
						delete from cinema_reserved_seats seats
						using cinema_reservations reservations
						where seats.reservation_id = reservations.id
						  and reservations.expires_at <= :now
						""")
				.param("now", now)
				.update();
		jdbc.sql("""
						update cinema_reservations
						set status = 'EXPIRED'
						where expires_at <= :now
						  and status = 'HELD'
						""")
				.param("now", now)
				.update();
		return releasedSeats;
	}

	@Override
	public Optional<Reservation> findReservation(ReservationId reservationId) {
		List<ReservedSeatRow> rows = jdbc.sql("""
						select r.id, r.screening_id, r.customer_id, r.expires_at, r.status, rs.seat_code
						from cinema_reservations r
						left join cinema_reserved_seats rs on rs.reservation_id = r.id
						where r.id = :reservation_id
						order by rs.seat_code
						""")
				.param("reservation_id", reservationId.value())
				.query((rs, rowNumber) -> new ReservedSeatRow(
						rs.getObject("id", UUID.class),
						rs.getObject("screening_id", UUID.class),
						rs.getObject("customer_id", UUID.class),
						rs.getObject("expires_at", OffsetDateTime.class),
						rs.getString("status"),
						rs.getString("seat_code")))
				.list();
		if (rows.isEmpty()) {
			return Optional.empty();
		}
		ReservedSeatRow first = rows.getFirst();
		List<SeatCode> seats = rows.stream()
				.map(ReservedSeatRow::seatCode)
				.filter(Objects::nonNull)
				.map(SeatCode::new)
				.toList();
		return Optional.of(Reservation.restore(
				new ReservationId(first.reservationId()),
				new ScreeningId(first.screeningId()),
				new CustomerId(first.customerId()),
				seats,
				first.expiresAt(),
				ReservationStatus.valueOf(first.status())));
	}

	@Override
	public void markReservationPaid(Reservation reservation) {
		jdbc.sql("""
						update cinema_reservations
						set status = 'PAID'
						where id = :id
						""")
				.param("id", reservation.id().value())
				.update();
	}

	@Override
	@Transactional
	public void markPaymentFailedAndReleaseSeats(Reservation reservation) {
		jdbc.sql("""
						update cinema_reservations
						set status = 'PAYMENT_FAILED'
						where id = :id
						""")
				.param("id", reservation.id().value())
				.update();
		jdbc.sql("delete from cinema_reserved_seats where reservation_id = :reservation_id")
				.param("reservation_id", reservation.id().value())
				.update();
	}

	@Override
	@Transactional
	public void markReservationCancelledAndReleaseSeats(Reservation reservation) {
		jdbc.sql("""
						update cinema_reservations
						set status = 'CANCELLED'
						where id = :id
						""")
				.param("id", reservation.id().value())
				.update();
		jdbc.sql("delete from cinema_reserved_seats where reservation_id = :reservation_id")
				.param("reservation_id", reservation.id().value())
				.update();
	}

	private Screening mapScreening(ResultSet resultSet, int rowNumber) throws SQLException {
		ScreeningId screeningId = new ScreeningId(resultSet.getObject("screening_id", UUID.class));
		AuditoriumId auditoriumId = new AuditoriumId(resultSet.getObject("auditorium_id", UUID.class));
		Auditorium auditorium = new Auditorium(
				auditoriumId,
				resultSet.getString("auditorium_name"),
				findSeats(auditoriumId));
		return Screening.restore(
				screeningId,
				new MovieTitle(resultSet.getString("movie_title")),
				auditorium,
				new ScreeningSchedule(
						resultSet.getObject("starts_at", OffsetDateTime.class),
						resultSet.getObject("ends_at", OffsetDateTime.class)),
				findReservations(screeningId));
	}

	private List<Seat> findSeats(AuditoriumId auditoriumId) {
		return jdbc.sql("""
						select code
						from cinema_seats
						where auditorium_id = :auditorium_id
						order by code
						""")
				.param("auditorium_id", auditoriumId.value())
				.query((rs, rowNumber) -> new Seat(new SeatCode(rs.getString("code"))))
				.list();
	}

	private List<Reservation> findReservations(ScreeningId screeningId) {
		List<ReservedSeatRow> rows = jdbc.sql("""
						select r.id, r.customer_id, r.expires_at, r.status, rs.seat_code
						from cinema_reservations r
						join cinema_reserved_seats rs on rs.reservation_id = r.id
						where r.screening_id = :screening_id
						order by r.id, rs.seat_code
						""")
				.param("screening_id", screeningId.value())
				.query((rs, rowNumber) -> new ReservedSeatRow(
						rs.getObject("id", UUID.class),
						screeningId.value(),
						rs.getObject("customer_id", UUID.class),
						rs.getObject("expires_at", OffsetDateTime.class),
						rs.getString("status"),
						rs.getString("seat_code")))
				.list();
		Map<UUID, ReservationRows> grouped = new LinkedHashMap<>();
		for (ReservedSeatRow row : rows) {
			grouped.computeIfAbsent(
							row.reservationId(),
							id -> new ReservationRows(id, row.customerId(), row.expiresAt(), row.status()))
					.addSeat(new SeatCode(row.seatCode()));
		}
		return grouped.values().stream()
				.map(group -> Reservation.restore(
						new ReservationId(group.reservationId()),
						screeningId,
						new CustomerId(group.customerId()),
						group.seats(),
						group.expiresAt(),
						ReservationStatus.valueOf(group.status())))
				.toList();
	}

	private record ReservedSeatRow(
			UUID reservationId,
			UUID screeningId,
			UUID customerId,
			OffsetDateTime expiresAt,
			String status,
			String seatCode) {
	}

	private static final class ReservationRows {

		private final UUID reservationId;
		private final UUID customerId;
		private final OffsetDateTime expiresAt;
		private final String status;
		private final List<SeatCode> seats = new ArrayList<>();

		private ReservationRows(UUID reservationId, UUID customerId, OffsetDateTime expiresAt, String status) {
			this.reservationId = reservationId;
			this.customerId = customerId;
			this.expiresAt = expiresAt;
			this.status = status;
		}

		private UUID reservationId() {
			return reservationId;
		}

		private UUID customerId() {
			return customerId;
		}

		private OffsetDateTime expiresAt() {
			return expiresAt;
		}

		private String status() {
			return status;
		}

		private List<SeatCode> seats() {
			return List.copyOf(seats);
		}

		private void addSeat(SeatCode seat) {
			seats.add(seat);
		}
	}
}
