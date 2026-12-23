import { HttpClient, HttpResourceRef, httpResource } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../environments/environment';
import { Booking } from './booking.model';

// Reads use httpResource, actions use HttpClient. Nobody sends a user id: the token says who we are.
@Injectable({ providedIn: 'root' })
export class BookingService {
  private readonly http = inject(HttpClient);

  loadMyBookings(): HttpResourceRef<Booking[]> {
    return httpResource<Booking[]>(() => `${environment.apiUrl}/bookings`, { defaultValue: [] });
  }

  loadBooking(id: () => string): HttpResourceRef<Booking | undefined> {
    return httpResource<Booking>(() => `${environment.apiUrl}/bookings/${encodeURIComponent(id())}`);
  }

  book(eventId: number, quantity: number): Observable<Booking> {
    return this.http.post<Booking>(`${environment.apiUrl}/events/${eventId}/bookings`, { quantity });
  }

  confirm(id: number): Observable<Booking> {
    return this.http.post<Booking>(`${environment.apiUrl}/bookings/${id}/confirm`, null);
  }

  cancel(id: number): Observable<Booking> {
    return this.http.post<Booking>(`${environment.apiUrl}/bookings/${id}/cancel`, null);
  }
}
