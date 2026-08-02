package com.frnco.reservas.interfaces.rest.cinema;

import com.frnco.reservas.application.usecase.CancelReservationUseCase;
import com.frnco.reservas.application.usecase.PaymentResult;
import com.frnco.reservas.application.usecase.PersistentRequestReservationUseCase;
import com.frnco.reservas.application.usecase.RegisterPaymentResultCommand;
import com.frnco.reservas.application.usecase.RegisterPaymentResultUseCase;
import com.frnco.reservas.application.usecase.ReleaseExpiredReservationsUseCase;
import com.frnco.reservas.application.usecase.RequestReservationByIdCommand;
import com.frnco.reservas.application.usecase.ReservationWorkspace;
import com.frnco.reservas.application.usecase.ReservationWorkspaceQuery;
import com.frnco.reservas.domain.model.Customer;
import com.frnco.reservas.domain.model.CustomerId;
import com.frnco.reservas.domain.model.DomainRuleViolation;
import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.ReservationId;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.SeatCode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cinema")
public class CinemaReservationController {

	private final ReservationWorkspaceQuery workspaceQuery;
	private final PersistentRequestReservationUseCase requestReservation;
	private final RegisterPaymentResultUseCase registerPaymentResult;
	private final CancelReservationUseCase cancelReservation;
	private final ReleaseExpiredReservationsUseCase releaseExpiredReservations;

	public CinemaReservationController(
			ReservationWorkspaceQuery workspaceQuery,
			PersistentRequestReservationUseCase requestReservation,
			RegisterPaymentResultUseCase registerPaymentResult,
			CancelReservationUseCase cancelReservation,
			ReleaseExpiredReservationsUseCase releaseExpiredReservations) {
		this.workspaceQuery = workspaceQuery;
		this.requestReservation = requestReservation;
		this.registerPaymentResult = registerPaymentResult;
		this.cancelReservation = cancelReservation;
		this.releaseExpiredReservations = releaseExpiredReservations;
	}

	@GetMapping("/workspace")
	public ReservationWorkspace workspace() {
		return workspaceQuery.findWorkspace(new ScreeningId(workspaceQuery.findShowtimes().getFirst().showtimes().getFirst().id()));
	}

	@GetMapping("/workspace/{screeningId}")
	public ReservationWorkspace workspace(@PathVariable UUID screeningId) {
		return workspaceQuery.findWorkspace(new ScreeningId(screeningId));
	}

	@GetMapping("/showtimes")
	public List<ReservationWorkspace.MovieShowtimeGroup> showtimes() {
		return workspaceQuery.findShowtimes();
	}

	@PostMapping("/reservations")
	@ResponseStatus(HttpStatus.CREATED)
	public ReservationResponse reserve(@Valid @RequestBody ReservationRequest request) {
		Reservation reservation = requestReservation.execute(new RequestReservationByIdCommand(
				new ScreeningId(request.screeningId()),
				new Customer(new CustomerId(request.customerId()), request.customerName()),
				request.seats().stream().map(SeatCode::new).toList()));
		return ReservationResponse.from(reservation);
	}

	@PostMapping("/reservations/{reservationId}/payment-success")
	public ReservationResponse pay(@PathVariable UUID reservationId) {
		Reservation reservation = registerPaymentResult.execute(new RegisterPaymentResultCommand(
				new ReservationId(reservationId),
				PaymentResult.SUCCESS,
				OffsetDateTime.now()));
		return ReservationResponse.from(reservation);
	}

	@PostMapping("/reservations/{reservationId}/cancel")
	public ReservationResponse cancel(@PathVariable UUID reservationId) {
		return ReservationResponse.from(cancelReservation.execute(new ReservationId(reservationId)));
	}

	@PostMapping("/reservations/release-expired")
	public ReleaseExpiredResponse releaseExpired() {
		return new ReleaseExpiredResponse(releaseExpiredReservations.execute(OffsetDateTime.now()));
	}

	@ExceptionHandler(DomainRuleViolation.class)
	@ResponseStatus(HttpStatus.CONFLICT)
	ProblemDetail handleDomainRuleViolation(DomainRuleViolation exception) {
		ProblemDetail detail = ProblemDetail.forStatus(HttpStatus.CONFLICT);
		detail.setTitle("La reserva no puede completarse");
		detail.setDetail(exception.getMessage());
		return detail;
	}

	public record ReservationRequest(
			@jakarta.validation.constraints.NotNull UUID screeningId,
			@jakarta.validation.constraints.NotNull UUID customerId,
			@NotBlank String customerName,
			@NotEmpty List<@NotBlank String> seats) {
	}

	public record ReservationResponse(
			UUID id,
			UUID screeningId,
			UUID customerId,
			List<String> seats,
			OffsetDateTime expiresAt,
			String status) {

		static ReservationResponse from(Reservation reservation) {
			return new ReservationResponse(
					reservation.id().value(),
					reservation.screeningId().value(),
					reservation.customerId().value(),
					reservation.seats().stream().map(SeatCode::value).toList(),
					reservation.expiresAt(),
					reservation.status().name());
		}
	}

	public record ReleaseExpiredResponse(int releasedSeats) {
	}
}
