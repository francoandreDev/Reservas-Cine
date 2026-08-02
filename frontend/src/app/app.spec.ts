import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { App } from './app';
import { ReservationWorkspace } from './features/booking/data-access/cinema.models';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
  });

  afterEach(() => {
    TestBed.inject(HttpTestingController).verify();
    localStorage.clear();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render the cinema reservation workspace', async () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Reserva tu función');
    expect(compiled.textContent).toContain('Cómo funciona');
    expect(compiled.textContent).toContain('Tu reserva dura 15 minutos');
    expect(compiled.textContent).toContain('Reservar entradas');
    expect(compiled.textContent).toContain('Ver estadísticas');
  });

  it('should navigate from welcome into reservations page', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    openBooking(fixture.nativeElement);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Compra tus entradas');
    expect(compiled.textContent).toContain('Funciones disponibles hoy');
    expect(compiled.textContent).toContain('Interestelar');
    expect(compiled.textContent).toContain('Duna: Parte Dos');
    expect(compiled.textContent).toContain('Cartelera actualizada');
    expect(compiled.querySelectorAll('.movie-poster').length).toBe(2);
    expect(compiled.textContent).not.toContain('Resumen de ocupación');
  });

  it('should switch between light and dark theme', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    clickButton(fixture.nativeElement, 'Claro');
    fixture.detectChanges();

    expect(document.documentElement.dataset['theme']).toBe('dark');
    expect(localStorage.getItem('reservas-theme')).toBe('dark');
  });

  it('should switch the active reservation account', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    clickButton(fixture.nativeElement, 'Lucía');
    fixture.detectChanges();
    openBooking(fixture.nativeElement);
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Elegir asientos');
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'A1');
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Continuar');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Lucía');
    expect(fixture.nativeElement.textContent).toContain('Aún no hay reservas activas');
  });

  it('should select an available seat', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    openBooking(fixture.nativeElement);
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Elegir asientos');
    fixture.detectChanges();

    const seat = Array.from<HTMLButtonElement>(fixture.nativeElement.querySelectorAll('button')).find(
      (button) => button.textContent?.trim() === 'A1',
    );

    seat?.click();
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('A1');
    expect(seat?.classList.contains('selected')).toBe(true);
  });

  it('should distinguish own and other reserved seats', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    openBooking(fixture.nativeElement);
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Elegir asientos');
    fixture.detectChanges();

    const ownHeldSeat = findButton(fixture.nativeElement, 'A6');
    const otherPaidSeat = findButton(fixture.nativeElement, 'A5');

    expect(ownHeldSeat?.classList.contains('own-held')).toBe(true);
    expect(ownHeldSeat?.getAttribute('title')).toContain('Tu reserva');
    expect(otherPaidSeat?.classList.contains('other-paid')).toBe(true);
    expect(otherPaidSeat?.getAttribute('title')).toContain('Pagado');
  });

  it('should open reservations tab when the selected user has active reservations', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    openBooking(fixture.nativeElement);
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Reserva');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Tus reservas activas');
    expect(fixture.nativeElement.textContent).toContain('A6');
  });

  it('should move selected seats into checkout', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    openBooking(fixture.nativeElement);
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Elegir asientos');
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'A1');
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Continuar');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Confirma tus entradas');
    expect(fixture.nativeElement.textContent).toContain('A1');
  });

  it('should load the selected showtime workspace', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    openBooking(fixture.nativeElement);
    fixture.detectChanges();
    const dunaShowtime = Array.from<HTMLButtonElement>(fixture.nativeElement.querySelectorAll('.showtime-button')).find(
      (button) => button.textContent?.includes('Sala 1'),
    );

    dunaShowtime?.click();
    flushWorkspace('55555555-5555-5555-5555-555555555555', dunaWorkspaceFixture);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Duna: Parte Dos');
    expect(fixture.nativeElement.textContent).toContain('Sala 1');
  });

  it('should render occupancy analytics', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    clickButton(fixture.nativeElement, 'Ver estadísticas');
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Resumen de ocupación');
    expect(fixture.nativeElement.textContent).toContain('Ocupación circular');
    expect(fixture.nativeElement.textContent).toContain('Por película');
    expect(fixture.nativeElement.textContent).toContain('Por usuario');
    expect(fixture.nativeElement.textContent).toContain('Franco');
    expect(fixture.nativeElement.querySelectorAll('.donut').length).toBeGreaterThan(1);
    expect(fixture.nativeElement.textContent).toContain('Volver al inicio');
  });

  it('should return from reservations and analytics to welcome page', () => {
    const fixture = TestBed.createComponent(App);
    flushWorkspace();
    fixture.detectChanges();

    openBooking(fixture.nativeElement);
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Volver al inicio');
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Reserva tu función');

    clickButton(fixture.nativeElement, 'Ver estadísticas');
    fixture.detectChanges();
    clickButton(fixture.nativeElement, 'Volver al inicio');
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Reservar entradas');
  });
});

