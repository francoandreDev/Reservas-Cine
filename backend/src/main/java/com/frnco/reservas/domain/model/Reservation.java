package com.frnco.reservas.domain.model;

import java.util.List;
import java.util.Objects;

public final class Reservation {

	private final ReservationId id;
	private final ScreeningId screeningId;
	private final CustomerId customerId;
	private final List<SeatCode> seats;

	Reservation(ReservationId id, ScreeningId screeningId, CustomerId customerId, List<SeatCode> seats) {
		this.id = Objects.requireNonNull(id, "Reservation id is required");
		this.screeningId = Objects.requireNonNull(screeningId, "Screening id is required");
		this.customerId = Objects.requireNonNull(customerId, "Customer id is required");
		this.seats = List.copyOf(Objects.requireNonNull(seats, "Reserved seats are required"));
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
			List<SeatCode> seats) {
		Objects.requireNonNull(screening, "Screening is required");
		Objects.requireNonNull(customer, "Customer is required");
		Reservation reservation = new Reservation(id, screening.id(), customer.id(), seats);
		reservation.ensureSeatsBelongTo(screening);
		return reservation;
	}

	public static Reservation restore(ReservationId id, ScreeningId screeningId, CustomerId customerId, List<SeatCode> seats) {
		return new Reservation(id, screeningId, customerId, seats);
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

	public boolean includesSeat(SeatCode seatCode) {
		return seats.contains(seatCode);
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
