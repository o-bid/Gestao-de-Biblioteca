import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { clearSession, readToken } from './auth-storage';

export const authInterceptor: HttpInterceptorFn = (request, next) => {
  const router = inject(Router);
  const token = readToken();
  const isLogin = request.url.includes('/api/auth/login');

  const authorized =
    token && !isLogin
      ? request.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
      : request;

  return next(authorized).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && error.status === 401 && !isLogin) {
        clearSession();
        window.dispatchEvent(new Event('auth:expired'));
        void router.navigate(['/login'], {
          queryParams: { redirect: router.url }
        });
      }
      return throwError(() => error);
    })
  );
};
