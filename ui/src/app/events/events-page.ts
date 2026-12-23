import { Component, computed, inject, signal } from '@angular/core';
import { EventCard } from './event-card';
import { EventService } from './event.service';

@Component({
  selector: 'app-events-page',
  imports: [EventCard],
  templateUrl: './events-page.html',
  styleUrl: './events-page.scss',
})
export class EventsPage {
  protected readonly events = inject(EventService).loadEvents();
  protected readonly search = signal('');
  protected readonly city = signal(''); // '' = all cities

  // value() throws while the resource is in error, so check hasValue() first
  private readonly allEvents = computed(() => (this.events.hasValue() ? this.events.value() : []));

  protected readonly cities = computed(() =>
    [...new Set(this.allEvents().map((event) => event.venue.city))].sort(),
  );

  protected readonly visibleEvents = computed(() => {
    const text = this.search().trim().toLowerCase();
    return this.allEvents().filter(
      ({ name, venue }) =>
        (!this.city() || venue.city === this.city()) &&
        (name.toLowerCase().includes(text) || venue.name.toLowerCase().includes(text)),
    );
  });

  protected clearFilters(): void {
    this.search.set('');
    this.city.set('');
  }
}
