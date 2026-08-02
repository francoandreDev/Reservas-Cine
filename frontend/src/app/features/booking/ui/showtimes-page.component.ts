import { Component, EventEmitter, Input, Output } from '@angular/core';
import { MovieCardView } from '../data-access/cinema.models';

@Component({
  selector: 'app-showtimes-page',
  templateUrl: './showtimes-page.component.html',
  styleUrl: './showtimes-page.component.scss',
})
export class ShowtimesPageComponent {
  @Input({ required: true }) movies: MovieCardView[] = [];
  @Input() selectedScreeningId: string | null = null;
  @Input() saving = false;
  @Input({ required: true }) formatTime: (value: string) => string = (value) => value;
  @Output() screeningSelected = new EventEmitter<string>();
  @Output() continueSelected = new EventEmitter<void>();
}
