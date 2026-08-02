import { Component, EventEmitter, Input, Output } from '@angular/core';
import { BookingStep } from '../data-access/cinema.models';

@Component({
  selector: 'app-booking-stepper',
  template: `
    <nav class="stepper" aria-label="Proceso de compra">
      <button type="button" [class.active]="currentStep === 'showtimes'" (click)="stepSelected.emit('showtimes')">
        <span>1</span> Cartelera
      </button>
      <button type="button" [class.active]="currentStep === 'seats'" [disabled]="!canOpenSeats" (click)="stepSelected.emit('seats')">
        <span>2</span> Asientos
      </button>
      <button type="button" [class.active]="currentStep === 'checkout'" [disabled]="!canOpenCheckout" (click)="stepSelected.emit('checkout')">
        <span>3</span> Reserva
      </button>
    </nav>
  `,
  styleUrl: './booking-stepper.component.scss',
})
export class BookingStepperComponent {
  @Input({ required: true }) currentStep: BookingStep = 'showtimes';
  @Input() canOpenSeats = false;
  @Input() canOpenCheckout = false;
  @Output() stepSelected = new EventEmitter<BookingStep>();
}
