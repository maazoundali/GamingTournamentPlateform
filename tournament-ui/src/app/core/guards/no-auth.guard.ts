import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const noAuthGuard: CanActivateFn = () => {
  const auth   = inject(AuthService);
  const router = inject(Router);

  if (auth.isLoggedIn()) {
    const target = auth.isAdmin() ? '/admin/dashboard' : '/player/dashboard';
    // replaceUrl removes the auth page from history so back button won't return to it
    router.navigate([target], { replaceUrl: true });
    return false;
  }

  return true;
};
