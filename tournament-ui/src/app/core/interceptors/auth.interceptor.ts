import {
  HttpInterceptorFn,
  HttpErrorResponse,
  HttpRequest,
  HttpHandlerFn
} from '@angular/common/http';
import { inject } from '@angular/core';
import {
  catchError, switchMap, throwError, BehaviorSubject, filter, take
} from 'rxjs';
import { AuthService } from '../services/auth.service';
import { Router } from '@angular/router';

// ── Shared refresh state ───────────────────────────────
// Prevents multiple simultaneous refresh calls
let isRefreshing  = false;
let refreshSubject= new BehaviorSubject<string | null>(null);

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router      = inject(Router);

  // Skip token attachment for auth endpoints
  if (isAuthRequest(req)) {
    return next(req);
  }

  // Attach access token
  const token   = authService.getToken();
  const authReq = token ? addToken(req, token) : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {

      // Only handle 401 Unauthorized
      if (error.status !== 401) {
        return throwError(() => error);
      }

      // No refresh token available → logout
      if (!authService.hasRefreshToken()) {
        authService.logout();
        return throwError(() => error);
      }

      // ── Handle concurrent requests during refresh ────
      if (isRefreshing) {
        // Queue this request until refresh completes
        return refreshSubject.pipe(
          filter(t => t !== null),
          take(1),
          switchMap(newToken =>
            next(addToken(req, newToken!))
          )
        );
      }

      // ── Start refresh ────────────────────────────────
      isRefreshing = true;
      refreshSubject.next(null);

      return authService.refreshAccessToken().pipe(
        switchMap((response) => {
          isRefreshing = false;
          refreshSubject.next(response.token);

          // Retry original request with new token
          return next(addToken(req, response.token));
        }),
        catchError((refreshError) => {
          // Refresh failed → logout
          isRefreshing = false;
          refreshSubject.next(null);
          authService.logout();
          router.navigate(['/auth/login']);
          return throwError(() => refreshError);
        })
      );
    })
  );
};

// ── Helpers ────────────────────────────────────────────

function addToken(req: HttpRequest<any>, token: string): HttpRequest<any> {
  return req.clone({
    setHeaders: { Authorization: `Bearer ${token}` }
  });
}

function isAuthRequest(req: HttpRequest<any>): boolean {
  return req.url.includes('/api/auth/login')
      || req.url.includes('/api/auth/register')
      || req.url.includes('/api/auth/refresh');
}