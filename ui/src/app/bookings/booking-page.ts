import { CurrencyPipe, DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, computed, inject, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { apiErrorMessage } from '../common/api-error';
import { STATUS_LABELS } from './booking.model';
import { BookingService } from './booking.service';

// One booking: the countdown while it is PENDING, then the ticket.
@Component({
  selector: 'app-booking-page',
  imports: [CurrencyPipe, DatePipe, RouterLink],
  templateUrl: './booking-page.html',
  styleUrl: './booking-page.scss',
})
export class BookingPage {
  private readonly service = inject(BookingService);

  readonly id = input.required<string>(); // from the URL

  protected readonly resource = this.service.loadBooking(this.id);
  protected readonly booking = computed(() =>
    this.resource.hasValue() ? this.resource.value() : undefined,
  );
  protected readonly notFound = computed(
    () => (this.resource.error() as HttpErrorResponse | undefined)?.status === 404,
  );
  protected readonly labels = STATUS_LABELS;
  protected readonly saving = signal(false);
  protected readonly error = signal('');
  protected readonly askCancel = signal(false);

  // The moment the hold ends, on THIS computer's clock: "now + the seconds the server gave us"
  private readonly deadline = computed(() => {
    const seconds = this.booking()?.holdSecondsLeft;
    return seconds == null ? null : Date.now() + seconds * 1000;
  });
  private readonly now = signal(Date.now());

  // Calculated from the clock, not "minus 1 per tick": browsers slow down timers in background tabs.
  protected readonly secondsLeft = computed(() => {
    const deadline = this.deadline();
    if (deadline === null) return 0;
    const left = Math.ceil((deadline - this.now()) / 1000);
    return Math.min(Math.max(0, left), this.booking()!.holdSecondsLeft!);
  });
  protected readonly timeText = computed(() => {
    const seconds = this.secondsLeft();
    return `${Math.floor(seconds / 60)}:${String(seconds % 60).padStart(2, '0')}`;
  });

  // The server's expiry job runs once a minute, so for a moment it can still say PENDING after the time is up.
  protected readonly status = computed(() => {
    const status = this.booking()?.status;
    return status === 'PENDING' && this.secondsLeft() === 0 ? 'EXPIRED' : status;
  });

  constructor() {
    const timer = setInterval(() => this.now.set(Date.now()), 1000);
    inject(DestroyRef).onDestroy(() => clearInterval(timer)); // or it keeps running after we leave the page
  }

  protected confirm(id: number): void {
    this.run(this.service.confirm(id));
  }

  protected cancel(id: number): void {
    this.run(this.service.cancel(id));
  }

  private run(action: ReturnType<BookingService['confirm']>): void {
    if (this.saving()) return;
    this.saving.set(true);
    this.error.set('');
    action.subscribe({
      next: (booking) => {
        this.resource.set(booking); // the answer IS the new state, no second request needed
        this.askCancel.set(false);
        this.saving.set(false);
      },
      error: (response: HttpErrorResponse) => {
        this.error.set(apiErrorMessage(response));
        this.askCancel.set(false);
        this.saving.set(false);
        // 409 = our picture is out of date (e.g. expired, or cancelled in another tab)
        if (response.status === 409) this.resource.reload();
      },
    });
  }
}
