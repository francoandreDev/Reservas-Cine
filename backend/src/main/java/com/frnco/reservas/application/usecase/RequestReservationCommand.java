package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.Customer;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.SeatCode;
import java.util.List;
import java.util.Objects;

public record RequestReservationCommand(Screening screening, Customer customer, List<SeatCode> seats) {

	public RequestReservationCommand {
		Objects.requireNonNull(screening, "Screening is required");
		Objects.requireNonNull(customer, "Customer is required");
		seats = List.copyOf(Objects.requireNonNull(seats, "Seats are required"));
	}
}
