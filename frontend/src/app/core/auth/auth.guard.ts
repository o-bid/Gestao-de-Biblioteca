import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { readToken, readUsuario } from './auth-storage';

export const authGuard: CanActivateFn = (_route, state) => {
  const router = inject(Router);
  if (readToken()) {
    return true;
  }
  return router.createUrlTree(['/login'], {
    queryParams: { redirect: state.url }
  });
};

export const adminGuard: CanActivateFn = () => {
  const router = inject(Router);
  const usuario = readUsuario();
  if (usuario?.role === 'ADMIN' && usuario.ativo) {
    return true;
  }
  return router.createUrlTree(['/painel']);
};

export const guestGuard: CanActivateFn = () => {
  const router = inject(Router);
  return readToken() ? router.createUrlTree(['/painel']) : true;
};
