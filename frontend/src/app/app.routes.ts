import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth';

export const routes: Routes = [
  { path: 'login', canActivate: [guestGuard], loadComponent: () => import('./features/auth/login/login').then(m => m.Login) },
  { path: 'register', canActivate: [guestGuard], loadComponent: () => import('./features/auth/register/register').then(m => m.Register) },
  {
    path: '', canActivate: [authGuard],
    loadComponent: () => import('./shared/shell/shell').then(m => m.Shell),
    children: [
      { path: '', loadComponent: () => import('./features/scores/scores/scores').then(m => m.Scores) },
      { path: 'account', loadComponent: () => import('./features/account/account/account').then(m => m.Account) },
    ],
  },
  { path: '**', redirectTo: '' },
];
