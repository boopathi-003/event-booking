import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from '../app.routes';
import { authInterceptor } from '../auth/auth.interceptor';
import { BookingEvent } from '../events/event.model';
import { Booking } from './booking.model';

const API = 'http://localhost:8080';
const JAZZ: BookingEvent = {
  id: 3,
  name: 'Jazz Night',
  startsAt: '2099-01-15T19:00:00',
  price: 800,
  seatsLeft: 3,
  venue: { id: 1, name: 'Blue Frog', city: 'Pune' },
};
const HELD: Booking = {
  id: 7,
  event: { id: 3, name: 'Jazz Night', startsAt: JAZZ.startsAt, venueName: 'Blue Frog', city: 'Pune' },
  customerEmail: 'asha@example.com',
  quantity: 2,
  totalPrice: 1600,
  status: 'PENDING',
  createdAt: '2026-12-01T10:00:00',
  holdSecondsLeft: 600,
};
const CONFIRMED: Booking = { ...HELD, status: 'CONFIRMED', holdSecondsLeft: null };

describe('booking', () => {
  let http: HttpTestingController;
  let harness: RouterTestingHarness;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter(routes, withComponentInputBinding()),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    vi.useRealTimers();
    http.verify();
  });

  function beLoggedIn(): void {
    const claims = { sub: '1', email: 'asha@example.com', role: 'CUSTOMER', exp: Date.now() / 1000 + 3600 };
    sessionStorage.setItem('access_token', `header.${btoa(JSON.stringify(claims))}.signature`);
  }

  async function open(url: string, answerFrom?: string, answer?: object): Promise<void> {
    harness = await RouterTestingHarness.create(url);
    if (answerFrom) {
      http.expectOne(API + answerFrom).flush(answer!);
      await harness.fixture.whenStable();
    }
  }

  const page = () => harness.routeNativeElement!;
  const button = (text: string) =>
    [...page().querySelectorAll('button')].find(
      (b) => b.textContent!.trim() === text || b.getAttribute('aria-label') === text,
    )!;

  it('never lets you pick more tickets than there are seats', async () => {
    await open('/events/3', '/events/3', JAZZ);
    for (let i = 0; i < 5; i++) {
      button('One ticket more').click();
      await harness.fixture.whenStable();
    }

    expect(page().querySelector('output')!.textContent).toBe('3');
    expect(page().textContent).toContain('₹2,400');
  });

  it('asks for a login first and remembers the number of tickets', async () => {
    await open('/events/3?tickets=2', '/events/3', JAZZ);
    button('Book tickets').click();

    const url = `/login?returnUrl=${encodeURIComponent('/events/3?tickets=2')}`;
    await vi.waitFor(() => expect(decodeURIComponent(TestBed.inject(Router).url)).toBe(decodeURIComponent(url)));
  });

  it('books once, even after a double click, and opens the booking', async () => {
    beLoggedIn();
    await open('/events/3?tickets=2', '/events/3', JAZZ);
    const book = button('Book tickets');
    book.click();
    book.click();

    const call = http.expectOne(`${API}/events/3/bookings`); // fails if there are two
    expect(call.request.body).toEqual({ quantity: 2 });
    call.flush(HELD);
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/bookings/7'));
    http.expectOne(`${API}/bookings/7`).flush(HELD);
  });

  it('shows the server message and the real seat count when someone was faster', async () => {
    beLoggedIn();
    await open('/events/3?tickets=3', '/events/3', JAZZ);
    button('Book tickets').click();
    http
      .expectOne(`${API}/events/3/bookings`)
      .flush({ detail: 'Only 1 seats left for Jazz Night' }, { status: 400, statusText: 'Bad Request' });
    harness.fixture.detectChanges();
    http.expectOne(`${API}/events/3`).flush({ ...JAZZ, seatsLeft: 1 });
    await harness.fixture.whenStable();

    expect(page().querySelector('[role=alert]')!.textContent).toContain('Only 1 seats left');
    expect(page().querySelector('output')!.textContent).toBe('1');
  });

  it('counts down and stops offering "confirm" when the time is up', async () => {
    beLoggedIn();
    vi.useFakeTimers({ toFake: ['Date', 'setInterval', 'clearInterval'] });
    await open('/bookings/7', '/bookings/7', HELD);
    const time = () => page().querySelector('[role=timer]')?.textContent;
    expect(time()).toBe('10:00');

    vi.advanceTimersByTime(65_000);
    harness.fixture.detectChanges();
    expect(time()).toBe('8:55');

    vi.advanceTimersByTime(535_000);
    harness.fixture.detectChanges();
    expect(page().textContent).toContain('Time ran out');
    expect(button('Confirm booking')).toBeUndefined();
  });

  it('confirms the booking', async () => {
    beLoggedIn();
    await open('/bookings/7', '/bookings/7', HELD);
    button('Confirm booking').click();
    http.expectOne(`${API}/bookings/7/confirm`).flush(CONFIRMED);
    await harness.fixture.whenStable();

    expect(page().textContent).toContain("You're going!");
  });

  it('asks before cancelling', async () => {
    beLoggedIn();
    await open('/bookings/7', '/bookings/7', CONFIRMED);
    button('Cancel booking').click();
    await harness.fixture.whenStable();
    http.expectNone(`${API}/bookings/7/cancel`);

    button('Yes, cancel it').click();
    http.expectOne(`${API}/bookings/7/cancel`).flush({ ...CONFIRMED, status: 'CANCELLED' });
    await harness.fixture.whenStable();
    expect(page().textContent).toContain('Booking cancelled');
  });

  it('loads the booking again after a 409', async () => {
    beLoggedIn();
    await open('/bookings/7', '/bookings/7', HELD);
    button('Confirm booking').click();
    http
      .expectOne(`${API}/bookings/7/confirm`)
      .flush({ detail: "Booking 7 is CANCELLED, so it can't be confirmed" }, { status: 409, statusText: 'Conflict' });
    harness.fixture.detectChanges();
    http.expectOne(`${API}/bookings/7`).flush({ ...HELD, status: 'CANCELLED', holdSecondsLeft: null });
    await harness.fixture.whenStable();

    expect(page().textContent).toContain('Booking cancelled');
  });

  it('lists my bookings with their status', async () => {
    beLoggedIn();
    await open('/bookings', '/bookings', [HELD, { ...CONFIRMED, id: 6 }]);
    expect([...page().querySelectorAll('.status')].map((s) => s.textContent)).toEqual([
      'Waiting for you',
      'Confirmed',
    ]);
  });

  it('sends logged-out users to the login page', async () => {
    await open('/bookings');
    expect(TestBed.inject(Router).url).toBe('/login?returnUrl=%2Fbookings');
  });
});
