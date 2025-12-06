import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

interface LoginResp { id: number; role: string; nom: string; prenom: string; email: string }

export interface GuestUserInfo {
  nom: string;
  prenom: string;
  telephone: string;
  adresse: string;
  email?: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(private http: HttpClient) { }

  signup(payload: any) {
    return this.http.post(`${environment.apiUrl}/users`, payload);
  }

  login(credentials: any) {
    return this.http.post<LoginResp>(`${environment.apiUrl}/users/login`, credentials)
      .pipe(tap(res => {
        localStorage.setItem('token', 'fake-jwt-token'); // Since backend doesn't return JWT
        localStorage.setItem('role', res.role);
        localStorage.setItem('userId', String(res.id));
        localStorage.setItem('userName', `${res.prenom} ${res.nom}`);
      }));
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
    localStorage.removeItem('userName');
  }

  isAuthenticated(): boolean {
    return !!localStorage.getItem('token');
  }

  getRole(): string | null {
    return localStorage.getItem('role');
  }

  getUserName(): string | null {
    return localStorage.getItem('userName');
  }

  getUserId(): number | null {
    const userId = localStorage.getItem('userId');
    return userId ? parseInt(userId, 10) : null;
  }

  // Quick login for testing purposes
  quickLoginAsClient(): void {
    const testUser = {
      id: 2,
      role: 'CLIENT',
      nom: 'client',
      prenom: 'ayer',
      email: 'client@gmail.com'
    };

    localStorage.setItem('token', 'fake-jwt-token');
    localStorage.setItem('role', testUser.role);
    localStorage.setItem('userId', String(testUser.id));
    localStorage.setItem('userName', `${testUser.prenom} ${testUser.nom}`);
  }

  // Quick login as deliverer for testing
  quickLoginAsDeliverer(): void {
    const testUser = {
      id: 4,
      role: 'LIVREUR',
      nom: 'wissem',
      prenom: 'ayer',
      email: 'wissem@gmail.com'
    };

    localStorage.setItem('token', 'fake-jwt-token');
    localStorage.setItem('role', testUser.role);
    localStorage.setItem('userId', String(testUser.id));
    localStorage.setItem('userName', `${testUser.prenom} ${testUser.nom}`);
  }
}
