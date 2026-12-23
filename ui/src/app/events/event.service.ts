import { HttpResourceRef, httpResource } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { BookingEvent } from './event.model';

@Injectable({ providedIn: 'root' })
export class EventService {
  // GET /events. The resource tracks value, loading and error for us as signals.
  // A method, not a shared field: every visit to the page loads fresh events (and seat counts).
  // Call it while a component is being created, so the resource is cleaned up with the component.
  loadEvents(): HttpResourceRef<BookingEvent[]> {
    return httpResource<BookingEvent[]>(() => `${environment.apiUrl}/events`, { defaultValue: [] });
  }

  // GET /events/3
  loadEvent(id: () => string): HttpResourceRef<BookingEvent | undefined> {
    return httpResource<BookingEvent>(() => `${environment.apiUrl}/events/${encodeURIComponent(id())}`);
  }
}
