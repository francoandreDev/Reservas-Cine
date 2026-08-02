package com.frnco.reservas.infrastructure.event;

import com.frnco.reservas.application.event.DomainEventHandler;
import com.frnco.reservas.domain.event.DomainEvent;
import com.frnco.reservas.domain.event.ReservationPaid;
import com.frnco.reservas.domain.event.ReservationRequested;
import java.util.concurrent.atomic.AtomicInteger;

public final class ReservationStatisticsHandler implements DomainEventHandler {

	private final AtomicInteger requestedReservations = new AtomicInteger();
	private final AtomicInteger paidReservations = new AtomicInteger();

	@Override
	public void handle(DomainEvent event) {
		if (event instanceof ReservationRequested) {
			requestedReservations.incrementAndGet();
		}
		if (event instanceof ReservationPaid) {
			paidReservations.incrementAndGet();
		}
	}

	public int requestedReservations() {
		return requestedReservations.get();
	}

	public int paidReservations() {
		return paidReservations.get();
	}
}
