package com.frnco.reservas.domain.model;

import java.util.Objects;

public final class Screening {

	private final ScreeningId id;
	private final MovieTitle movieTitle;
	private final Auditorium auditorium;
	private final ScreeningSchedule schedule;

	public Screening(ScreeningId id, MovieTitle movieTitle, Auditorium auditorium, ScreeningSchedule schedule) {
		this.id = Objects.requireNonNull(id, "Screening id is required");
		this.movieTitle = Objects.requireNonNull(movieTitle, "Movie title is required");
		this.auditorium = Objects.requireNonNull(auditorium, "Auditorium is required");
		this.schedule = Objects.requireNonNull(schedule, "Screening schedule is required");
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
}
