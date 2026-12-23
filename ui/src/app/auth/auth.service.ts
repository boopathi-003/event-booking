import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, map, switchMap, tap } from 'rxjs';
import { environment } from '../../environments/environment';

const STORAGE_KEY = 'access_token';

export interface Credentials {
  email: string;
  password: string;
}

// The claims TokenService.java puts in the JWT
interface TokenClaims {
  sub: string;
  email: string;
  role: 'CUSTOMER' | 'ADMIN';
  exp: number; // seconds since 1970
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);

  // sessionStorage: survives a page refresh, gone when the tab is closed
  private readonly token = signal(sessionStorage.getItem(STORAGE_KEY));

  // For DISPLAY only (name in the header). The real check always happens on the server.
  readonly user = computed(() => readClaims(this.token()));

  login(credentials: Credentials): Observable<void> {
    return this.http
      .post<{ accessToken: string }>(`${environment.apiUrl}/auth/login`, credentials)
      .pipe(
        tap(({ accessToken }) => {
          sessionStorage.setItem(STORAGE_KEY, accessToken);
          this.token.set(accessToken);
        }),
        map(() => undefined),
      );
  }

  register(credentials: Credentials): Observable<void> {
    return this.http
      .post(`${environment.apiUrl}/auth/register`, credentials)
      .pipe(switchMap(() => this.login(credentials)));
  }

  // The server keeps no session, so logging out just means forgetting the token.
  logout(): void {
    sessionStorage.removeItem(STORAGE_KEY);
    this.token.set(null);
  }

  // The token to send, or null if there is none or its time is up.
  validToken(): string | null {
    const user = this.user();
    if (!user || user.exp * 1000 <= Date.now()) {
      if (this.token()) this.logout();
      return null;
    }
    return this.token();
  }
}

// A JWT is header.claims.signature. The claims are only base64url text: anyone can read them.
function readClaims(token: string | null): TokenClaims | null {
  if (!token) return null;
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    const bytes = Uint8Array.from(atob(base64), (char) => char.charCodeAt(0));
    return JSON.parse(new TextDecoder().decode(bytes));
  } catch {
    return null; // not a JWT
  }
}
