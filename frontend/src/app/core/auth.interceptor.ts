import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from './auth.service';

/**
 * Agrega "Authorization: Bearer <token>" a las llamadas a /api y, si el backend
 * responde 401 con una sesión activa (token vencido), cierra la sesión.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const esApi = req.url.startsWith('/api');
  const token = auth.token;

  const peticion =
    esApi && token ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } }) : req;

  return next(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      const esLogin = req.url.startsWith('/api/auth/');
      if (error.status === 401 && token && !esLogin) {
        auth.logout(true);
      }
      return throwError(() => error);
    }),
  );
};
