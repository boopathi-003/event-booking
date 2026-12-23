import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { AuthService } from './auth.service';

// Adds the token to every request to OUR API. On the other side, BearerTokenAuthenticationFilter reads it.
export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const auth = inject(AuthService);
  const router = inject(Router);

  // Never send the token to another website. Login and register don't need it.
  const needsToken =
    request.url.startsWith(`${environment.apiUrl}/`) &&
    !request.url.startsWith(`${environment.apiUrl}/auth/`);
  if (!needsToken) {
    return next(request);
  }

  const wasLoggedIn = auth.user() !== null; // ask first: validToken() forgets a token whose time is up
  const token = auth.validToken();
  const toSend = token ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : request;

  return next(toSend).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        // No token, or the server refused it: forget it and ask the user to log in
        auth.logout();
        router.navigate(['/login'], {
          queryParams: { returnUrl: router.url, expired: wasLoggedIn || null },
        });
      }
      return throwError(() => error);
    }),
  );
};
