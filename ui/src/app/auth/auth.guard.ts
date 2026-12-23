import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from './auth.service';

// Sends logged-out users to the login page first. Only for convenience: the server checks the token anyway.
export const authGuard: CanActivateFn = (_route, state) =>
  inject(AuthService).validToken() !== null ||
  inject(Router).createUrlTree(['/login'], { queryParams: { returnUrl: state.url } });
