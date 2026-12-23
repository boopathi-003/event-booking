import { Routes } from '@angular/router';
import { AuthPage } from './auth/auth-page';
import { authGuard } from './auth/auth.guard';
import { BookingPage } from './bookings/booking-page';
import { MyBookingsPage } from './bookings/my-bookings-page';
import { EventPage } from './events/event-page';
import { EventsPage } from './events/events-page';

export const routes: Routes = [
  { path: '', component: EventsPage, title: 'Upcoming events | eventbooking' },
  { path: 'events/:id', component: EventPage, title: 'Book tickets | eventbooking' },
  { path: 'bookings', component: MyBookingsPage, canActivate: [authGuard], title: 'My bookings | eventbooking' },
  { path: 'bookings/:id', component: BookingPage, canActivate: [authGuard], title: 'Your booking | eventbooking' },
  { path: 'login', component: AuthPage, data: { mode: 'login' }, title: 'Log in | eventbooking' },
  { path: 'register', component: AuthPage, data: { mode: 'register' }, title: 'Sign up | eventbooking' },
  { path: '**', redirectTo: '' },
];
