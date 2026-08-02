import { HttpErrorResponse } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { finalize } from 'rxjs';
import { CinemaApiService } from './cinema-api.service';
import {
  ApiProblem,
  AnalyticsGroup,
  BookingStep,
  FeedbackKind,
  MovieCardView,
  MovieShowtimeGroup,
  ReservationDetails,
  ReservationStatus,
  ReservationWorkspace,
  SeatRowView,
  UserProfile,
} from './cinema.models';

const USER_PROFILES: UserProfile[] = [
  {
    id: '44444444-4444-4444-4444-444444444444',
    name: 'Franco',
    initials: 'FR',
    accent: '#0b7a75',
  },
  {
    id: '55555555-1111-4444-8888-999999999999',
    name: 'Lucía',
    initials: 'LU',
    accent: '#8b5cf6',
  },
  {
    id: '66666666-2222-4444-8888-999999999999',
    name: 'Mateo',
    initials: 'MA',
    accent: '#d97706',
  },
];

@Injectable()
export class CinemaWorkspaceStore {
  private readonly cinemaApi = inject(CinemaApiService);

  readonly workspace = signal<ReservationWorkspace | null>(null);
  readonly showtimes = signal<MovieShowtimeGroup[]>([]);
  readonly selectedScreeningId = signal<string | null>(null);
  readonly selectedSeats = signal<string[]>([]);
  readonly customerName = signal('Franco');
  readonly userProfiles = signal<UserProfile[]>(USER_PROFILES);
  readonly selectedUserId = signal(USER_PROFILES[0].id);
  readonly currentStep = signal<BookingStep>('showtimes');
  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly feedback = signal('Cargando cartelera...');
  readonly feedbackKind = signal<FeedbackKind>('loading');
  readonly apiOnline = signal(false);

  readonly blockingReservations = computed(() =>
    this.workspace()?.reservations.filter((reservation) => this.blocksSeat(reservation.status)) ?? [],
  );
  readonly activeReservations = computed(() =>
    this.blockingReservations().filter((reservation) => reservation.customerId === this.selectedUserId()),
  );
  readonly reservedSeatCodes = computed(() => {
    const reserved = new Set<string>();
    for (const reservation of this.blockingReservations()) {
      for (const seat of reservation.seats) {
        reserved.add(seat);
      }
    }
    return reserved;
  });
  readonly movieCards = computed<MovieCardView[]>(() =>
    this.showtimes().map((movie) => ({
      ...movie,
      posterUrl: this.posterUrlFor(movie.movieTitle),
      genreHint: this.genreHintFor(movie.movieTitle),
    })),
  );
  readonly selectedMovieCard = computed(() =>
    this.movieCards().find((movie) => movie.movieTitle === this.workspace()?.screening.movieTitle) ?? null,
  );
  readonly analytics = computed(() => this.workspace()?.analytics ?? null);
  readonly analyticsByUser = computed<AnalyticsGroup[]>(() =>
    this.analytics()?.byUser.map((group) => ({
      ...group,
      label: this.userNameFor(group.label),
    })) ?? [],
  );
  readonly availableSeats = computed(() => (this.workspace()?.screening.seats.length ?? 0) - this.reservedSeatCodes().size);
  readonly canContinueToSeats = computed(() => this.selectedScreeningId() !== null && !this.loading());
  readonly canContinueToCheckout = computed(() => this.selectedSeats().length > 0 || this.activeReservations().length > 0);
  readonly seatRows = computed<SeatRowView[]>(() => {
    const rows = new Map<string, SeatRowView['seats']>();
    for (const seat of this.workspace()?.screening.seats ?? []) {
      const row = seat.slice(0, 1);
      rows.set(row, [...(rows.get(row) ?? []), this.seatView(seat)]);
    }
    return Array.from(rows.entries()).map(([label, seats]) => ({ label, seats }));
  });

