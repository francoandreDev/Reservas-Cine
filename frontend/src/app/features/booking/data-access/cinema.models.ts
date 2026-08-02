export type ReservationStatus = 'HELD' | 'PAID' | 'PAYMENT_FAILED' | 'EXPIRED' | 'CANCELLED';
export type BookingStep = 'showtimes' | 'seats' | 'checkout';
export type FeedbackKind = 'info' | 'success' | 'warning' | 'error' | 'loading';
export type SeatState = 'available' | 'selected' | 'own-held' | 'other-held' | 'own-paid' | 'other-paid';

export interface UserProfile {
  id: string;
  name: string;
  initials: string;
  accent: string;
}

export interface ScreeningDetails {
  id: string;
  movieTitle: string;
  auditoriumName: string;
  startsAt: string;
  endsAt: string;
  seats: string[];
}

export interface ReservationDetails {
  id: string;
  customerId: string;
  seats: string[];
  expiresAt: string;
  status: ReservationStatus;
}

export interface ReservationWorkspace {
  showtimes: MovieShowtimeGroup[];
  screening: ScreeningDetails;
  reservations: ReservationDetails[];
  analytics: AnalyticsOverview;
}

export interface MovieShowtimeGroup {
  movieTitle: string;
  showtimes: ShowtimeDetails[];
}

export interface MovieCardView extends MovieShowtimeGroup {
  posterUrl: string;
  genreHint: string;
}

export interface ShowtimeDetails {
  id: string;
  auditoriumName: string;
  startsAt: string;
  endsAt: string;
  totalSeats: number;
  reservedSeats: number;
}

export interface ReservationRequest {
  screeningId: string;
  customerId: string;
  customerName: string;
  seats: string[];
}

export interface ReleaseExpiredResponse {
  releasedSeats: number;
}

export interface ApiProblem {
  title?: string;
  detail?: string;
}

export interface SeatRowView {
  label: string;
  seats: SeatView[];
}

export interface SeatView {
  code: string;
  state: SeatState;
  ownerLabel: string;
  statusLabel: string;
}

export interface AnalyticsOverview {
  totalSeats: number;
  heldSeats: number;
  paidSeats: number;
  availableSeats: number;
  byMovie: AnalyticsGroup[];
  byAuditorium: AnalyticsGroup[];
  byUser: AnalyticsGroup[];
  byShowtime: ShowtimeAnalytics[];
}

export interface AnalyticsGroup {
  label: string;
  totalSeats: number;
  heldSeats: number;
  paidSeats: number;
}

export interface ShowtimeAnalytics {
  screeningId: string;
  movieTitle: string;
  auditoriumName: string;
  startsAt: string;
  totalSeats: number;
  heldSeats: number;
  paidSeats: number;
}
