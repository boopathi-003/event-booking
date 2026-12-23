import { httpResource } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { environment } from '../../environments/environment';
import { BookingEvent } from './event.model';

@Injectable({ providedIn: 'root' })
export class EventService {
  // GET /events. The resource tracks value, loading and error for us as signals.
  readonly events = httpResource<BookingEvent[]>(() => `${environment.apiUrl}/events`, {
    defaultValue: [],
  });
}
