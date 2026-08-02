package com.frnco.reservas.infrastructure.event;

import com.frnco.reservas.domain.event.ReservationRequested;

public interface ReservationEmailSender {

	void sendReservationRequested(ReservationRequested event);
}
