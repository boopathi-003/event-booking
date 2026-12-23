import { Routes } from '@angular/router';
import { EventsPage } from './events/events-page';

export const routes: Routes = [
  { path: '', component: EventsPage, title: 'Upcoming events | eventbooking' },
  { path: '**', redirectTo: '' },
];
