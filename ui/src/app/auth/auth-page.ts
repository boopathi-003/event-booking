import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { apiErrorMessage } from '../common/api-error';
import { AuthService } from './auth.service';

// One component for both /login and /register: they differ only in texts and rules.
@Component({
  selector: 'app-auth-page',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './auth-page.html',
  styleUrl: './auth-page.scss',
})
export class AuthPage {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  // Filled by the router: mode from the route's data, the others from the URL (?returnUrl=...&expired=true)
  readonly mode = input<'login' | 'register'>('login');
  readonly returnUrl = input<string>();
  readonly expired = input<string>();

  protected readonly isRegister = computed(() => this.mode() === 'register');
  protected readonly saving = signal(false);
  protected readonly error = signal('');

  protected readonly form = inject(NonNullableFormBuilder).group({
    email: ['', [Validators.required, Validators.email]],
    password: ['', Validators.required],
  });

  protected submit(): void {
    this.error.set('');
    this.form.markAllAsTouched();
    if (this.form.invalid || this.passwordTooShort() || this.saving()) return;

    this.saving.set(true);
    const credentials = this.form.getRawValue();
    const request = this.isRegister() ? this.auth.register(credentials) : this.auth.login(credentials);

    request.subscribe({
      next: () => this.router.navigateByUrl(this.returnUrl() ?? '/'),
      error: (response: HttpErrorResponse) => {
        this.saving.set(false);
        this.error.set(apiErrorMessage(response));
      },
    });
  }

  // Only when registering: an existing password is simply right or wrong
  protected passwordTooShort(): boolean {
    return this.isRegister() && this.form.controls.password.value.length < 8;
  }
}
