import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({ selector: 'app-register', templateUrl: './register.component.html', standalone: false })
export class RegisterComponent {
  form = { nom: '', prenom: '', email: '', motDePasse: '', role: 'CLIENT' };
  error = '';

  constructor(private auth: AuthService, private router: Router) { }

  submit() {
    // Convert role names to match backend enum
    const userData = {
      ...this.form,
      role: this.form.role === 'VENDOR' ? 'AGENT_VENDEUR' :
            this.form.role === 'DELIVERER' ? 'LIVREUR' : 'CLIENT'
    };

    this.auth.signup(userData).subscribe({
      next: () => {
        alert('Inscription réussie! Vous pouvez maintenant vous connecter.');
        this.router.navigate(['/login']);
      },
      error: err => this.error = err?.error || err?.message || 'Erreur lors de l\'inscription'
    });
  }
}
