package com.frnco.reservas.application.usecase;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public record ReservationWorkspace(
		List<MovieShowtimeGroup> showtimes,
		ScreeningDetails screening,
		List<ReservationDetails> reservations,
		AnalyticsOverview analytics) {

	public record MovieShowtimeGroup(
			String movieTitle,
			List<ShowtimeDetails> showtimes) {
	}

	public record ShowtimeDetails(
			UUID id,
			String auditoriumName,
			OffsetDateTime startsAt,
			OffsetDateTime endsAt,
			int totalSeats,
			int reservedSeats) {
	}

	public record ScreeningDetails(
			UUID id,
			String movieTitle,
			String auditoriumName,
			OffsetDateTime startsAt,
			OffsetDateTime endsAt,
			List<String> seats) {
	}

	public record ReservationDetails(
			UUID id,
			UUID customerId,
			List<String> seats,
			OffsetDateTime expiresAt,
			String status) {
	}

	public record AnalyticsOverview(
			int totalSeats,
			int heldSeats,
			int paidSeats,
			int availableSeats,
			List<AnalyticsGroup> byMovie,
			List<AnalyticsGroup> byAuditorium,
			List<AnalyticsGroup> byUser,
			List<ShowtimeAnalytics> byShowtime) {
	}

	public record AnalyticsGroup(
			String label,
			int totalSeats,
			int heldSeats,
			int paidSeats) {
	}

	public record ShowtimeAnalytics(
			UUID screeningId,
			String movieTitle,
			String auditoriumName,
			OffsetDateTime startsAt,
			int totalSeats,
			int heldSeats,
			int paidSeats) {
	}
}
