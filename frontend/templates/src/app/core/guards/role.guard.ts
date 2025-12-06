import { Injectable } from '@angular/core';
import { CanActivate, ActivatedRouteSnapshot, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

@Injectable({ providedIn: 'root' })
export class RoleGuard implements CanActivate {
  constructor(private auth: AuthService, private router: Router) { }

  canActivate(route: ActivatedRouteSnapshot): boolean {
    const expected = route.data['role'];
    const actual = this.auth.getRole();
    if (expected && actual === expected) return true;
    // Optionally redirect to home or login
    this.router.navigate(['/']);
    return false;
  }
}
