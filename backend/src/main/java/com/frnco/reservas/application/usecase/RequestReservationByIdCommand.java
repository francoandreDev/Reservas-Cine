package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.Customer;
import com.frnco.reservas.domain.model.ScreeningId;
import com.frnco.reservas.domain.model.SeatCode;
import java.util.List;
import java.util.Objects;

public record RequestReservationByIdCommand(ScreeningId screeningId, Customer customer, List<SeatCode> seats) {

	public RequestReservationByIdCommand {
		Objects.requireNonNull(screeningId, "Screening id is required");
		Objects.requireNonNull(customer, "Customer is required");
		seats = List.copyOf(Objects.requireNonNull(seats, "Seats are required"));
	}
}
