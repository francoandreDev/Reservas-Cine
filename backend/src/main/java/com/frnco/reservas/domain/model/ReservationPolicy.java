package com.frnco.reservas.domain.model;

import java.util.List;

public interface ReservationPolicy {

	void validate(Customer customer, List<SeatCode> requestedSeats);
}
