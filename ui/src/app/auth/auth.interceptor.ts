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
  const token = needsToken ? auth.validToken() : null;
  if (!token) {
    return next(request);
  }

  return next(request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401) {
        // The server refused our token: forget it and ask the user to log in again
        auth.logout();
        router.navigate(['/login'], { queryParams: { returnUrl: router.url, expired: true } });
      }
      return throwError(() => error);
    }),
  );
};