  refreshWorkspace() {
    this.loading.set(true);
    this.setFeedback('Sincronizando cartelera y asientos...', 'loading');
    this.cinemaApi
      .findWorkspace(this.selectedScreeningId() ?? undefined)
      .pipe(finalize(() => this.loading.set(false)))
      .subscribe({
        next: (workspace) => {
          this.workspace.set(workspace);
          this.showtimes.set(workspace.showtimes);
          this.selectedScreeningId.set(workspace.screening.id);
          this.apiOnline.set(true);
          this.selectedSeats.update((seats) => seats.filter((seat) => !this.reservedSeatCodes().has(seat)));
          this.setFeedback('Listo. La disponibilidad está actualizada.', 'success');
        },
        error: (error: HttpErrorResponse) => {
          this.apiOnline.set(false);
          this.setFeedback(this.errorMessage(error), 'error');
        },
      });
  }

  selectScreening(screeningId: string) {
    if (this.selectedScreeningId() === screeningId || this.saving()) {
      return;
    }
    this.selectedScreeningId.set(screeningId);
    this.selectedSeats.set([]);
    this.setFeedback('Cargando sala y asientos para la función elegida...', 'loading');
    this.refreshWorkspace();
  }

  selectUser(userId: string) {
    const profile = this.userProfiles().find((candidate) => candidate.id === userId);
    if (!profile) {
      return;
    }
    this.selectedUserId.set(profile.id);
    this.customerName.set(profile.name);
    this.setFeedback(`Ahora estás reservando como ${profile.name}.`, 'info');
  }

  goToShowtimes() {
    this.currentStep.set('showtimes');
    this.setFeedback('Puedes elegir otra película u horario.', 'info');
  }

  goToSeats() {
    if (this.canContinueToSeats()) {
      this.currentStep.set('seats');
      this.setFeedback('Elige tus asientos. Los ocupados están bloqueados.', 'info');
    }
  }

  goToCheckout() {
    if (this.canContinueToCheckout()) {
      this.currentStep.set('checkout');
      this.setFeedback(
        this.selectedSeats().length > 0 ? 'Revisa los datos antes de reservar.' : 'Estas son tus reservas activas.',
        'info',
      );
    }
  }

  goToAnalytics() {
    this.setFeedback('Estadísticas actualizadas con la ocupación disponible.', 'info');
  }

  setFeedbackMessage(message: string, kind: FeedbackKind) {
    this.setFeedback(message, kind);
  }

  occupancyPercent(totalSeats: number, heldSeats: number, paidSeats: number) {
    if (totalSeats === 0) {
      return 0;
    }
    return Math.round(((heldSeats + paidSeats) / totalSeats) * 100);
  }

  selectSeat(seat: string) {
    if (this.reservedSeatCodes().has(seat) || this.saving()) {
      this.setFeedback(`El asiento ${seat} no está disponible.`, 'warning');
      return;
    }
    const alreadySelected = this.selectedSeats().includes(seat);
    this.selectedSeats.update((seats) =>
      alreadySelected ? seats.filter((selected) => selected !== seat) : [...seats, seat],
    );
    this.setFeedback(
      alreadySelected ? `Quitaste el asiento ${seat}.` : `Agregaste el asiento ${seat}.`,
      alreadySelected ? 'info' : 'success',
    );
  }