function clickButton(root: HTMLElement, label: string) {
  findButton(root, label)?.click();
}

function openBooking(root: HTMLElement) {
  clickButton(root, 'Reservar entradas');
}

function findButton(root: HTMLElement, label: string) {
  const button = Array.from<HTMLButtonElement>(root.querySelectorAll('button')).find(
    (candidate) => candidate.textContent?.includes(label),
  );
  return button;
}

function flushWorkspace(screeningId?: string, workspace: ReservationWorkspace = workspaceFixture) {
  const http = TestBed.inject(HttpTestingController);
  const url = screeningId
    ? `http://127.0.0.1:8081/api/v1/cinema/workspace/${screeningId}`
    : 'http://127.0.0.1:8081/api/v1/cinema/workspace';
  http.expectOne(url).flush(workspace);
}

const workspaceFixture: ReservationWorkspace = {
  showtimes: [
    {
      movieTitle: 'Interestelar',
      showtimes: [
        {
          id: '22222222-2222-2222-2222-222222222222',
          auditoriumName: 'Sala 3',
          startsAt: '2026-08-02T23:00:00Z',
          endsAt: '2026-08-03T01:49:00Z',
          totalSeats: 6,
          reservedSeats: 2,
        },
      ],
    },
    {
      movieTitle: 'Duna: Parte Dos',
      showtimes: [
        {
          id: '55555555-5555-5555-5555-555555555555',
          auditoriumName: 'Sala 1',
          startsAt: '2026-08-03T00:00:00Z',
          endsAt: '2026-08-03T02:46:00Z',
          totalSeats: 6,
          reservedSeats: 0,
        },
      ],
    },
  ],
  screening: {
    id: '22222222-2222-2222-2222-222222222222',
    movieTitle: 'Interestelar',
    auditoriumName: 'Sala 3',
    startsAt: '2026-08-02T23:00:00Z',
    endsAt: '2026-08-03T01:49:00Z',
    seats: ['A1', 'A2', 'A3', 'A4', 'A5', 'A6'],
  },
  reservations: [
    {
      id: '33333333-3333-3333-3333-333333333333',
      customerId: '44444444-4444-4444-4444-444444444444',
      seats: ['A6'],
      expiresAt: '2026-08-02T23:15:00Z',
      status: 'HELD',
    },
    {
      id: '77777777-7777-7777-7777-777777777777',
      customerId: '66666666-2222-4444-8888-999999999999',
      seats: ['A5'],
      expiresAt: '2026-08-02T23:15:00Z',
      status: 'PAID',
    },
  ],
  analytics: {
    totalSeats: 12,
    heldSeats: 1,
    paidSeats: 1,
    availableSeats: 10,
    byMovie: [
      {
        label: 'Interestelar',
        totalSeats: 6,
        heldSeats: 1,
        paidSeats: 1,
      },
      {
        label: 'Duna: Parte Dos',
        totalSeats: 6,
        heldSeats: 0,
        paidSeats: 0,
      },
    ],
    byAuditorium: [
      {
        label: 'Sala 3',
        totalSeats: 6,
        heldSeats: 1,
        paidSeats: 1,
      },
      {
        label: 'Sala 1',
        totalSeats: 6,
        heldSeats: 0,
        paidSeats: 0,
      },
    ],
    byUser: [
      {
        label: '44444444-4444-4444-4444-444444444444',
        totalSeats: 1,
        heldSeats: 1,
        paidSeats: 0,
      },
      {
        label: '66666666-2222-4444-8888-999999999999',
        totalSeats: 1,
        heldSeats: 0,
        paidSeats: 1,
      },
    ],
    byShowtime: [
      {
        screeningId: '22222222-2222-2222-2222-222222222222',
        movieTitle: 'Interestelar',
        auditoriumName: 'Sala 3',
        startsAt: '2026-08-02T23:00:00Z',
        totalSeats: 6,
        heldSeats: 1,
        paidSeats: 1,
      },
    ],
  },
};

const dunaWorkspaceFixture: ReservationWorkspace = {
  ...workspaceFixture,
  screening: {
    id: '55555555-5555-5555-5555-555555555555',
    movieTitle: 'Duna: Parte Dos',
    auditoriumName: 'Sala 1',
    startsAt: '2026-08-03T00:00:00Z',
    endsAt: '2026-08-03T02:46:00Z',
    seats: ['A1', 'A2', 'A3', 'A4', 'A5', 'A6'],
  },
  reservations: [],
};
