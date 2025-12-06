import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../../../environments/environment';

export interface Espece {
  idEspece?: number;
  designation: string;
  famille?: string;
  imageUrl?: string;
  uniteDefaut?: string;
  quantite?: number;
}

@Injectable({ providedIn: 'root' })
export class EspeceService {
  constructor(private http: HttpClient) { }

  getAllEspeces(): Observable<Espece[]> {
    return this.http.get<Espece[]>(`${environment.apiUrl}/especes`);
  }

  getEspeceById(id: number): Observable<Espece> {
    return this.http.get<Espece>(`${environment.apiUrl}/especes/${id}`);
  }

  createEspece(espece: Espece): Observable<Espece> {
    return this.http.post<Espece>(`${environment.apiUrl}/especes/create`, espece);
  }

  updateEspece(id: number, espece: Espece): Observable<Espece> {
    return this.http.put<Espece>(`${environment.apiUrl}/especes/${id}`, espece);
  }

  deleteEspece(id: number): Observable<any> {
    return this.http.delete(`${environment.apiUrl}/especes/${id}`);
  }
}
