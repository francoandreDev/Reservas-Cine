import { Component, inject } from '@angular/core';
import { ActiveReservationsComponent } from '../ui/active-reservations.component';
import { AnalyticsPageComponent } from '../ui/analytics-page.component';
import { BookingStepperComponent } from '../ui/booking-stepper.component';
import { CheckoutPageComponent } from '../ui/checkout-page.component';
import { FeedbackMessageComponent } from '../ui/feedback-message.component';
import { SeatSelectionPageComponent } from '../ui/seat-selection-page.component';
import { ShowtimesPageComponent } from '../ui/showtimes-page.component';
import { ThemeToggleComponent } from '../ui/theme-toggle.component';
import { UserAccountSelectorComponent } from '../ui/user-account-selector.component';
import { WelcomePageComponent } from '../ui/welcome-page.component';
import { BookingStep } from '../data-access/cinema.models';
import { CinemaWorkspaceStore } from '../data-access/cinema-workspace.store';

type BookingView = 'home' | 'booking' | 'analytics';

@Component({
  selector: 'app-booking-page',
  imports: [
    ActiveReservationsComponent,
    AnalyticsPageComponent,
    BookingStepperComponent,
    CheckoutPageComponent,
    FeedbackMessageComponent,
    SeatSelectionPageComponent,
    ShowtimesPageComponent,
    ThemeToggleComponent,
    UserAccountSelectorComponent,
    WelcomePageComponent,
  ],
  templateUrl: './booking-page.component.html',
  styleUrl: './booking-page.component.scss',
  providers: [CinemaWorkspaceStore],
})
export class BookingPageComponent {
  protected readonly store = inject(CinemaWorkspaceStore);
  protected currentView: BookingView = 'home';

  constructor() {
    this.store.refreshWorkspace();
  }

  protected openStep(step: BookingStep) {
    if (step === 'showtimes') {
      this.store.goToShowtimes();
      return;
    }
    if (step === 'seats') {
      this.store.goToSeats();
      return;
    }
    this.store.goToCheckout();
  }

  protected openBooking() {
    this.currentView = 'booking';
    this.store.goToShowtimes();
  }

  protected openAnalytics() {
    this.currentView = 'analytics';
    this.store.goToAnalytics();
  }

  protected goHome() {
    this.currentView = 'home';
    this.store.setFeedbackMessage('Listo. Elige qué quieres hacer ahora.', 'info');
  }

  protected updateCustomerName(customerName: string) {
    this.store.customerName.set(customerName);
  }

  protected formatDate(value: string) {
    return new Intl.DateTimeFormat('es-PE', {
      dateStyle: 'medium',
      timeStyle: 'short',
    }).format(new Date(value));
  }

  protected formatTime(value: string) {
    return new Intl.DateTimeFormat('es-PE', {
      hour: '2-digit',
      minute: '2-digit',
    }).format(new Date(value));
  }
}
