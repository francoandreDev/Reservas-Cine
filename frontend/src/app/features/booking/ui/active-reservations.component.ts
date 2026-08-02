import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ReservationDetails } from '../data-access/cinema.models';

@Component({
  selector: 'app-active-reservations',
  templateUrl: './active-reservations.component.html',
  styleUrl: './active-reservations.component.scss',
})
export class ActiveReservationsComponent {
  @Input({ required: true }) reservations: ReservationDetails[] = [];
  @Input({ required: true }) saving = false;
  @Input({ required: true }) formatDate: (value: string) => string = (value) => value;
  @Input({ required: true }) statusLabel: (status: ReservationDetails['status']) => string = (status) => status;
  @Output() paySelected = new EventEmitter<ReservationDetails>();
  @Output() cancelSelected = new EventEmitter<ReservationDetails>();
  @Output() releaseExpiredSelected = new EventEmitter<void>();
}
