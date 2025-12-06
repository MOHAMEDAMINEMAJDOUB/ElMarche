import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({ selector: 'app-register', templateUrl: './register.component.html' })
export class RegisterComponent {
  form = { username: '', email: '', password: '', role: 'CLIENT' };
  error = '';

  constructor(private auth: AuthService, private router: Router) { }

  submit() {
    this.auth.signup(this.form).subscribe({ next: () => this.router.navigate(['/login']), error: err => this.error = err?.error?.message || 'Register failed' });
  }
}
