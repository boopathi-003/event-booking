// Same shape as EventResponse.java in the backend. (Not called "Event": the browser already has one.)
export interface BookingEvent {
  id: number;
  name: string;
  startsAt: string; // "2027-01-15T19:00:00", no time zone: local time at the venue
  price: number;
  seatsLeft: number;
  venue: { id: number; name: string; city: string };
}
