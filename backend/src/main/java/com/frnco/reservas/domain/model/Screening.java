package com.frnco.reservas.domain.model;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Screening {

	private final ScreeningId id;
	private final MovieTitle movieTitle;
	private final Auditorium auditorium;
	private final ScreeningSchedule schedule;
	private final List<Reservation> reservations;

	public Screening(ScreeningId id, MovieTitle movieTitle, Auditorium auditorium, ScreeningSchedule schedule) {
		this.id = Objects.requireNonNull(id, "Screening id is required");
		this.movieTitle = Objects.requireNonNull(movieTitle, "Movie title is required");
		this.auditorium = Objects.requireNonNull(auditorium, "Auditorium is required");
		this.schedule = Objects.requireNonNull(schedule, "Screening schedule is required");
		this.reservations = new ArrayList<>();
	}

	public static Screening restore(
			ScreeningId id,
			MovieTitle movieTitle,
			Auditorium auditorium,
			ScreeningSchedule schedule,
			List<Reservation> reservations) {
		Screening screening = new Screening(id, movieTitle, auditorium, schedule);
		screening.reservations.addAll(List.copyOf(Objects.requireNonNull(reservations, "Reservations are required")));
		return screening;
	}

	public ScreeningId id() {
		return id;
	}

	public MovieTitle movieTitle() {
		return movieTitle;
	}

	public Auditorium auditorium() {
		return auditorium;
	}

	public ScreeningSchedule schedule() {
		return schedule;
	}

	public boolean isShownIn(AuditoriumId auditoriumId) {
		return auditorium.id().equals(auditoriumId);
	}

	public boolean hasSeat(SeatCode seatCode) {
		return auditorium.hasSeat(seatCode);
	}

	public Reservation reserveSeats(ReservationId reservationId, Customer customer, List<SeatCode> requestedSeats) {
		return reserveSeats(reservationId, customer, requestedSeats, OffsetDateTime.now().plusMinutes(15));
	}

	public Reservation reserveSeats(
			ReservationId reservationId,
			Customer customer,
			List<SeatCode> requestedSeats,
			OffsetDateTime expiresAt) {
		return reserveSeats(reservationId, customer, requestedSeats, expiresAt, ReservationPolicies.none());
	}

	public Reservation reserveSeats(
			ReservationId reservationId,
			Customer customer,
			List<SeatCode> requestedSeats,
			OffsetDateTime expiresAt,
			ReservationPolicy policy) {
		Objects.requireNonNull(policy, "Reservation policy is required");
		policy.validate(customer, requestedSeats);
		Reservation reservation = Reservation.requested(reservationId, this, customer, requestedSeats, expiresAt);
		ensureSeatsAreAvailable(reservation.seats());
		reservations.add(reservation);
		return reservation;
	}

	public boolean hasReservedSeat(SeatCode seatCode) {
		return reservations.stream().anyMatch(reservation -> reservation.includesSeat(seatCode)
				&& reservation.status() != ReservationStatus.PAYMENT_FAILED
				&& reservation.status() != ReservationStatus.EXPIRED
				&& reservation.status() != ReservationStatus.CANCELLED);
	}

	public List<Reservation> reservations() {
		return List.copyOf(reservations);
	}

	private void ensureSeatsAreAvailable(List<SeatCode> requestedSeats) {
		for (SeatCode requestedSeat : requestedSeats) {
			if (hasReservedSeat(requestedSeat)) {
				throw new DomainRuleViolation("Seat is already reserved for this screening");
			}
		}
	}
}
