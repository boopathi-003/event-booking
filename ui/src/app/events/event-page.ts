import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, linkedSignal, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../auth/auth.service';
import { BookingService } from '../bookings/booking.service';
import { apiErrorMessage } from '../common/api-error';
import { EventService } from './event.service';

const MAX_TICKETS = 10; // same rule as CreateBookingRequest.java

@Component({
  selector: 'app-event-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './event-page.html',
  styleUrl: './event-page.scss',
})
export class EventPage {
  private readonly auth = inject(AuthService);
  private readonly bookings = inject(BookingService);
  private readonly router = inject(Router);

  readonly id = input.required<string>(); // /events/3
  readonly tickets = input<string>(); // ?tickets=2, so the choice survives a trip to the login page

  protected readonly resource = inject(EventService).loadEvent(this.id);
  protected readonly event = computed(() =>
    this.resource.hasValue() ? this.resource.value() : undefined,
  );
  protected readonly notFound = computed(
    () => (this.resource.error() as HttpErrorResponse | undefined)?.status === 404,
  );

  protected readonly max = computed(() => Math.min(MAX_TICKETS, this.event()?.seatsLeft ?? 1));
  // Starts from the URL and never goes above the seats that are left
  protected readonly quantity = linkedSignal(() => {
    const wanted = Math.floor(Number(this.tickets())) || 1;
    return Math.min(Math.max(1, wanted), Math.max(1, this.max()));
  });

  protected readonly saving = signal(false);
  protected readonly error = signal('');

  protected book(eventId: number): void {
    if (this.saving()) return;
    if (!this.auth.validToken()) {
      const returnUrl = `/events/${eventId}?tickets=${this.quantity()}`;
      this.router.navigate(['/login'], { queryParams: { returnUrl } });
      return;
    }

    this.saving.set(true); // the button is off until the server answers: a double click must not book twice
    this.error.set('');
    this.bookings.book(eventId, this.quantity()).subscribe({
      next: (booking) => this.router.navigate(['/bookings', booking.id]),
      error: (response: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(apiErrorMessage(response));
        this.resource.reload(); // someone may have been faster: show the seats that are really left
      },
    });
  }
}
