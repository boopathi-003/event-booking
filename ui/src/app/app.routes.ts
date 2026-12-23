import { Routes } from '@angular/router';
import { AuthPage } from './auth/auth-page';
import { EventsPage } from './events/events-page';

export const routes: Routes = [
  { path: '', component: EventsPage, title: 'Upcoming events | eventbooking' },
  { path: 'login', component: AuthPage, data: { mode: 'login' }, title: 'Log in | eventbooking' },
  { path: 'register', component: AuthPage, data: { mode: 'register' }, title: 'Sign up | eventbooking' },
  { path: '**', redirectTo: '' },
];
