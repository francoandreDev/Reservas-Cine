package com.frnco.reservas.infrastructure.persistence.jdbc;

import com.frnco.reservas.application.usecase.ReservationWorkspace;
import com.frnco.reservas.application.usecase.ReservationWorkspace.AnalyticsGroup;
import com.frnco.reservas.application.usecase.ReservationWorkspace.AnalyticsOverview;
import com.frnco.reservas.application.usecase.ReservationWorkspace.MovieShowtimeGroup;
import com.frnco.reservas.application.usecase.ReservationWorkspace.ReservationDetails;
import com.frnco.reservas.application.usecase.ReservationWorkspace.ScreeningDetails;
import com.frnco.reservas.application.usecase.ReservationWorkspace.ShowtimeDetails;
import com.frnco.reservas.application.usecase.ReservationWorkspace.ShowtimeAnalytics;
import com.frnco.reservas.application.usecase.ReservationWorkspaceQuery;
import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.ScreeningId;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcReservationWorkspaceQuery implements ReservationWorkspaceQuery {

	private final JdbcClient jdbc;

	public JdbcReservationWorkspaceQuery(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	@Override
	public List<MovieShowtimeGroup> findShowtimes() {
		List<ShowtimeRow> showtimes = jdbc.sql("""
						select s.id, s.movie_title, s.starts_at, s.ends_at, a.name as auditorium_name,
						       count(distinct seat.code)::int as total_seats,
						       count(distinct reserved.seat_code)::int as reserved_seats
						from cinema_screenings s
						join cinema_auditoriums a on a.id = s.auditorium_id
						join cinema_seats seat on seat.auditorium_id = a.id
						left join cinema_reserved_seats reserved on reserved.screening_id = s.id
						group by s.id, s.movie_title, s.starts_at, s.ends_at, a.name
						order by s.movie_title, s.starts_at, a.name
						""")
				.query((rs, rowNumber) -> new ShowtimeRow(
						rs.getObject("id", UUID.class),
						rs.getString("movie_title"),
						rs.getString("auditorium_name"),
						rs.getObject("starts_at", OffsetDateTime.class),
						rs.getObject("ends_at", OffsetDateTime.class),
						rs.getInt("total_seats"),
						rs.getInt("reserved_seats")))
				.list();
		Map<String, List<ShowtimeDetails>> grouped = new LinkedHashMap<>();
		for (ShowtimeRow showtime : showtimes) {
			grouped.computeIfAbsent(showtime.movieTitle(), title -> new ArrayList<>()).add(showtime.toDetails());
		}
		return grouped.entrySet().stream()
				.map(entry -> new MovieShowtimeGroup(entry.getKey(), List.copyOf(entry.getValue())))
				.toList();
	}

	@Override
	public ReservationWorkspace findWorkspace(ScreeningId screeningId) {
		ScreeningDetails screening = jdbc.sql("""
						select s.id, s.movie_title, s.starts_at, s.ends_at, a.name as auditorium_name
						from cinema_screenings s
						join cinema_auditoriums a on a.id = s.auditorium_id
						where s.id = :screening_id
						""")
				.param("screening_id", screeningId.value())
				.query((rs, rowNumber) -> new ScreeningDetails(
						rs.getObject("id", UUID.class),
						rs.getString("movie_title"),
						rs.getString("auditorium_name"),
						rs.getObject("starts_at", OffsetDateTime.class),
						rs.getObject("ends_at", OffsetDateTime.class),
						findSeats(screeningId)))
				.optional()
				.orElseThrow(() -> new DomainRuleViolation("Screening was not found"));
		return new ReservationWorkspace(findShowtimes(), screening, findReservations(screeningId), findAnalytics());
	}

	private List<String> findSeats(ScreeningId screeningId) {
		return jdbc.sql("""
						select seat.code
						from cinema_seats seat
						join cinema_screenings screening on screening.auditorium_id = seat.auditorium_id
						where screening.id = :screening_id
						order by seat.code
						""")
				.param("screening_id", screeningId.value())
				.query(String.class)
				.list();
	}

	private List<ReservationDetails> findReservations(ScreeningId screeningId) {
		List<ReservationSeatRow> rows = jdbc.sql("""
						select r.id, r.customer_id, r.expires_at, r.status, rs.seat_code
						from cinema_reservations r
						left join cinema_reserved_seats rs on rs.reservation_id = r.id
						where r.screening_id = :screening_id
						order by r.created_at desc, rs.seat_code
						""")
				.param("screening_id", screeningId.value())
				.query((rs, rowNumber) -> new ReservationSeatRow(
						rs.getObject("id", UUID.class),
						rs.getObject("customer_id", UUID.class),
						rs.getObject("expires_at", OffsetDateTime.class),
						rs.getString("status"),
						rs.getString("seat_code")))
				.list();
		Map<UUID, MutableReservationDetails> grouped = new LinkedHashMap<>();
		for (ReservationSeatRow row : rows) {
			grouped.computeIfAbsent(
							row.id(),
							id -> new MutableReservationDetails(id, row.customerId(), row.expiresAt(), row.status()))
					.addSeat(row.seatCode());
		}
		return grouped.values().stream()
				.map(MutableReservationDetails::toDetails)
				.toList();
	}

	private AnalyticsOverview findAnalytics() {
		AnalyticsTotals totals = jdbc.sql("""
						select count(distinct s.id::text || ':' || seat.code)::int as total_seats,
						       count(distinct s.id::text || ':' || rs.seat_code) filter (where r.status = 'HELD')::int as held_seats,
						       count(distinct s.id::text || ':' || rs.seat_code) filter (where r.status = 'PAID')::int as paid_seats
						from cinema_screenings s
						join cinema_seats seat on seat.auditorium_id = s.auditorium_id
						left join cinema_reserved_seats rs on rs.screening_id = s.id and rs.seat_code = seat.code
						left join cinema_reservations r on r.id = rs.reservation_id
						""")
				.query((rs, rowNumber) -> new AnalyticsTotals(
						rs.getInt("total_seats"),
						rs.getInt("held_seats"),
						rs.getInt("paid_seats")))
				.single();
		return new AnalyticsOverview(
				totals.totalSeats(),
				totals.heldSeats(),
				totals.paidSeats(),
				totals.totalSeats() - totals.heldSeats() - totals.paidSeats(),
				findAnalyticsGroups("s.movie_title"),
				findAnalyticsGroups("a.name"),
				findUserAnalyticsGroups(),
				findShowtimeAnalytics());
	}

	private List<AnalyticsGroup> findAnalyticsGroups(String labelExpression) {
		return jdbc.sql("""
						select %s as label,
						       count(distinct s.id::text || ':' || seat.code)::int as total_seats,
						       count(distinct s.id::text || ':' || rs.seat_code) filter (where r.status = 'HELD')::int as held_seats,
						       count(distinct s.id::text || ':' || rs.seat_code) filter (where r.status = 'PAID')::int as paid_seats
						from cinema_screenings s
						join cinema_auditoriums a on a.id = s.auditorium_id
						join cinema_seats seat on seat.auditorium_id = a.id
						left join cinema_reserved_seats rs on rs.screening_id = s.id and rs.seat_code = seat.code
						left join cinema_reservations r on r.id = rs.reservation_id
						group by label
						order by label
						""".formatted(labelExpression))
				.query((rs, rowNumber) -> new AnalyticsGroup(
						rs.getString("label"),
						rs.getInt("total_seats"),
						rs.getInt("held_seats"),
						rs.getInt("paid_seats")))
				.list();
	}

	private List<AnalyticsGroup> findUserAnalyticsGroups() {
		return jdbc.sql("""
						select r.customer_id::text as label,
						       count(distinct s.id::text || ':' || rs.seat_code) filter (where r.status in ('HELD', 'PAID'))::int as total_seats,
						       count(distinct s.id::text || ':' || rs.seat_code) filter (where r.status = 'HELD')::int as held_seats,
						       count(distinct s.id::text || ':' || rs.seat_code) filter (where r.status = 'PAID')::int as paid_seats
						from cinema_reservations r
						join cinema_reserved_seats rs on rs.reservation_id = r.id
						join cinema_screenings s on s.id = r.screening_id
						where r.status in ('HELD', 'PAID')
						group by r.customer_id
						order by total_seats desc, label
						""")
				.query((rs, rowNumber) -> new AnalyticsGroup(
						rs.getString("label"),
						rs.getInt("total_seats"),
						rs.getInt("held_seats"),
						rs.getInt("paid_seats")))
				.list();
	}

	private List<ShowtimeAnalytics> findShowtimeAnalytics() {
		return jdbc.sql("""
						select s.id, s.movie_title, a.name as auditorium_name, s.starts_at,
						       count(distinct seat.code)::int as total_seats,
						       count(distinct rs.seat_code) filter (where r.status = 'HELD')::int as held_seats,
						       count(distinct rs.seat_code) filter (where r.status = 'PAID')::int as paid_seats
						from cinema_screenings s
						join cinema_auditoriums a on a.id = s.auditorium_id
						join cinema_seats seat on seat.auditorium_id = a.id
						left join cinema_reserved_seats rs on rs.screening_id = s.id and rs.seat_code = seat.code
						left join cinema_reservations r on r.id = rs.reservation_id
						group by s.id, s.movie_title, a.name, s.starts_at
						order by s.starts_at, s.movie_title, a.name
						""")
				.query((rs, rowNumber) -> new ShowtimeAnalytics(
						rs.getObject("id", UUID.class),
						rs.getString("movie_title"),
						rs.getString("auditorium_name"),
						rs.getObject("starts_at", OffsetDateTime.class),
						rs.getInt("total_seats"),
						rs.getInt("held_seats"),
						rs.getInt("paid_seats")))
				.list();
	}

	private record ReservationSeatRow(
			UUID id,
			UUID customerId,
			OffsetDateTime expiresAt,
			String status,
			String seatCode) {
	}

	private record ShowtimeRow(
			UUID id,
			String movieTitle,
			String auditoriumName,
			OffsetDateTime startsAt,
			OffsetDateTime endsAt,
			int totalSeats,
			int reservedSeats) {

		private ShowtimeDetails toDetails() {
			return new ShowtimeDetails(id, auditoriumName, startsAt, endsAt, totalSeats, reservedSeats);
		}
	}

	private record AnalyticsTotals(
			int totalSeats,
			int heldSeats,
			int paidSeats) {
	}

	private static final class MutableReservationDetails {

		private final UUID id;
		private final UUID customerId;
		private final OffsetDateTime expiresAt;
		private final String status;
		private final List<String> seats = new ArrayList<>();

		private MutableReservationDetails(UUID id, UUID customerId, OffsetDateTime expiresAt, String status) {
			this.id = id;
			this.customerId = customerId;
			this.expiresAt = expiresAt;
			this.status = status;
		}

		private void addSeat(String seatCode) {
			if (seatCode != null) {
				seats.add(seatCode);
			}
		}

		private ReservationDetails toDetails() {
			return new ReservationDetails(id, customerId, List.copyOf(seats), expiresAt, status);
		}
	}
}
