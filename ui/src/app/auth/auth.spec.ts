import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Router, provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness } from '@angular/router/testing';
import { routes } from '../app.routes';
import { authInterceptor } from './auth.interceptor';
import { AuthService } from './auth.service';

const API = 'http://localhost:8080';
const ASHA = { email: 'asha@example.com', password: 'a-test-password' };

// A token with a fake signature: the UI can't check signatures, only the server can
function tokenExpiringIn(seconds: number): string {
  const claims = { sub: '1', email: ASHA.email, role: 'CUSTOMER', exp: Date.now() / 1000 + seconds };
  return `header.${btoa(JSON.stringify(claims))}.signature`;
}

describe('login', () => {
  let http: HttpTestingController;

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

  afterEach(() => http.verify());

  function logIn(token = tokenExpiringIn(3600)): AuthService {
    const auth = TestBed.inject(AuthService);
    auth.login(ASHA).subscribe();
    http.expectOne(`${API}/auth/login`).flush({ accessToken: token });
    return auth;
  }

  function authHeaderFor(url: string): string | null {
    TestBed.inject(HttpClient).get(url).subscribe();
    const call = http.expectOne(url);
    call.flush({});
    return call.request.headers.get('Authorization');
  }

  it('sends the token to our API, but never to another site', () => {
    const token = tokenExpiringIn(3600);
    expect(logIn(token).user()?.email).toBe(ASHA.email);

    expect(authHeaderFor(`${API}/bookings/1`)).toBe(`Bearer ${token}`);
    expect(authHeaderFor('https://other-site.example/data')).toBeNull();
    expect(authHeaderFor(`${API}.evil.example/data`)).toBeNull();
  });

  it('forgets the token after logout and after it expires', () => {
    logIn().logout();
    expect(authHeaderFor(`${API}/events`)).toBeNull();

    const auth = logIn(tokenExpiringIn(-1));
    expect(authHeaderFor(`${API}/events`)).toBeNull();
    expect(auth.user()).toBeNull();
  });

  it('goes to the login page when the server refuses the token', async () => {
    const auth = logIn();
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    TestBed.inject(HttpClient).get(`${API}/bookings/1`).subscribe({ error: () => {} });
    http.expectOne(`${API}/bookings/1`).flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(auth.user()).toBeNull();
    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/', expired: true } });
  });

  it('goes to the login page when the token ran out before the request', async () => {
    logIn(tokenExpiringIn(-1));
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);

    TestBed.inject(HttpClient).get(`${API}/bookings`).subscribe({ error: () => {} });
    http.expectOne(`${API}/bookings`).flush(null, { status: 401, statusText: 'Unauthorized' });

    expect(navigate).toHaveBeenCalledWith(['/login'], { queryParams: { returnUrl: '/', expired: true } });
  });

  async function submitForm(url: string, email: string, password: string) {
    const harness = await RouterTestingHarness.create(url);
    const page = harness.routeNativeElement!;
    const fill = (id: string, value: string) => {
      const input = page.querySelector<HTMLInputElement>(id)!;
      input.value = value;
      input.dispatchEvent(new Event('input'));
    };
    fill('#email', email);
    fill('#password', password);
    page.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
    await harness.fixture.whenStable();
    return { harness, page };
  }

  it('shows the server message when the login fails', async () => {
    const { harness, page } = await submitForm('/login', ASHA.email, 'wrong');
    http
      .expectOne(`${API}/auth/login`)
      .flush({ detail: 'Wrong email or password' }, { status: 401, statusText: 'Unauthorized' });
    await harness.fixture.whenStable();

    expect(page.querySelector('[role=alert]')?.textContent).toContain('Wrong email or password');
    expect(page.querySelector<HTMLButtonElement>('button[type=submit]')!.disabled).toBe(false);
  });

  it('does not call the server when a new password is too short', async () => {
    const { page } = await submitForm('/register', ASHA.email, 'short');

    expect(page.textContent).toContain('Use at least 8 characters');
  });

  it('registers and then logs in', async () => {
    await submitForm('/register', ASHA.email, ASHA.password);
    http.expectOne(`${API}/auth/register`).flush({ id: 1 });
    http.expectOne(`${API}/auth/login`).flush({ accessToken: tokenExpiringIn(3600) });

    expect(TestBed.inject(AuthService).user()?.email).toBe(ASHA.email);
    await vi.waitFor(() => expect(TestBed.inject(Router).url).toBe('/'));
    http.expectOne(`${API}/events`).flush([]);
  });
});
