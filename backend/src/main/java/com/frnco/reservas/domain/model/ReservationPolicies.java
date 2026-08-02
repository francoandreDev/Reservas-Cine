package com.frnco.reservas.domain.model;

import java.util.List;
import java.util.Objects;

public final class ReservationPolicies implements ReservationPolicy {

	private final List<ReservationPolicy> policies;

	public ReservationPolicies(List<ReservationPolicy> policies) {
		this.policies = List.copyOf(Objects.requireNonNull(policies, "Reservation policies are required"));
	}

	public static ReservationPolicies none() {
		return new ReservationPolicies(List.of());
	}

	@Override
	public void validate(Customer customer, List<SeatCode> requestedSeats) {
		for (ReservationPolicy policy : policies) {
			policy.validate(customer, requestedSeats);
		}
	}
}
