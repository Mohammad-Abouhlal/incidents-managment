import { HttpErrorResponse, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, switchMap, throwError } from 'rxjs';
import { AuthStore } from './auth.store';

const withToken = (req: HttpRequest<unknown>, token: string | null) =>
  token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

export const httpInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthStore);
  if (req.url.includes('/api/auth/')) return next(req);
  return next(withToken(req, auth.token())).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status !== 401) return throwError(() => error);
      if (!auth.canRefresh()) {
        auth.expire();
        return throwError(() => error);
      }
      return auth.refresh().pipe(
        switchMap((token) => next(withToken(req, token))),
        catchError((e) => {
          auth.expire();
          return throwError(() => e);
        }),
      );
    }),
  );
};

export const authGuard: CanActivateFn = () => (inject(AuthStore).isLoggedIn() ? true : inject(Router).createUrlTree(['/login']));

export const adminGuard: CanActivateFn = () => (inject(AuthStore).isAdmin() ? true : inject(Router).createUrlTree(['/dashboard']));

