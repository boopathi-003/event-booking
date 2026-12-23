import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Booking, BookingStatus, STATUS_LABELS } from './booking.model';
import { BookingService } from './booking.service';

@Component({
  selector: 'app-my-bookings-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './my-bookings-page.html',
  styleUrl: './my-bookings-page.scss',
})
export class MyBookingsPage {
  protected readonly bookings = inject(BookingService).loadMyBookings();
  protected readonly labels = STATUS_LABELS;

  // Same rule as on the booking page: a hold with no time left is over
  protected statusOf(booking: Booking): BookingStatus {
    return booking.holdSecondsLeft === 0 ? 'EXPIRED' : booking.status;
  }
}
