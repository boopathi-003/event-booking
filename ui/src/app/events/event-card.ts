import { CurrencyPipe, DatePipe } from '@angular/common';
import { Component, computed, input } from '@angular/core';
import { BookingEvent } from './event.model';

const FEW_SEATS = 20;
const POSTER_COUNT = 6; // poster-0 ... poster-5 in event-card.scss

@Component({
  selector: 'app-event-card',
  imports: [CurrencyPipe, DatePipe],
  templateUrl: './event-card.html',
  styleUrl: './event-card.scss',
})
export class EventCard {
  readonly event = input.required<BookingEvent>();

  protected readonly posterClass = computed(() => `poster poster-${this.event().id % POSTER_COUNT}`);

  protected readonly seatLabel = computed(() => {
    const seats = this.event().seatsLeft;
    if (seats === 0) return 'Sold out';
    return seats <= FEW_SEATS ? `Only ${seats} left` : null;
  });
}
