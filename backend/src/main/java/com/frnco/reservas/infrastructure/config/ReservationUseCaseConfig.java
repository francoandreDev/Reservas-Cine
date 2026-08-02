package com.frnco.reservas.infrastructure.config;

import com.frnco.reservas.application.usecase.CancelReservationUseCase;
import com.frnco.reservas.application.usecase.PersistentRequestReservationUseCase;
import com.frnco.reservas.application.usecase.RegisterPaymentResultUseCase;
import com.frnco.reservas.application.usecase.ReleaseExpiredReservationsUseCase;
import com.frnco.reservas.application.usecase.ScreeningReservationStore;
import com.frnco.reservas.domain.model.MaximumTicketsPolicy;
import com.frnco.reservas.domain.model.ReservationId;
import java.time.OffsetDateTime;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class ReservationUseCaseConfig {

	@Bean
	PersistentRequestReservationUseCase persistentRequestReservationUseCase(ScreeningReservationStore store) {
		return new PersistentRequestReservationUseCase(
				store,
				ReservationId::newId,
				() -> OffsetDateTime.now().plusMinutes(15),
				new MaximumTicketsPolicy(6));
	}

	@Bean
	RegisterPaymentResultUseCase registerPaymentResultUseCase(ScreeningReservationStore store) {
		return new RegisterPaymentResultUseCase(store);
	}

	@Bean
	CancelReservationUseCase cancelReservationUseCase(ScreeningReservationStore store) {
		return new CancelReservationUseCase(store);
	}

	@Bean
	ReleaseExpiredReservationsUseCase releaseExpiredReservationsUseCase(ScreeningReservationStore store) {
		return new ReleaseExpiredReservationsUseCase(store);
	}
}
