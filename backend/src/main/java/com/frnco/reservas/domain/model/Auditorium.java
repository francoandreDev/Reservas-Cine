package com.frnco.reservas.domain.model;

import java.util.List;
import java.util.Objects;

public final class Auditorium {

	private final AuditoriumId id;
	private final String name;
	private final List<Seat> seats;

	public Auditorium(AuditoriumId id, String name, List<Seat> seats) {
		this.id = Objects.requireNonNull(id, "Auditorium id is required");
		Objects.requireNonNull(name, "Auditorium name is required");
		if (name.isBlank()) {
			throw new IllegalArgumentException("Auditorium name cannot be blank");
		}
		this.name = name.trim();
		this.seats = List.copyOf(Objects.requireNonNull(seats, "Auditorium seats are required"));
	}

	public AuditoriumId id() {
		return id;
	}

	public String name() {
		return name;
	}

	public List<Seat> seats() {
		return seats;
	}

	public boolean hasSeat(SeatCode seatCode) {
		return seats.stream().anyMatch(seat -> seat.hasCode(seatCode));
	}
}