  reserveSelectedSeats() {
    const customerName = this.customerName().trim();
    const seats = this.selectedSeats();
    const screeningId = this.workspace()?.screening.id;
    if (!customerName) {
      this.setFeedback('Ingresa el nombre para continuar.', 'warning');
      return;
    }
    if (!screeningId || seats.length === 0 || this.saving()) {
      this.setFeedback('Selecciona al menos un asiento disponible.', 'warning');
      return;
    }
    this.saving.set(true);
    this.setFeedback('Estamos guardando tu reserva temporal...', 'loading');
    this.cinemaApi
      .reserve({ screeningId, customerId: this.selectedUserId(), customerName, seats })
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.selectedSeats.set([]);
          this.currentStep.set('checkout');
          this.setFeedback('Reserva creada. Tienes 15 minutos para pagarla.', 'success');
          this.refreshWorkspace();
        },
        error: (error: HttpErrorResponse) => {
          this.setFeedback(this.errorMessage(error), 'error');
          this.refreshWorkspace();
        },
      });
  }

  pay(reservation: ReservationDetails) {
    this.runReservationAction(
      () => this.cinemaApi.pay(reservation.id),
      'Procesando pago de la reserva...',
      'Pago registrado. Tus asientos quedaron confirmados.',
    );
  }

  cancel(reservation: ReservationDetails) {
    this.runReservationAction(
      () => this.cinemaApi.cancel(reservation.id),
      'Cancelando reserva...',
      'Reserva cancelada. Los asientos volvieron a estar disponibles.',
    );
  }

  releaseExpired() {
    if (this.saving()) {
      return;
    }
    this.saving.set(true);
    this.setFeedback('Buscando reservas vencidas...', 'loading');
    this.cinemaApi
      .releaseExpired()
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: (response) => {
          this.setFeedback(`Asientos liberados: ${response.releasedSeats}.`, 'success');
          this.refreshWorkspace();
        },
        error: (error: HttpErrorResponse) => this.setFeedback(this.errorMessage(error), 'error'),
      });
  }

  statusLabel(status: ReservationStatus) {
    const labels: Record<ReservationStatus, string> = {
      HELD: 'Temporal',
      PAID: 'Pagada',
      PAYMENT_FAILED: 'Pago fallido',
      EXPIRED: 'Vencida',
      CANCELLED: 'Cancelada',
    };
    return labels[status];
  }

  private seatView(seat: string) {
    if (this.selectedSeats().includes(seat)) {
      return { code: seat, state: 'selected' as const, ownerLabel: 'Tú', statusLabel: 'Elegido' };
    }
    const reservation = this.blockingReservations().find((candidate) => candidate.seats.includes(seat));
    if (!reservation) {
      return { code: seat, state: 'available' as const, ownerLabel: 'Disponible', statusLabel: 'Libre' };
    }
    const ownSeat = reservation.customerId === this.selectedUserId();
    if (reservation.status === 'PAID') {
      return {
        code: seat,
        state: ownSeat ? ('own-paid' as const) : ('other-paid' as const),
        ownerLabel: ownSeat ? 'Tu compra' : this.userNameFor(reservation.customerId),
        statusLabel: 'Pagado',
      };
    }
    return {
      code: seat,
      state: ownSeat ? ('own-held' as const) : ('other-held' as const),
      ownerLabel: ownSeat ? 'Tu reserva' : this.userNameFor(reservation.customerId),
      statusLabel: 'Temporal',
    };
  }

  private runReservationAction(
    action: () => ReturnType<CinemaApiService['pay']>,
    pendingMessage: string,
    successMessage: string,
  ) {
    if (this.saving()) {
      return;
    }
    this.saving.set(true);
    this.setFeedback(pendingMessage, 'loading');
    action()
      .pipe(finalize(() => this.saving.set(false)))
      .subscribe({
        next: () => {
          this.setFeedback(successMessage, 'success');
          this.refreshWorkspace();
        },
        error: (error: HttpErrorResponse) => {
          this.setFeedback(this.errorMessage(error), 'error');
          this.refreshWorkspace();
        },
      });
  }

  private setFeedback(message: string, kind: FeedbackKind) {
    this.feedback.set(message);
    this.feedbackKind.set(kind);
  }

  private blocksSeat(status: ReservationStatus) {
    return status === 'HELD' || status === 'PAID';
  }

  private userNameFor(customerId: string) {
    return this.userProfiles().find((profile) => profile.id === customerId)?.name ?? 'Otro cliente';
  }

  private errorMessage(error: HttpErrorResponse) {
    const problem = error.error as ApiProblem | undefined;
    return problem?.detail ?? 'No se pudo completar la acción. Revisa que el backend esté corriendo.';
  }

  private posterUrlFor(movieTitle: string) {
    if (movieTitle.includes('Duna')) {
      return '/posters/dune-part-two.svg';
    }
    if (movieTitle.includes('Spider')) {
      return '/posters/spider-verse.svg';
    }
    if (movieTitle.includes('Matrix')) {
      return '/posters/matrix.svg';
    }
    return '/posters/interstellar.svg';
  }

  private genreHintFor(movieTitle: string) {
    if (movieTitle.includes('Spider')) {
      return 'Animación · Aventura';
    }
    if (movieTitle.includes('Duna')) {
      return 'Ciencia ficción · Épica';
    }
    if (movieTitle.includes('Matrix')) {
      return 'Acción · Ciencia ficción';
    }
    return 'Ciencia ficción · Drama';
  }
}
