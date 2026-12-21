import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth';

export const roleGuard = (role: string): CanActivateFn => () => {
  const auth = inject(AuthService);
  if (!auth.authenticated()) { auth.login(); return false; }
  return auth.hasRole(role) || inject(Router).createUrlTree(['/']);
};
