import { Component, EventEmitter, Input, Output } from '@angular/core';
import { AnalyticsOverview } from '../data-access/cinema.models';

@Component({
  selector: 'app-welcome-page',
  templateUrl: './welcome-page.component.html',
  styleUrl: './welcome-page.component.scss',
})
export class WelcomePageComponent {
  @Input() analytics: AnalyticsOverview | null = null;
  @Input() apiOnline = false;
  @Output() bookingSelected = new EventEmitter<void>();
  @Output() analyticsSelected = new EventEmitter<void>();
}
