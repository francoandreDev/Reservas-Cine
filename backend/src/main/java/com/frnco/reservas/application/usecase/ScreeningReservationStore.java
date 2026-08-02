package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.Reservation;
import com.frnco.reservas.domain.model.Screening;
import com.frnco.reservas.domain.model.ScreeningId;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface ScreeningReservationStore {

	Optional<Screening> findScreening(ScreeningId screeningId);

	void appendReservation(Reservation reservation);

	int releaseExpiredReservations(OffsetDateTime now);
}
