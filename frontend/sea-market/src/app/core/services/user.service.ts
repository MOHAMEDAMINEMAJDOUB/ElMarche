import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class UserService {
  constructor(private http: HttpClient) { }

  getUser(id: any) { return this.http.get(`${environment.apiUrl}/users/${id}`); }
  // Add more user-related API calls as needed
}
