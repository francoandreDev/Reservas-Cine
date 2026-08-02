package com.frnco.reservas.domain.model;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

public final class Reservation {

	private final ReservationId id;
	private final ScreeningId screeningId;
	private final CustomerId customerId;
	private final List<SeatCode> seats;
	private final OffsetDateTime expiresAt;
	private ReservationStatus status;

	Reservation(
			ReservationId id,
			ScreeningId screeningId,
			CustomerId customerId,
			List<SeatCode> seats,
			OffsetDateTime expiresAt) {
		this(id, screeningId, customerId, seats, expiresAt, ReservationStatus.HELD);
	}

	private Reservation(
			ReservationId id,
			ScreeningId screeningId,
			CustomerId customerId,
			List<SeatCode> seats,
			OffsetDateTime expiresAt,
			ReservationStatus status) {
		this.id = Objects.requireNonNull(id, "Reservation id is required");
		this.screeningId = Objects.requireNonNull(screeningId, "Screening id is required");
		this.customerId = Objects.requireNonNull(customerId, "Customer id is required");
		this.seats = List.copyOf(Objects.requireNonNull(seats, "Reserved seats are required"));
		this.expiresAt = Objects.requireNonNull(expiresAt, "Reservation expiration is required");
		this.status = Objects.requireNonNull(status, "Reservation status is required");
		if (this.seats.isEmpty()) {
			throw new DomainRuleViolation("Reservation must include at least one seat");
		}
		if (this.seats.stream().distinct().count() != this.seats.size()) {
			throw new DomainRuleViolation("Reservation cannot include duplicated seats");
		}
	}

	static Reservation requested(
			ReservationId id,
			Screening screening,
			Customer customer,
			List<SeatCode> seats,
			OffsetDateTime expiresAt) {
		Objects.requireNonNull(screening, "Screening is required");
		Objects.requireNonNull(customer, "Customer is required");
		Reservation reservation = new Reservation(id, screening.id(), customer.id(), seats, expiresAt);
		reservation.ensureSeatsBelongTo(screening);
		return reservation;
	}

	public static Reservation restore(
			ReservationId id,
			ScreeningId screeningId,
			CustomerId customerId,
			List<SeatCode> seats,
			OffsetDateTime expiresAt) {
		return restore(id, screeningId, customerId, seats, expiresAt, ReservationStatus.HELD);
	}

	public static Reservation restore(
			ReservationId id,
			ScreeningId screeningId,
			CustomerId customerId,
			List<SeatCode> seats,
			OffsetDateTime expiresAt,
			ReservationStatus status) {
		return new Reservation(id, screeningId, customerId, seats, expiresAt, status);
	}

	public ReservationId id() {
		return id;
	}

	public ScreeningId screeningId() {
		return screeningId;
	}

	public CustomerId customerId() {
		return customerId;
	}

	public List<SeatCode> seats() {
		return seats;
	}

	public OffsetDateTime expiresAt() {
		return expiresAt;
	}

	public ReservationStatus status() {
		return status;
	}

	public boolean includesSeat(SeatCode seatCode) {
		return seats.contains(seatCode);
	}

	public boolean isExpiredAt(OffsetDateTime now) {
		Objects.requireNonNull(now, "Current time is required");
		return !expiresAt.isAfter(now);
	}

	public boolean blocksSeatAt(OffsetDateTime now) {
		return status != ReservationStatus.PAYMENT_FAILED
				&& status != ReservationStatus.EXPIRED
				&& status != ReservationStatus.CANCELLED
				&& !isExpiredAt(now);
	}

	public boolean isPaid() {
		return status == ReservationStatus.PAID;
	}

	public void confirmPaymentAt(OffsetDateTime paidAt) {
		Objects.requireNonNull(paidAt, "Payment time is required");
		if (status != ReservationStatus.HELD) {
			throw new DomainRuleViolation("Only held reservations can be paid");
		}
		if (isExpiredAt(paidAt)) {
			throw new DomainRuleViolation("Expired reservations cannot be paid");
		}
		status = ReservationStatus.PAID;
	}

	public void markPaymentFailed() {
		if (status != ReservationStatus.HELD) {
			throw new DomainRuleViolation("Only held reservations can fail payment");
		}
		status = ReservationStatus.PAYMENT_FAILED;
	}

	public void cancel() {
		if (status != ReservationStatus.HELD && status != ReservationStatus.PAID) {
			throw new DomainRuleViolation("Only held or paid reservations can be cancelled");
		}
		status = ReservationStatus.CANCELLED;
	}

	public int seatCount() {
		return seats.size();
	}

	private void ensureSeatsBelongTo(Screening screening) {
		for (SeatCode seat : seats) {
			if (!screening.hasSeat(seat)) {
				throw new DomainRuleViolation("Reserved seat must belong to the screening auditorium");
			}
		}
	}
}
