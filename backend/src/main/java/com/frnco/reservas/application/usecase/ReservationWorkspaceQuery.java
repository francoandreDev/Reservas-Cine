package com.frnco.reservas.application.usecase;

import com.frnco.reservas.domain.model.ScreeningId;
import java.util.List;

public interface ReservationWorkspaceQuery {

	List<ReservationWorkspace.MovieShowtimeGroup> findShowtimes();

	ReservationWorkspace findWorkspace(ScreeningId screeningId);
}
