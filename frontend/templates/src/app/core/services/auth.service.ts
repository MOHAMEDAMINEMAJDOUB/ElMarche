import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';

interface LoginResp { token: string; role: string; userId?: number }

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(private http: HttpClient) { }

  signup(payload: any) {
    return this.http.post(`${environment.apiUrl}/auth/signup`, payload);
  }

  login(credentials: any) {
    return this.http.post<LoginResp>(`${environment.apiUrl}/auth/login`, credentials)
      .pipe(tap(res => {
        localStorage.setItem('token', res.token);
        localStorage.setItem('role', res.role);
        if (res.userId) localStorage.setItem('userId', String(res.userId));
      }));
  }

  logout() {
    localStorage.removeItem('token');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
  }

  isAuthenticated(): boolean {
    return !!localStorage.getItem('token');
  }

  getRole(): string | null {
    return localStorage.getItem('role');
  }
}
