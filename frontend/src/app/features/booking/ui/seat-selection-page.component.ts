import { Component, EventEmitter, Input, Output } from '@angular/core';
import { ScreeningDetails, SeatRowView } from '../data-access/cinema.models';

@Component({
  selector: 'app-seat-selection-page',
  templateUrl: './seat-selection-page.component.html',
  styleUrl: './seat-selection-page.component.scss',
})
export class SeatSelectionPageComponent {
  @Input() screening: ScreeningDetails | null = null;
  @Input({ required: true }) seatRows: SeatRowView[] = [];
  @Input() selectedSeatCount = 0;
  @Input() availableSeatCount = 0;
  @Input() posterUrl = '';
  @Input() genreHint = '';
  @Input() loading = false;
  @Input() saving = false;
  @Input({ required: true }) formatDate: (value: string) => string = (value) => value;
  @Output() seatSelected = new EventEmitter<string>();
  @Output() changeShowtime = new EventEmitter<void>();
  @Output() continueSelected = new EventEmitter<void>();
}
