import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  standalone: false
})
export class LoginComponent {
  credentials = { email: '', password: '' };
  error = '';

  constructor(private auth: AuthService, private router: Router) { }

  submit() {
    this.auth.login(this.credentials).subscribe({
      next: () => {
        const role = this.auth.getRole();
        if (role === 'CLIENT') this.router.navigate(['/client/dashboard']);
        else if (role === 'AGENT_VENDEUR') this.router.navigate(['/vendor/dashboard']);
        else if (role === 'LIVREUR') this.router.navigate(['/deliverer/dashboard']);
        else this.router.navigate(['/']);
      },
      error: err => this.error = err?.error || err?.message || 'Email ou mot de passe incorrect'
    });
  }
}
