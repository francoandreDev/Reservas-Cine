import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ScreeningDetails } from '../data-access/cinema.models';
import { FeedbackMessageComponent } from './feedback-message.component';

@Component({
  selector: 'app-checkout-page',
  imports: [FeedbackMessageComponent],
  templateUrl: './checkout-page.component.html',
  styleUrl: './checkout-page.component.scss',
})
export class CheckoutPageComponent {
  @Input() screening: ScreeningDetails | null = null;
  @Input({ required: true }) customerName = '';
  @Input({ required: true }) selectedSeats: string[] = [];
  @Input() posterUrl = '';
  @Input() genreHint = '';
  @Input({ required: true }) saving = false;
  @Input({ required: true }) feedback = '';
  @Input({ required: true }) feedbackKind: FeedbackMessageComponent['kind'] = 'info';
  @Input({ required: true }) formatDate: (value: string) => string = (value) => value;
  @Output() customerNameChanged = new EventEmitter<string>();
  @Output() reserveSelected = new EventEmitter<void>();
  @Output() editSeats = new EventEmitter<void>();
}
