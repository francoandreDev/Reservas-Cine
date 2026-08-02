import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { BookingPageComponent } from './features/booking/pages/booking-page.component';

@Component({
  selector: 'app-root',
  imports: [BookingPageComponent, RouterOutlet],
  templateUrl: './app.html',
  styleUrl: './app.scss',
})
export class App {}
