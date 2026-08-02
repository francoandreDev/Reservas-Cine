package com.frnco.reservas.domain.model;

import java.util.List;
import java.util.Objects;

public final class Reservation {

	private final ReservationId id;
	private final ScreeningId screeningId;
	private final CustomerId customerId;
	private final List<SeatCode> seats;

	public Reservation(ReservationId id, ScreeningId screeningId, CustomerId customerId, List<SeatCode> seats) {
		this.id = Objects.requireNonNull(id, "Reservation id is required");
		this.screeningId = Objects.requireNonNull(screeningId, "Screening id is required");
		this.customerId = Objects.requireNonNull(customerId, "Customer id is required");
		this.seats = List.copyOf(Objects.requireNonNull(seats, "Reserved seats are required"));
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
}
