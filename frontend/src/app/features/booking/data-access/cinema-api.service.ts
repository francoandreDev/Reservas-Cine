import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import {
  MovieShowtimeGroup,
  ReleaseExpiredResponse,
  ReservationDetails,
  ReservationRequest,
  ReservationWorkspace,
} from './cinema.models';

@Injectable({ providedIn: 'root' })
export class CinemaApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://127.0.0.1:8081/api/v1/cinema';

  findShowtimes() {
    return this.http.get<MovieShowtimeGroup[]>(`${this.baseUrl}/showtimes`);
  }

  findWorkspace(screeningId?: string) {
    const url = screeningId ? `${this.baseUrl}/workspace/${screeningId}` : `${this.baseUrl}/workspace`;
    return this.http.get<ReservationWorkspace>(url);
  }

  reserve(request: ReservationRequest) {
    return this.http.post<ReservationDetails>(`${this.baseUrl}/reservations`, request);
  }

  pay(reservationId: string) {
    return this.http.post<ReservationDetails>(
      `${this.baseUrl}/reservations/${reservationId}/payment-success`,
      {},
    );
  }

  cancel(reservationId: string) {
    return this.http.post<ReservationDetails>(
      `${this.baseUrl}/reservations/${reservationId}/cancel`,
      {},
    );
  }

  releaseExpired() {
    return this.http.post<ReleaseExpiredResponse>(`${this.baseUrl}/reservations/release-expired`, {});
  }
}
