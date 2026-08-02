package com.frnco.reservas.domain.model;

import java.util.List;
import java.util.Objects;

public final class MaximumTicketsPolicy implements ReservationPolicy {

	private final int maximumTickets;

	public MaximumTicketsPolicy(int maximumTickets) {
		if (maximumTickets < 1) {
			throw new IllegalArgumentException("Maximum tickets must be positive");
		}
		this.maximumTickets = maximumTickets;
	}

	@Override
	public void validate(Customer customer, List<SeatCode> requestedSeats) {
		Objects.requireNonNull(customer, "Customer is required");
		Objects.requireNonNull(requestedSeats, "Requested seats are required");
		if (requestedSeats.size() > maximumTickets) {
			throw new DomainRuleViolation("Reservation exceeds maximum tickets policy");
		}
	}

	public int maximumTickets() {
		return maximumTickets;
	}
}
