import { HttpErrorResponse } from '@angular/common/http';

// Turns an error from our API into a sentence for the user.
// GlobalExceptionHandler sends { title, detail, errors? }. Status 0 = no answer at all (server down or CORS).
export function apiErrorMessage(response: HttpErrorResponse): string {
  if (response.status === 0 || response.status >= 500) {
    return 'Something went wrong. Please try again in a moment.';
  }
  const [firstFieldError] = Object.entries(response.error?.errors ?? {});
  if (firstFieldError) return `${firstFieldError[0]} ${firstFieldError[1]}`;
  return response.error?.detail ?? 'Something went wrong. Please try again.';
}
