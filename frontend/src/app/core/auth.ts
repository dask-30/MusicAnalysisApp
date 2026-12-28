import { inject } from '@angular/core';
import { HttpInterceptorFn } from '@angular/common/http';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

const read = (key: string) => localStorage.getItem(key) ?? sessionStorage.getItem(key);

export const session = {
  get token() { return read('token'); },
  get userId() { return Number(read('userId')); },
  save(token: string, userId: number, remember: boolean) {
    this.clear();
    const store = remember ? localStorage : sessionStorage;
    store.setItem('token', token);
    store.setItem('userId', String(userId));
  },
  clear() {
    for (const store of [localStorage, sessionStorage]) {
      store.removeItem('token');
      store.removeItem('userId');
    }
  },
};

export const guestGuard: CanActivateFn = () =>
  session.token ? inject(Router).parseUrl('/') : true;

export const authGuard: CanActivateFn = () =>
  session.token ? true : inject(Router).parseUrl('/login');

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const router = inject(Router);
  if (req.url.includes('/api/auth/')) return next(req);
  return next(req.clone({ setHeaders: { Authorization: `Bearer ${session.token}` } })).pipe(
    catchError(err => {
      if (err.status === 401) { session.clear(); router.navigateByUrl('/login'); }
      return throwError(() => err);
    }),
  );
};
