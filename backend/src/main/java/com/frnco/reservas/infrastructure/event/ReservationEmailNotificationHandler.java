package com.frnco.reservas.infrastructure.event;

import com.frnco.reservas.application.event.DomainEventHandler;
import com.frnco.reservas.domain.event.DomainEvent;
import com.frnco.reservas.domain.event.ReservationRequested;

public final class ReservationEmailNotificationHandler implements DomainEventHandler {

	private final ReservationEmailSender emailSender;

	public ReservationEmailNotificationHandler(ReservationEmailSender emailSender) {
		this.emailSender = java.util.Objects.requireNonNull(emailSender, "Email sender is required");
	}

	@Override
	public void handle(DomainEvent event) {
		if (event instanceof ReservationRequested reservationRequested) {
			emailSender.sendReservationRequested(reservationRequested);
		}
	}
}
